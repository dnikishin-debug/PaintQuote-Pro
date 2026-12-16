package com.paintquote.pro

import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.time.OffsetDateTime

private val racing=Color(0xFFD71920)
private val graphite=Color(0xFF1C1E23)
private val silver=Color(0xFFA1A7B0)
private val green=Color(0xFF22C55E)
private val statuses=listOf("Draft","Estimate sent","Approved","Scheduled","In progress","Completed","Invoiced","Paid","Declined")

class MainActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState)
        val repo=Repository(applicationContext)
        setContent { PaintQuoteApp(repo) }
    }
}
@Composable
fun PaintQuoteApp(repo:Repository) {
    val context=LocalContext.current
    val scope= rememberCoroutineScope()
    var ready by remember { mutableStateOf(false) }
    var prefs by remember { mutableStateOf(Preferences()) }
    var records by remember { mutableStateOf<List<Document>>(emptyList()) }
    var dark by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf("Home") }
    var step by remember { mutableIntStateOf(0) }
    var job by remember { mutableStateOf(Job()) }
    var selected by remember { mutableIntStateOf(-1) }
    var revision by remember { mutableIntStateOf(0) }
    var preview by remember { mutableStateOf<Document?>(null) }
    var pendingDelete by remember { mutableStateOf<Pair<Document,String>?>(null) }
    var pendingRestore by remember { mutableStateOf<String?>(null) }
    var snackbar by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("sedan") }
    var side by remember { mutableStateOf("top") }
    fun refresh() { revision++ }
    fun updatedPrefs() { refresh();scope.launch { runCatching{repo.savePrefs(prefs)}.onFailure { snackbar=it.message } } }
    fun initializeNew() { job=Job();step=0;selected=-1;tab="Estimate";refresh();scope.launch{job.estimate=repo.next("estimate");refresh()} }
    fun recordFromForm():Document = Document(job.estimate.ifBlank{"PREVIEW"},"estimate",job.estimate,
        OffsetDateTime.now().toString(),deepCopy(job),parsePrefs(prefs.json()),Pricing.compute(job,prefs).total)
    fun saveEstimate(after:(Document)->Unit = {}) { scope.launch { runCatching { repo.saveEstimate(job,prefs) }
        .onSuccess { records=repo.records();job.estimate=it.id;refresh();after(it);snackbar="Estimate ${it.id} saved" }
        .onFailure { snackbar="Save failed: ${it.message}" } } }
    fun openRecord(doc:Document) {
        if(doc.kind=="invoice")preview=doc else {job=deepCopy(doc.job);job.estimate=doc.id;prefs=parsePrefs(doc.prefs.json());step=3;selected=-1;tab="Estimate";refresh()}
    }
    val exportLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri!=null)scope.launch {runCatching { val json=repo.exportBackup();withContext(Dispatchers.IO) {context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error("Cannot write file") } }
            .onSuccess {snackbar="Backup saved outside the app"}.onFailure{snackbar=it.message} }
    }
    val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {uri ->
        if(uri!=null)scope.launch {runCatching {withContext(Dispatchers.IO) {context.contentResolver.openInputStream(uri)?.use { it.reader().readText() } ?: error("Cannot read file") }}
            .onSuccess {pendingRestore=it}.onFailure{snackbar=it.message} }
    }
    val pdfLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val doc=preview
        if(uri!=null && doc!=null) scope.launch {runCatching {withContext(Dispatchers.IO) {
            val bytes=DocumentMaker.pdf(context,doc)
            context.contentResolver.openOutputStream(uri)?.use {it.write(bytes)} ?: error("Cannot open PDF destination")
        }}.onSuccess{snackbar="PDF saved"}.onFailure{snackbar="PDF failed: ${it.message}"}}
    }
    LaunchedEffect(Unit) {
        runCatching {prefs=repo.prefs();records=repo.records();dark=repo.theme()!="light";job.estimate=repo.next("estimate")}
            .onFailure { snackbar="Data initialization failed: ${it.message}" }
        ready=true
    }
    val bg=if(dark)Color(0xFF101114) else Color(0xFFF5F6F8)
    val card=if(dark)graphite else Color.White
    val ink=if(dark)Color(0xFFF5F5F5) else Color(0xFF1C1E23)
    val palette=if(dark)darkColorScheme(primary=racing,background=bg,surface=card,onSurface=ink,onBackground=ink)
                else lightColorScheme(primary=racing,background=bg,surface=card,onSurface=ink,onBackground=ink)
    val redraw = revision // Observe invalidation for mutable nested job/pref fields.
    MaterialTheme(colorScheme=palette) {
        @Suppress("UNUSED_VARIABLE") val renderToken = redraw
        Scaffold(containerColor=bg,bottomBar={
            NavigationBar(containerColor=card) {listOf("Home","Estimate","Jobs","Materials","More").forEach { name ->
                NavigationBarItem(selected=tab==name && preview==null,onClick={preview=null;tab=name},
                    icon={Text(when(name){"Home"->"⌂";"Estimate"->"✎";"Jobs"->"▤";"Materials"->"◈";else->"⚙"},fontSize=20.sp)},
                    label={Text(name,fontSize=10.sp)},alwaysShowLabel=true)
            }}
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().background(card).padding(horizontal=16.dp,vertical=9.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {Text("PAINTQUOTE PRO",fontWeight=FontWeight.Black,fontSize=20.sp,letterSpacing=1.sp)
                        Text("DC AUTO PAINTING • OFFLINE",fontSize=10.sp,color=silver) }
                    Text("v3.0",color=racing,fontWeight=FontWeight.Bold)
                }
                if(!ready) { CircularProgressIndicator(Modifier.padding(24.dp));return@Column }
                if(preview!=null) {
                    val doc=preview!!
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                        Section("Customer ${if(doc.kind=="invoice")"Invoice" else "Quote"}") {
                            Logo();Text("${doc.id} • ${doc.job.customer}",fontSize=18.sp,fontWeight=FontWeight.Bold)
                            Text("${doc.job.year} ${doc.job.vehicle} • ${doc.job.code}")
                            Text("Total: ${dollars(doc.total)}",fontSize=27.sp,color=racing,fontWeight=FontWeight.Black)
                            doc.job.panels.forEach {Text("${it.name} — ${it.mode} — ${it.hours} hr")}
                            Text(doc.job.notes)
                            if(Pricing.compute(doc.job,doc.prefs).missing.isNotEmpty())Text("PRELIMINARY: Missing material prices",color=racing)
                        }
                        Section("Finalize & Deliver") {
                            Action("← Back",false) {preview=null}
                            Action("Download PDF") {pdfLauncher.launch("DC_Auto_Painting_${doc.id}.pdf")}
                            Action("Print Quote",false) {runCatching{DocumentMaker.print(context,doc)}.onFailure{snackbar=it.message}}
                            Action("Text Quote (Send JPEG)") {runCatching {DocumentMaker.shareJpeg(context,doc,false)}.onFailure{snackbar=it.message}}
                            Action("Email Quote (Send JPEG)",false) {runCatching {DocumentMaker.shareJpeg(context,doc,true)}.onFailure{snackbar=it.message}}
                            if(doc.kind=="estimate")Action("Create Invoice",false) {scope.launch {runCatching {repo.createInvoice(doc)}.onSuccess {records=repo.records();preview=it}.onFailure {snackbar=it.message}}}
                        }
                    }
                } else when(tab) {
                    "Home" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                        Section("DC AUTO PAINTING • ESTIMATING STUDIO") {
                            Logo();Text("Ready for the next job.",fontSize=25.sp,fontWeight=FontWeight.Black)
                            Text("Professional automotive estimating, entirely offline.",color=silver)
                            Action("＋ New Estimate") {initializeNew()}
                        }
                        val estimates=records.filter{it.kind=="estimate"};val invoices=records.filter{it.kind=="invoice"}
                        val open=estimates.count{it.status in listOf("Draft","Estimate sent")}
                        val active=estimates.count{it.status in listOf("Approved","Scheduled","In progress")}
                        val unpaid=invoices.count{it.status!="Paid"}
                        Section("Business overview") {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){ Metric("Open estimates","$open");Metric("Active jobs","$active") }
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){ Metric("Unpaid invoices","$unpaid");Metric("Invoiced this month",dollars(invoices.filter{it.savedAt.startsWith(java.time.LocalDate.now().toString().take(7))}.sumOf{it.total})) }
                        }
                        Section("Recent activity") {records.take(5).forEach {Text("${it.id} • ${it.job.customer} • ${dollars(it.total)}",Modifier.clickable{openRecord(it)}.padding(8.dp))}}
                    }
                    "Estimate" -> {
                        val totals=Pricing.compute(job,prefs)
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(8.dp)) {
                                listOf("Customer","Vehicle","Panels","Pricing","Finalize").forEachIndexed {i,name->
                                    FilterChip(selected=step==i,onClick={step=i},label={Text("${i+1} $name")},modifier=Modifier.padding(end=5.dp))
                                }
                            }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=14.dp)) {
                                when(step) {
                                    0 -> Section("01 • Customer") {
                                        Entry("Customer name",job.customer){job.customer=it;refresh()}
                                        Entry("Phone",job.phone){job.phone=it;refresh()}
                                        Entry("Email",job.email){job.email=it;refresh()}
                                    }
                                    1 -> Section("02 • Vehicle") {
                                        Entry("Year",job.year){job.year=it;refresh()}
                                        Entry("Make and model",job.vehicle){job.vehicle=it;refresh()}
                                        Entry("Paint code",job.code){job.code=it;refresh()}
                                        Entry("Date",job.date){job.date=it;refresh()}
                                    }
                                    2 -> {
                                        Section("03 • Interactive vehicle selector") {
                                            Row(Modifier.horizontalScroll(rememberScrollState())) {listOf("sedan","coupe","suv","pickup").forEach { v-> FilterChip(body==v,{body=v},label={Text(v.uppercase())},modifier=Modifier.padding(end=6.dp)) }}
                                            Row(Modifier.horizontalScroll(rememberScrollState())) {listOf("top","driver","passenger").forEach { v->FilterChip(side==v,{side=v},label={Text(v)},modifier=Modifier.padding(end=6.dp)) }}
                                            VehicleDiagram(body,side,job.panels,{ name->
                                                val p=job.panels.firstOrNull {it.name==name} ?: newPanel((job.panels.maxOfOrNull{it.id}?:0)+1,name).also{job.panels.add(it)}
                                                selected=p.id;refresh()
                                            })
                                            Text("Tap a panel to add/edit. Red = refinish, blue = blend, orange = bodywork.",fontSize=11.sp,color=silver)
                                        }
                                        Section("Panel list • fallback") {
                                            PanelDropdown(templates.keys.toList()) { name-> val p=newPanel((job.panels.maxOfOrNull{it.id}?:0)+1,name);job.panels.add(p);selected=p.id;refresh() }
                                            job.panels.forEach {p-> Row(verticalAlignment=Alignment.CenterVertically) {
                                                TextButton(onClick={selected=p.id}){Text(p.name,modifier=Modifier.weight(1f,fill=false))}
                                                Spacer(Modifier.weight(1f));TextButton(onClick={job.panels.removeAll{it.id==p.id};selected=-1;refresh()}){Text("Remove",color=racing)}
                                            }}
                                        }
                                        job.panels.find{it.id==selected}?.let { p ->Section("Edit • ${p.name}") {
                                            Row(Modifier.horizontalScroll(rememberScrollState())) {listOf("full","blend","bodywork").forEach{mode->FilterChip(p.mode==mode,{applyMode(p,mode);refresh()},label={Text(mode)},modifier=Modifier.padding(end=5.dp))}}
                                            NumberEntry("Labor hours",p.hours){p.hours=it;refresh()}
                                            NumberEntry("Mixed primer (oz)",p.primer){p.primer=it;refresh()}
                                            NumberEntry("Mixed basecoat (oz)",p.base){p.base=it;refresh()}
                                            NumberEntry("Mixed clearcoat (oz)",p.clear){p.clear=it;refresh()}
                                            NumberEntry("Bulldog promoter (oz)",p.bulldog){p.bulldog=it;refresh()}
                                            NumberEntry("Additional repair charge ($)",p.repairCharge){p.repairCharge=it;refresh()}
                                        }}
                                    }
                                    3 -> Section("04 • Labor & Adjustments") {
                                        NumberEntry("Hourly labor rate ($)",prefs.rate){prefs.rate=it;updatedPrefs()}
                                        NumberEntry("Material markup (%)",prefs.markup){prefs.markup=it;updatedPrefs()}
                                        NumberEntry("Garage / equipment fee ($)",prefs.overhead){prefs.overhead=it;updatedPrefs()}
                                        NumberEntry("Discount ($)",prefs.discount){prefs.discount=it;updatedPrefs()}
                                        NumberEntry("Applicable tax (%)",prefs.tax){prefs.tax=it;updatedPrefs()}
                                        NumberEntry("Basecoat purchase price ($, this job)",job.basecoatPrice,allowEmpty=true){job.basecoatPrice=it;refresh()}
                                        NumberEntry("Basecoat container size (fl oz)",job.basecoatSize){job.basecoatSize=it;refresh()}
                                        NumberEntry("Additional bodywork hours",job.extraHours){job.extraHours=it;refresh()}
                                        NumberEntry("R&I hours",job.riHours){job.riHours=it;refresh()}
                                        Text("Color-specific basecoat price is saved per job, not in Materials.",fontSize=12.sp,color=silver)
                                    }
                                    4 -> Section("05 • Finalize & Deliver") {
                                        Text("Estimate ${job.estimate}",fontWeight=FontWeight.Bold)
                                        Text("${job.customer} • ${job.year} ${job.vehicle}")
                                        Text("${job.panels.size} panels • ${dollars(totals.total)}",fontSize=23.sp,color=racing,fontWeight=FontWeight.Bold)
                                        Entry("Work notes",job.notes){job.notes=it;refresh()}
                                        if(totals.missing.isNotEmpty())Text("Missing prices: ${totals.missing.joinToString()}. Preliminary total only.",color=racing)
                                        Action("View Quote") {preview=recordFromForm()}
                                        Action("Save Estimate") {saveEstimate()}
                                        Action("Save & Deliver") {saveEstimate {preview=it} }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                                    if(step>0)TextButton(onClick={step--}){Text("← Back")}
                                    if(step<4)Button(onClick={step++}){Text("Continue →")}
                                    TextButton(onClick={initializeNew()}){Text("Clear",color=silver)}
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            Row(Modifier.fillMaxWidth().background(card).padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                                Text("${totals.hours} labor hours",color=silver)
                                Text(dollars(totals.total),fontWeight=FontWeight.Black,color=green,fontSize=18.sp)
                            }
                        }
                    }
                    "Jobs" -> Column(Modifier.fillMaxSize().padding(14.dp)) {
                        Entry("Search customers, vehicles or document numbers",search){search=it}
                        LazyColumn {items(records.filter{ listOf(it.id,it.job.customer,it.job.vehicle,it.estimateNumber).any{s->s.contains(search,true)} },key={it.id}){doc ->
                            Section("${doc.id} • ${doc.kind.uppercase()}") {
                                Text("${doc.job.customer} • ${doc.job.year} ${doc.job.vehicle}")
                                Text("${dollars(doc.total)} • ${doc.savedAt.take(10)}")
                                Dropdown(statuses,doc.status,"Status") {status->scope.launch{repo.status(doc.id,status);records=repo.records()}}
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(onClick={openRecord(doc)},modifier=Modifier.weight(1f)){Text(if(doc.kind=="invoice")"View" else "Edit")}
                                    OutlinedButton(onClick={preview=doc},modifier=Modifier.weight(1f)){Text("Deliver")}
                                    if(doc.kind=="estimate")OutlinedButton(onClick={scope.launch {runCatching{repo.createInvoice(doc)}.onSuccess{records=repo.records();preview=it}.onFailure{snackbar=it.message}}},modifier=Modifier.weight(1f)){Text("Invoice")}
                                }
                                Row { TextButton(onClick={pendingDelete=doc to (if(doc.kind=="invoice")"invoice" else "quote")}) {Text("Delete ${doc.kind}",color=racing)}
                                    TextButton(onClick={pendingDelete=doc to "job"}) {Text("Delete entire job",color=racing)} }
                            }
                        }}
                    }
                    "Materials" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                        Section("Product prices • US fluid ounces") {
                            prefs.products.values.filter{it.key!="base"}.forEach { p ->
                                Text(p.name,fontWeight=FontWeight.Bold)
                                NumberEntry("Container size (fl oz)",p.size){prefs.products[p.key]=p.copy(size=it);updatedPrefs()}
                                NumberEntry("Purchase price ($)",p.price,allowEmpty=true){prefs.products[p.key]=p.copy(price=it);updatedPrefs()}
                            }
                        }
                        Section("Mixing ratios") {Text("Primer 4:1:2 • Basecoat 2:1 • Clear 4:1 • Bulldog optional, undiluted")
                            Text("Follow current product technical data sheets.",color=silver) }
                    }
                    "More" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                        Section("Appearance") {Row {FilterChip(dark,{dark=true;scope.launch{repo.setTheme("dark")}},label={Text("Dark")});Spacer(Modifier.width(10.dp));FilterChip(!dark,{dark=false;scope.launch{repo.setTheme("light")}},label={Text("Light")})}}
                        Section("Default rates & consumables") {
                            NumberEntry("Hourly rate ($)",prefs.rate){prefs.rate=it;updatedPrefs()}
                            NumberEntry("Material markup (%)",prefs.markup){prefs.markup=it;updatedPrefs()}
                            prefs.consumables.toMap().forEach{(key,value)->NumberEntry(key.replaceFirstChar{it.uppercase()},value){prefs.consumables[key]=it;updatedPrefs()}}
                        }
                        Section("Backup & Restore") {
                            Text("Export a JSON backup before deleting data or updating. Restore replaces all saved documents and settings.")
                            Action("Export backup JSON") {exportLauncher.launch("PaintQuote-Pro-backup.json")}
                            Action("Restore backup JSON",false) {importLauncher.launch(arrayOf("application/json","text/plain","*/*"))}
                            Text("Existing v2.2 backup files (schema 1) are supported. In-place migration of legacy WebView localStorage requires an exported backup.",color=silver,fontSize=12.sp)
                        }
                        Text("PaintQuote Pro v3.0 • DC Auto Painting • No network account",fontSize=11.sp,color=silver)
                    }
                }
            }
        }
        snackbar?.let { message-> AlertDialog(onDismissRequest={snackbar=null},confirmButton={TextButton(onClick={snackbar=null}){Text("OK")}},title={Text("PaintQuote Pro")},text={Text(message)}) }
        pendingDelete?.let { (doc,scopeType)->
            AlertDialog(onDismissRequest={pendingDelete=null},title={Text("Delete ${if(scopeType=="job")"entire job" else scopeType}?")},
                text={Text(if(scopeType=="job")"Delete estimate ${doc.estimateNumber} and ALL linked invoices? Document numbers are never reused." else "Permanently delete ${doc.id}? Related documents remain. This cannot be undone without a backup.")},
                confirmButton={Button(onClick={pendingDelete=null;scope.launch {runCatching{repo.delete(doc.id,scopeType)}.onSuccess{records=repo.records();if(preview?.id==doc.id)preview=null}.onFailure{snackbar=it.message}}}){Text("Delete")}},
                dismissButton={TextButton(onClick={pendingDelete=null}){Text("Cancel")}})
        }
        pendingRestore?.let { data->
            AlertDialog(onDismissRequest={pendingRestore=null},title={Text("Replace existing data?")},
                text={Text("Restore will permanently replace all current saved estimates, invoices, numbering, prices and preferences. Keep a separate backup first.")},
                confirmButton={Button(onClick={pendingRestore=null;scope.launch{runCatching{repo.importBackup(data)}.onSuccess{prefs=repo.prefs();records=repo.records();dark=repo.theme()!="light";initializeNew();snackbar="Backup restored"}.onFailure{snackbar="Restore failed: ${it.message}"}}}){Text("Restore")}},
                dismissButton={TextButton(onClick={pendingRestore=null}){Text("Cancel")}})
        }
    }
}

