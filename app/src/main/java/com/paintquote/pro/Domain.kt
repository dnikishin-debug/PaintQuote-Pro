package com.paintquote.pro

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.Locale

fun dollars(x: Double): String = "$" + String.format(Locale.US, "%,.2f", x)
fun amount(x: String): Double = (x.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
fun JSONObject.str(k: String, fallback: String = ""): String = optString(k, fallback)
fun JSONObject.dec(k: String, fallback: Double = 0.0): Double = if (isNull(k)) fallback else optDouble(k, fallback).takeIf { it.isFinite() } ?: fallback
fun JSONObject.obj(k: String): JSONObject = optJSONObject(k) ?: JSONObject()
fun JSONObject.arr(k: String): JSONArray = optJSONArray(k) ?: JSONArray()

// Container prices and ready-to-spray volume units are US fluid ounces.
data class Product(val key: String, val name: String, val size: Double, val price: Double?) {
    fun json() = JSONObject().put("name", name).put("size", size).put("price", price ?: JSONObject.NULL)
}
data class Preferences(
    val products: MutableMap<String, Product> = defaultProducts(),
    val consumables: MutableMap<String, Double> = linkedMapOf("sandpaper" to 25.0, "tape" to 20.0, "masking" to 25.0, "solvents" to 10.0, "disposables" to 15.0),
    var rate: Double = 30.0, var markup: Double = 0.0, var overhead: Double = 50.0,
    var discount: Double = 0.0, var tax: Double = 0.0
) {
    fun json(): JSONObject {
        val p = JSONObject(); products.forEach { (k,v) -> p.put(k,v.json()) }
        val c = JSONObject(); consumables.forEach { (k,v) -> c.put(k,v) }
        return JSONObject().put("products",p).put("consumables",c).put("settings",JSONObject()
            .put("rate",rate).put("markup",markup).put("overhead",overhead).put("discount",discount).put("tax",tax))
    }
}
fun defaultProducts(): MutableMap<String, Product> = listOf(
    Product("primer","U-POL System 20 primer",128.0,100.0),
    Product("primerHardener","Primer hardener",32.0,55.0),
    Product("reducer","Shared reducer (primer/base)",128.0,50.0),
    Product("base","LumaBase basecoat (color-specific)",32.0,null),
    Product("clear","Spralac C4101 clearcoat",128.0,95.0),
    Product("clearHardener","Clearcoat hardener",32.0,40.0),
    Product("bulldog","Bulldog Adhesion Promoter",32.0,80.0)
).associateByTo(linkedMapOf()) { it.key }
fun parsePrefs(source: JSONObject, base: Preferences = Preferences()): Preferences {
    val prod = source.obj("products")
    base.products.keys.toList().forEach { k ->
        val p=prod.optJSONObject(k) ?: return@forEach
        val old=base.products[k]!!
        base.products[k] = old.copy(name=p.str("name",old.name),size=p.dec("size",old.size),
            price=if(p.has("price")) if (p.isNull("price") || p.optString("price").isBlank()) null else p.dec("price") else old.price)
    }
    val c=source.obj("consumables")
    base.consumables.keys.toList().forEach { k -> if(c.has(k)) base.consumables[k]=c.dec(k) }
    val s=source.obj("settings")
    if (s.has("rate")) base.rate=s.dec("rate")
    if (s.has("markup")) base.markup=s.dec("markup")
    if (s.has("overhead")) base.overhead=s.dec("overhead")
    if (s.has("discount")) base.discount=s.dec("discount")
    if (s.has("tax")) base.tax=s.dec("tax")
    return base
}

data class Panel(
    val id: Int, var name: String, var mode: String = "full", var primer: Double = 0.0,
    var base: Double = 0.0, var clear: Double = 0.0, var bulldog: Double = 0.0,
    var hours: Double = 0.0, var repairCharge: Double = 0.0
) {
    fun json() = JSONObject().put("id",id).put("name",name).put("mode",mode)
        .put("primer",primer).put("base",base).put("clear",clear).put("bulldog",bulldog)
        .put("hours",hours).put("repairCharge",repairCharge)
}
val templates = linkedMapOf(
    "Fender" to listOf(4.0,6.0,3.0,10.0,2.0,1.5),
    "Front door" to listOf(5.0,8.0,4.0,14.0,2.5,1.5),
    "Rear door" to listOf(5.0,8.0,4.0,14.0,2.5,1.5),
    "Quarter panel" to listOf(6.0,10.0,5.0,16.0,3.0,2.0),
    "Hood" to listOf(8.0,12.0,6.0,20.0,3.0,2.0),
    "Front bumper" to listOf(6.0,10.0,5.0,16.0,2.0,1.5),
    "Rear bumper" to listOf(6.0,10.0,5.0,16.0,2.0,1.5),
    "Trunk lid" to listOf(5.0,8.0,4.0,14.0,2.5,1.5),
    "Roof" to listOf(10.0,16.0,8.0,24.0,4.0,3.0),
    "Mirror" to listOf(1.0,2.0,1.0,3.0,1.0,0.5),
    // Tailgate and liftgate are independently selectable body panels, not trunk aliases.
    // Values follow similar-sized existing hatch/quarter presets and remain user-editable.
    "Tailgate" to listOf(6.0,10.0,5.0,16.0,3.0,2.0),
    "Liftgate" to listOf(6.0,10.0,5.0,16.0,3.0,2.0)
).apply {
    mapOf("Left front fender" to "Fender", "Right front fender" to "Fender", "Left front door" to "Front door",
        "Right front door" to "Front door", "Left rear door" to "Rear door", "Right rear door" to "Rear door",
        "Left quarter panel" to "Quarter panel", "Right quarter panel" to "Quarter panel", "Left mirror" to "Mirror",
        "Right mirror" to "Mirror", "Bedside left" to "Quarter panel", "Bedside right" to "Quarter panel")
        .forEach { (k,v)-> this[k]=getValue(v) }
}
fun newPanel(id: Int, name: String, mode: String = "full"): Panel {
    val t=templates.getValue(name)
    val p=Panel(id,name,mode)
    applyMode(p,mode)
    return p
}
fun applyMode(p: Panel, mode: String) {
    val t=templates[p.name] ?: templates.getValue("Front door")
    p.mode=mode
    p.primer=if(mode=="full")t[0] else 0.0
    p.base=if(mode=="blend")t[2] else if(mode=="bodywork")0.0 else t[1]
    p.clear=if(mode=="bodywork")0.0 else t[3]
    p.hours=if(mode=="blend")t[5] else if(mode=="bodywork")2.0 else t[4]
}
fun parsePanel(x: JSONObject) = Panel(x.optInt("id",0),x.str("name","Front door"),x.str("mode","full"),
    x.dec("primer"),x.dec("base"),x.dec("clear"),x.dec("bulldog"),x.dec("hours"),x.dec("repairCharge"))

data class Job(
    var customer: String = "", var phone: String = "", var email: String = "",
    var vehicle: String = "", var year: String = "", var code: String = "", var estimate: String = "",
    var date: String = LocalDate.now().toString(), var notes: String = "",
    var extraHours: Double = 0.0, var riHours: Double = 0.0,
    var basecoatPrice: Double? = null, var basecoatSize: Double = 32.0,
    var panels: MutableList<Panel> = mutableListOf()
) {
    fun json(): JSONObject = JSONObject().put("customer",customer).put("phone",phone).put("email",email)
        .put("vehicle",vehicle).put("year",year).put("code",code).put("estimate",estimate).put("date",date)
        .put("notes",notes).put("extraHours",extraHours).put("riHours",riHours)
        .put("basecoatPrice",basecoatPrice ?: JSONObject.NULL).put("basecoatSize",basecoatSize)
    fun panelsJson(): JSONArray = JSONArray().also { a->panels.forEach { a.put(it.json()) } }
}
fun parseJob(x: JSONObject, panels: JSONArray, legacyBase: Product? = null): Job = Job(
    customer=x.str("customer"),phone=x.str("phone"),email=x.str("email"),vehicle=x.str("vehicle"),
    year=x.str("year"),code=x.str("code"),estimate=x.str("estimate"),date=x.str("date",LocalDate.now().toString()),
    notes=x.str("notes"),extraHours=x.dec("extraHours"),riHours=x.dec("riHours"),
    basecoatPrice=if(x.has("basecoatPrice")) if(x.isNull("basecoatPrice") || x.optString("basecoatPrice").isBlank()) null else x.dec("basecoatPrice") else legacyBase?.price,
    basecoatSize=x.dec("basecoatSize",legacyBase?.size ?: 32.0).takeIf { it>0 } ?: 32.0,
    panels=(0 until panels.length()).mapNotNull { panels.optJSONObject(it)?.let(::parsePanel) }.toMutableList()
)

data class Totals(val hours: Double,val labor: Double,val coat: Double,val consumables: Double,
    val materials: Double,val chargedMaterials: Double,val repair: Double,val overhead: Double,
    val discount: Double,val tax: Double,val subtotal: Double,val total: Double,val profit: Double,
    val missing: Set<String>, val unitRates: Map<String,Double?>)
object Pricing {
    fun compute(job: Job, prefs: Preferences): Totals {
        fun perOz(k: String): Double? { val p=prefs.products[k] ?: return null; return if(p.size>0 && p.price!=null) p.price!! / p.size else null }
        fun mix(vararg parts: Pair<String,Double>): Double? {
            val prices=parts.map { perOz(it.first) ?: return null }
            return parts.indices.sumOf { prices[it]*parts[it].second } / parts.sumOf { it.second }
        }
        val rate=mapOf("primer" to mix("primer" to 4.0,"primerHardener" to 1.0,"reducer" to 2.0),
            "base" to if(job.basecoatPrice==null || job.basecoatSize<=0 || perOz("reducer")==null) null
                else ((job.basecoatPrice!!/job.basecoatSize)*2+perOz("reducer")!!)/3,
            "clear" to mix("clear" to 4.0,"clearHardener" to 1.0),"bulldog" to perOz("bulldog"))
        var coat=0.0; val missing=linkedSetOf<String>()
        for(p in job.panels) for((k,volume) in mapOf("primer" to p.primer,"base" to p.base,"clear" to p.clear,"bulldog" to p.bulldog)) {
            if(volume<=0) continue
            if(rate[k]==null) missing+=k else coat+=volume*rate.getValue(k)!!
        }
        val hours=(job.extraHours+job.riHours+job.panels.sumOf { it.hours }).coerceAtLeast(0.0)
        val labor=hours*prefs.rate
        val consumables=if(job.panels.isEmpty())0.0 else prefs.consumables.values.sum()
        val materials=coat+consumables
        val charged=materials*(1+prefs.markup/100)
        val repair=job.panels.sumOf { it.repairCharge }
        val overhead=if(job.panels.isEmpty())0.0 else prefs.overhead
        val subtotal=labor+charged+repair+overhead
        val discount=prefs.discount.coerceAtMost(subtotal)
        val taxable=(subtotal-discount).coerceAtLeast(0.0)
        val tax=taxable*prefs.tax/100
        val total=taxable+tax
        return Totals(hours,labor,coat,consumables,materials,charged,repair,overhead,discount,tax,subtotal,total,
            total-materials-overhead,missing,rate)
    }
}

data class Document(val id: String,val kind: String,val estimateNumber: String,val savedAt: String,
    val job: Job,val prefs: Preferences,val total: Double,val status: String = if(kind=="invoice")"Invoiced" else "Draft") {
    fun json(): JSONObject = JSONObject().put("kind",kind).put("id",id).put("estimateNumber",estimateNumber)
        .put("savedAt",savedAt).put("job",job.json()).put("panels",job.panelsJson())
        .put("pref",prefs.json()).put("total",total)
}
fun parseDocument(obj: JSONObject, status: String? = null): Document {
    val pref=parsePrefs(obj.obj("pref")); val kind=obj.str("kind","estimate")
    val j=parseJob(obj.obj("job"),obj.arr("panels"),pref.products["base"])
    return Document(obj.str("id"),kind,obj.str("estimateNumber",obj.str("id")),obj.str("savedAt"),j,pref,
        obj.dec("total"),status ?: if(kind=="invoice")"Invoiced" else "Draft")
}
fun validateBackup(b: JSONObject) {
    require(b.str("format")=="paintquote-pro-backup" && b.optInt("schema")==1) { "Not a PaintQuote Pro schema 1 backup" }
    require(b.has("preferences") && b.obj("preferences").has("products") && b.obj("preferences").has("settings")) { "Missing pricing" }
    val history=b.optJSONObject("history") ?: error("Missing history")
    val records=history.optJSONArray("records") ?: error("Missing records")
    require(history.optInt("nextEstimate",0)>0 && history.optInt("nextInvoice",0)>0) { "Invalid numbering" }
    require(records.length()<=20000) { "Backup exceeds record limit" }
    val ids=mutableSetOf<String>()
    for(i in 0 until records.length()) {
        val x=records.optJSONObject(i) ?: error("Invalid record $i")
        require(x.str("kind") in listOf("estimate","invoice") && x.str("id").isNotBlank() &&
            x.optJSONObject("job")!=null && x.optJSONArray("panels")!=null && x.optJSONObject("pref")!=null) { "Invalid record $i" }
        require(ids.add(x.str("id"))) { "Duplicate document ID" }
    }
}