package com.paintquote.pro

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.OffsetDateTime

private val Context.settingsStore by preferencesDataStore(name="paintquote-native-settings")
private val PREFS_KEY=stringPreferencesKey("pricing_json")
private val THEME_KEY=stringPreferencesKey("theme")

@Entity(tableName="documents")
data class DocumentRow(@PrimaryKey val id: String,val kind: String,val estimateNumber: String,
    val savedAt: String,val snapshot: String,val status: String)
@Entity(tableName="sequences")
data class SequenceRow(@PrimaryKey val name: String,val nextValue: Int)
@Dao interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY savedAt DESC") suspend fun all(): List<DocumentRow>
    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1") suspend fun get(id: String): DocumentRow?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun put(row: DocumentRow)
    @Query("DELETE FROM documents WHERE id = :id") suspend fun delete(id: String)
    @Query("DELETE FROM documents") suspend fun deleteAll()
    @Query("UPDATE documents SET status = :status WHERE id = :id") suspend fun status(id: String,status: String)
    @Query("SELECT * FROM sequences WHERE name = :name LIMIT 1") suspend fun sequence(name: String): SequenceRow?
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun putSequence(row: SequenceRow)
}
@Database(entities=[DocumentRow::class,SequenceRow::class],version=1,exportSchema=false)
abstract class PaintDb:RoomDatabase() { abstract fun dao():DocumentDao }
fun Document.row() = DocumentRow(id,kind,estimateNumber,savedAt,json().toString(),status)
fun DocumentRow.document() = parseDocument(JSONObject(snapshot),status)

class Repository(private val context: Context) {
    private val db=Room.databaseBuilder(context,PaintDb::class.java,"paintquote-v3.db").build()
    private val dao=db.dao()
    suspend fun prefs(): Preferences {
        val text=context.settingsStore.data.first()[PREFS_KEY] ?: return Preferences()
        return runCatching { parsePrefs(JSONObject(text)) }.getOrElse { Preferences() }
    }
    suspend fun savePrefs(p: Preferences) { context.settingsStore.edit { it[PREFS_KEY]=p.json().toString() } }
    suspend fun theme(): String = context.settingsStore.data.map { it[THEME_KEY] ?: "dark" }.first()
    suspend fun setTheme(value: String) { context.settingsStore.edit { it[THEME_KEY]=value } }
    suspend fun records(): List<Document> = dao.all().map { it.document() }
    suspend fun status(id: String, status: String) = dao.status(id,status)
    suspend fun next(kind: String): String {
        val n=dao.sequence(kind)?.nextValue ?: 1
        return (if(kind=="invoice")"INV-" else "EST-")+java.time.LocalDate.now().year+"-"+n.toString().padStart(4,'0')
    }
    suspend fun saveEstimate(job: Job, preferences: Preferences): Document {
        require(job.customer.isNotBlank() || job.vehicle.isNotBlank() || job.panels.isNotEmpty()) { "Enter customer, vehicle or a panel" }
        val id=job.estimate.takeIf { it.isNotBlank() } ?: next("estimate")
        val existing=dao.get(id)
        val next=dao.sequence("estimate")?.nextValue ?: 1
        val estimate=if(existing==null) next("estimate") else id
        job.estimate=estimate
        val document=Document(estimate,"estimate",estimate,OffsetDateTime.now().toString(),
            deepCopy(job),parsePrefs(preferences.json()),Pricing.compute(job,preferences).total,
            existing?.status ?: "Draft")
        db.withTransaction {
            dao.put(document.row())
            if(existing==null) dao.putSequence(SequenceRow("estimate",next+1))
        }
        return document
    }
    suspend fun createInvoice(source: Document): Document {
        require(source.kind=="estimate")
        val prior=records().firstOrNull { it.kind=="invoice" && it.estimateNumber==source.id }
        if(prior!=null)return prior
        val num=dao.sequence("invoice")?.nextValue ?: 1
        val id=next("invoice")
        val doc=Document(id,"invoice",source.id,OffsetDateTime.now().toString(),deepCopy(source.job),
            parsePrefs(source.prefs.json()),source.total,"Invoiced")
        db.withTransaction { dao.put(doc.row());dao.putSequence(SequenceRow("invoice",num+1)) }
        return doc
    }
    suspend fun delete(id: String, scope: String) {
        val records=records();val target=records.firstOrNull { it.id==id } ?: return
        require(scope=="job" || (scope=="quote" && target.kind=="estimate") || (scope=="invoice" && target.kind=="invoice"))
        db.withTransaction {
            if(scope=="job") {
                val link=target.estimateNumber
                records.filter { it.estimateNumber==link }.forEach { dao.delete(it.id) }
            } else dao.delete(id)
        }
    }
    suspend fun exportBackup(): String {
        val records=records()
        val hist=JSONObject().put("schema",1).put("nextEstimate",dao.sequence("estimate")?.nextValue ?: 1)
            .put("nextInvoice",dao.sequence("invoice")?.nextValue ?: 1).put("records",JSONArray().apply { records.forEach { put(it.json()) } })
        val statuses=JSONObject();records.forEach { statuses.put(it.id,it.status) }
        return JSONObject().put("format","paintquote-pro-backup").put("schema",1)
            .put("exportedAt",OffsetDateTime.now().toString()).put("preferences",prefs().json())
            .put("history",hist).put("statuses",statuses).put("appearance",theme()).toString(2)
    }
    suspend fun importBackup(text: String) {
        require(text.length<=5_000_000) { "Backup file is too large" }
        val b=JSONObject(text);validateBackup(b)
        val history=b.obj("history"); val arr=history.arr("records");val statuses=b.obj("statuses")
        val docs=(0 until arr.length()).map { i ->
            val j=arr.getJSONObject(i);parseDocument(j,statuses.optString(j.str("id"),"" ).takeIf { it.isNotBlank() })
        }
        // Do not alter existing data if parsing or validation fails.
        val p=parsePrefs(b.obj("preferences"));val appearance=b.str("appearance","dark").takeIf { it in listOf("dark","light") } ?: "dark"
        // Room transaction makes the history replacement atomic.
        db.withTransaction {
            dao.deleteAll()
            docs.forEach { dao.put(it.row()) }
            dao.putSequence(SequenceRow("estimate",history.optInt("nextEstimate")))
            dao.putSequence(SequenceRow("invoice",history.optInt("nextInvoice")))
        }
        savePrefs(p);setTheme(appearance)
    }
}
fun deepCopy(job: Job): Job = parseJob(job.json(),job.panelsJson())