@Composable private fun Section(title:String,content:@Composable ColumnScope.()->Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom=12.dp),shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp)
            HorizontalDivider(color=silver.copy(alpha=.25f))
            content()
        }
    }
}
@Composable private fun Logo() {
    val c=LocalContext.current
    val logo=remember {BitmapFactory.decodeResource(c.resources,R.drawable.dc_auto_painting_logo).asImageBitmap()}
    androidx.compose.foundation.Image(logo,"DC Auto Painting logo",Modifier.fillMaxWidth().height(145.dp))
}
@Composable private fun Action(label:String,primary:Boolean=true,onClick:()->Unit) {
    if(primary) Button(onClick,Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(11.dp)) {Text(label)}
    else OutlinedButton(onClick,Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(11.dp)) {Text(label)}
}
@Composable private fun Entry(label:String,value:String,onChange:(String)->Unit) {
    OutlinedTextField(value,onChange,label={Text(label)},singleLine=label!="Work notes",modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp))
}
@Composable private fun NumberEntry(label:String,value:Double?,allowEmpty:Boolean,onChange:(Double?)->Unit) {
    var text by remember(label,value) {mutableStateOf(value?.toString() ?: "")}
    OutlinedTextField(text,{s->text=s;if(s.isBlank() && allowEmpty)onChange(null) else s.toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0}?.let {onChange(it)}},
        label={Text(label)},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true,modifier=Modifier.fillMaxWidth())
}
@Composable private fun NumberEntry(label:String,value:Double,onChange:(Double)->Unit) = NumberEntry(label,value,false){it?.let(onChange)}
@Composable private fun Metric(label:String,value:String){ Column(Modifier.width(156.dp).padding(8.dp)) {Text(value,fontSize=24.sp,fontWeight=FontWeight.Black,color=racing);Text(label,fontSize=11.sp,color=silver)} }
@Composable private fun Dropdown(options:List<String>,selected:String,label:String,onSelect:(String)->Unit) {
    var expanded by remember {mutableStateOf(false)}
    Box {OutlinedButton(onClick={expanded=true}) {Text("$label: $selected",maxLines=1,overflow=TextOverflow.Ellipsis)}
        DropdownMenu(expanded, onDismissRequest={expanded=false}){options.forEach {DropdownMenuItem(text={Text(it)},onClick={onSelect(it);expanded=false})} }
    }
}
@Composable private fun PanelDropdown(names:List<String>,onSelect:(String)->Unit) {
    var current by remember{ mutableStateOf(names.first()) }
    Dropdown(names,current,"Add panel") {current=it;onSelect(it)}
}

