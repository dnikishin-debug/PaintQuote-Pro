package com.paintquote.pro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val carbon302=Color(0xFF14191E)
private val metallic302=Color(0xFF9AABB7)
private val accent302=Color(0xFFE3252A)
private val green302=Color(0xFF29E471)
private val blue302=Color(0xFF3D81E4)
private val orange302=Color(0xFFEA9B3D)

@Composable
private fun StudioChip302(label:String, selected:Boolean, onClick:()->Unit) {
    val shape=RoundedCornerShape(11.dp)
    Box(Modifier.padding(end=5.dp).border(1.dp,if(selected)Color(0xFFE7ADB0) else metallic302,shape)
        .background(if(selected) Brush.verticalGradient(listOf(Color(0xFFF85B5F),Color(0xFFB70711)))
                    else Brush.verticalGradient(listOf(Color(0xFF313B45),Color(0xFF151B20))),shape)) {
        TextButton(onClick=onClick,contentPadding=PaddingValues(horizontal=13.dp,vertical=3.dp)) {
            Text(label,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
private fun StudioField302(label:String, value:Double, onChange:(Double)->Unit, step:Double=.5) {
    Row(Modifier.fillMaxWidth().padding(vertical=2.dp),verticalAlignment=Alignment.CenterVertically) {
        Text(label,Modifier.weight(1f),fontSize=12.sp,color=Color(0xFFDFE6EB),maxLines=2)
        OutlinedButton(onClick={onChange((value-step).coerceAtLeast(0.0))},
            contentPadding=PaddingValues(0.dp),modifier=Modifier.size(39.dp)) {Text("−",fontSize=18.sp)}
        var edit by remember(value) {mutableStateOf(String.format(Locale.US,"%.2f",value))}
        OutlinedTextField(edit,{s->
            edit=s
            s.toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0.0}?.let(onChange)
        },modifier=Modifier.width(86.dp).padding(horizontal=3.dp),singleLine=true,
            keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
            textStyle=LocalTextStyle.current.copy(fontSize=13.sp,color=Color.White),
            colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=metallic302,unfocusedBorderColor=Color(0xFF53606B)))
        OutlinedButton(onClick={onChange(value+step)},
            contentPadding=PaddingValues(0.dp),modifier=Modifier.size(39.dp)) {Text("+",fontSize=18.sp)}
    }
}

/**
 * Drop-in PANEL STEP. Call inside the existing v3.0.1 panel step only;
 * leave all other steps, repository, document delivery, navigation and rates unchanged.
 * Parameter names match the Domain.kt fields in the previously supplied v3.0 source.
 */
@Composable
fun Studio302PanelStep(job:Job, prefs:Preferences, onChanged:()->Unit) {
    var body by remember { mutableStateOf("sedan") }
    var view by remember { mutableStateOf("driver") }
    var activeId by remember { mutableStateOf<Int?>(null) }
    val total=Pricing.compute(job,prefs)
    fun choosePanel(name:String) {
        val panel=job.panels.firstOrNull {it.name.equals(name,true)}
            ?:newPanel((job.panels.maxOfOrNull{it.id}?:0)+1,name).also {job.panels.add(it)}
        activeId=panel.id
        onChanged()
    }
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Text("03  /  DC AUTO PAINTING • VEHICLE PANEL STUDIO",fontWeight=FontWeight.Bold,color=Color.White,fontSize=15.sp)
        HorizontalDivider(color=metallic302.copy(alpha=.5f))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            listOf("sedan","coupe","suv","pickup").forEach {t->StudioChip302(t.uppercase(),body==t){body=t;view="driver"}}
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            listOf("top","driver","passenger","front","rear").forEach {v->StudioChip302(v.uppercase(),view==v){view=v}}
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // The selector's height is derived from the preview area; safe on phones and tablets.
            VehicleStudio302(body,view,job.panels,activeId,::choosePanel)
        }
        Text("● FULL     ● BLEND     ● BODYWORK     ◯ ACTIVE",
            color=metallic302,fontSize=11.sp)
        val editor=job.panels.firstOrNull{it.id==activeId}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Text("SELECTED PANELS · ${job.panels.size}",fontWeight=FontWeight.Bold,color=Color.White)
            Text(String.format(Locale.US,"$%,.2f",total.total),fontWeight=FontWeight.Black,color=green302,fontSize=19.sp)
        }
        job.panels.forEach {panel->
            Row(Modifier.fillMaxWidth().background(Color(0xFF222A31),RoundedCornerShape(6.dp)).padding(4.dp),
                verticalAlignment=Alignment.CenterVertically) {
                val col=when(panel.mode) {"full"->accent302;"blend"->blue302;"bodywork"->orange302;else->metallic302}
                Text("●",color=col)
                TextButton(onClick={activeId=panel.id},modifier=Modifier.weight(1f)) {
                    Text(panel.name,color=Color.White,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Text(String.format(Locale.US,"%.1fh",panel.hours),fontSize=11.sp,color=metallic302)
                TextButton(onClick={job.panels.removeAll{it.id==panel.id};if(activeId==panel.id)activeId=null;onChanged()}) {
                    Text("✕",color=accent302,fontSize=16.sp)
                }
            }
        }
        // Selectable fallback for panels not easily hit in the illustration.
        var addMenu by remember{mutableStateOf(false)}
        Box {
            OutlinedButton(onClick={addMenu=true}) {Text("＋ Add a panel from list")}
            DropdownMenu(expanded=addMenu,onDismissRequest={addMenu=false}) {
                listOf("Hood","Roof","Trunk lid","Liftgate","Tailgate","Front bumper","Rear bumper",
                    "Left front fender","Right front fender","Left front door","Right front door",
                    "Left rear door","Right rear door","Left quarter panel","Right quarter panel",
                    "Left bedside","Right bedside").forEach {name->
                    DropdownMenuItem(text={Text(name)},onClick={addMenu=false;choosePanel(name)})
                }
            }
        }
        editor?.let{ p->
            Column(Modifier.fillMaxWidth().border(1.dp,metallic302,RoundedCornerShape(10.dp))
                .background(carbon302).padding(10.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text("EDIT • ${p.name}",fontWeight=FontWeight.Bold,color=Color.White)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("full","blend","bodywork").forEach{mode->
                        StudioChip302(mode.uppercase(),p.mode==mode){applyMode(p,mode);onChanged()}
                    }
                }
                StudioField302("Labor hours",p.hours,{p.hours=it;onChanged()})
                StudioField302("Primer (mixed oz)",p.primer,{p.primer=it;onChanged()})
                StudioField302("Basecoat (mixed oz)",p.base,{p.base=it;onChanged()})
                StudioField302("Clearcoat (mixed oz)",p.clear,{p.clear=it;onChanged()})
                StudioField302("Promoter (oz)",p.bulldog,{p.bulldog=it;onChanged()})
                StudioField302("Repair charge ($)",p.repairCharge,{p.repairCharge=it;onChanged()},5.0)
            }
        }
        Text("${String.format(Locale.US,"%.1f",total.hours)} labor hours. Pricing uses this job’s existing settings; missing product prices remain flagged at Finalize.",
            fontSize=11.sp,color=metallic302)
    }
}