/** Touch-sensitive simplified car silhouette; selecting a zone edits the corresponding named panel. */
@Composable private fun VehicleDiagram(body:String,view:String,panels:List<Panel>,onTap:(String)->Unit) {
    val zones=if(view=="top")listOf("Front bumper","Hood","Roof","Trunk lid","Rear bumper","Left front fender","Right front fender")
              else if(body=="pickup")listOf("Front bumper","Fender","Front door","Rear door","Bedside left","Rear bumper")
              else listOf("Front bumper","Fender","Front door","Rear door","Quarter panel","Rear bumper")
    Column {
        Canvas(Modifier.fillMaxWidth().height(205.dp).pointerInput(body,view,panels,panels.size) {
            detectTapGestures { offset->val index=((offset.x/size.width)*zones.size).toInt().coerceIn(0,zones.lastIndex);onTap(zones[index]) }
        }) {
            val w=size.width;val h=size.height
            val outline=Path().apply {
                moveTo(w*.04f,h*.62f);lineTo(w*.13f,h*.32f);lineTo(w*.31f,h*.25f)
                lineTo(w*.42f,h*.12f);lineTo(w*.64f,h*.12f);lineTo(w*.75f,h*.30f)
                lineTo(w*.92f,h*.33f);lineTo(w*.98f,h*.60f);lineTo(w*.93f,h*.82f)
                lineTo(w*.05f,h*.82f);close()
            }
            drawPath(outline,Color(0xFF353A43))
            zones.forEachIndexed {i,name ->
                val x0=w*(.045f+.91f*i/zones.size);val x1=w*(.045f+.91f*(i+1)/zones.size)
                val p=panels.firstOrNull{it.name==name || (name=="Fender" && it.name.contains("fender",true))}
                val color=when(p?.mode){"full"->racing;"blend"->Color(0xFF2366B7);"bodywork"->Color(0xFFDC8C29);else->Color(0xFF5B626D)}
                drawRect(color,Offset(x0,h*.37f),androidx.compose.ui.geometry.Size((x1-x0)-4f,h*.32f))
            }
            drawPath(outline,Color(0xFFB6BEC9),style=Stroke(3f,cap=StrokeCap.Round))
        }
        Text("$body • $view view • simplified interactive schematic",fontSize=11.sp,color=silver)
        Text("Tap a zone, or use the precise panel list below.",fontSize=11.sp,color=silver)
    }
}
