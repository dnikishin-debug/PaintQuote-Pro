package com.paintquote.pro

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Each polygon uses coordinates normalized to the *actual bundled* transparent bitmap,
 * not to the entire Compose container. Boundaries are hand-aligned to visible panel
 * seams on the 20 supplied photo assets; they are approximate rather than OEM CAD maps.
 * Left means driver side, right means passenger side. No side is merged or renamed.
 */
internal data class StudioZone(val name:String, val vertices:List<Pair<Float,Float>>) {
    fun contains(x:Float,y:Float):Boolean {
        var inside=false
        var j=vertices.lastIndex
        for(i in vertices.indices) {
            val a=vertices[i]; val b=vertices[j]
            if((a.second>y)!=(b.second>y) &&
                x < (b.first-a.first)*(y-a.second)/(b.second-a.second)+a.first) inside=!inside
            j=i
        }
        return inside
    }
}
private fun region(n:String,vararg v:Pair<Float,Float>)=StudioZone(n,v.toList())
private fun box(n:String,l:Float,t:Float,r:Float,b:Float) =
    region(n,l to t,r to t,r to b,l to b)

internal fun studioZones(body:String,view:String):List<StudioZone> {    // Detailed passenger-side sedan geometry.
    // Coordinates are normalized to vehicle_sedan_passenger.png.
    if (body == "sedan" && view == "passenger") {
        return listOf(
            region("Rear bumper",
                0.0593f to 0.4564f,
    0.0566f to 0.4899f,
    0.0512f to 0.5235f,
    0.0458f to 0.5638f,
    0.0431f to 0.6174f,
    0.0458f to 0.6644f,
    0.0566f to 0.7047f,
    0.0809f to 0.7315f,
    0.1159f to 0.7450f,
    0.1509f to 0.7517f,
    0.1536f to 0.6711f,
    0.1563f to 0.6174f,
    0.1590f to 0.5705f,
    0.1482f to 0.5503f,
    0.1321f to 0.5369f,
    0.1159f to 0.5302f,
    0.0997f to 0.5101f,
    0.0836f to 0.4899f,
    0.0701f to 0.4698f
            ),

            region("Right quarter panel",
                0.0620f to 0.3356f,
    0.0997f to 0.3289f,
    0.1294f to 0.3154f,
    0.1617f to 0.2886f,
    0.1941f to 0.2617f,
    0.2237f to 0.2282f,
    0.2507f to 0.2148f,
    0.2615f to 0.2282f,
    0.2453f to 0.2550f,
    0.2291f to 0.2819f,
    0.2426f to 0.3087f,
    0.2588f to 0.3289f,
    0.2615f to 0.3758f,
    0.2695f to 0.4228f,
    0.2803f to 0.4698f,
    0.2911f to 0.5302f,
    0.3019f to 0.5839f,
    0.3127f to 0.6443f,
    0.3261f to 0.7450f,
    0.3046f to 0.7450f,
    0.2992f to 0.6644f,
    0.2911f to 0.6107f,
    0.2749f to 0.5705f,
    0.2534f to 0.5436f,
    0.2318f to 0.5302f,
    0.2075f to 0.5369f,
    0.1860f to 0.5570f,
    0.1725f to 0.5906f,
    0.1590f to 0.6510f,
    0.1536f to 0.7450f,
    0.1509f to 0.6577f,
    0.1536f to 0.6040f,
    0.1617f to 0.5705f,
    0.1752f to 0.5369f,
    0.1563f to 0.5235f,
    0.1321f to 0.5101f,
    0.1105f to 0.4899f,
    0.0943f to 0.4564f,
    0.0863f to 0.4161f,
    0.0997f to 0.3893f,
    0.1186f to 0.3691f,
    0.0997f to 0.3691f,
    0.0782f to 0.3624f,
    0.0647f to 0.3490f
            ),

            region("Right rear door",
    .259f to .349f,
    .299f to .349f,
    .364f to .356f,
    .426f to .362f,
    .469f to .362f,
    .469f to .450f,
    .469f to .597f,
    .472f to .758f,
    .412f to .758f,
    .356f to .758f,
    .334f to .745f,
    .321f to .711f,
    .313f to .664f,
    .305f to .617f,
    .294f to .570f,
    .280f to .517f,
    .270f to .470f,
    .261f to .430f,
    .256f to .396f,
    .256f to .376f
),

            region("Right front door",
    .469f to .363f,
    .560f to .370f,
    .630f to .378f,
    .680f to .397f,
    .691f to .445f,
    .694f to .590f,
    .690f to .735f,
    .681f to .759f,
    .580f to .759f,
    .473f to .759f,
    .469f to .600f,
    .469f to .450f
),

            region("Right front fender",
               0.6900f to 0.3893f,
    0.7305f to 0.3960f,
    0.7709f to 0.4094f,
    0.8086f to 0.4228f,
    0.8356f to 0.4362f,
    0.8571f to 0.4564f,
    0.8652f to 0.4765f,
    0.8491f to 0.4832f,
    0.8356f to 0.4832f,
    0.8383f to 0.5101f,
    0.8491f to 0.5436f,
    0.8598f to 0.5906f,
    0.8625f to 0.6510f,
    0.8598f to 0.7114f,
    0.8518f to 0.7181f,
    0.8518f to 0.6443f,
    0.8410f to 0.5839f,
    0.8275f to 0.5436f,
    0.8086f to 0.5168f,
    0.7871f to 0.5034f,
    0.7655f to 0.5101f,
    0.7466f to 0.5302f,
    0.7305f to 0.5638f,
    0.7197f to 0.6107f,
    0.7143f to 0.6711f,
    0.7116f to 0.7450f,
    0.6900f to 0.7450f,
    0.6900f to 0.6040f,
    0.6900f to 0.4698f
            ),

            region("Front bumper",
                0.8625f to 0.4899f,
    0.8841f to 0.5101f,
    0.9030f to 0.5302f,
    0.9218f to 0.5570f,
    0.9353f to 0.5906f,
    0.9434f to 0.6376f,
    0.9407f to 0.6980f,
    0.9299f to 0.7315f,
    0.9030f to 0.7450f,
    0.8625f to 0.7517f,
    0.8571f to 0.7047f,
    0.8598f to 0.6510f,
    0.8544f to 0.5973f,
    0.8437f to 0.5503f
            )
        )
    }
    val hatch=when(body) {"pickup"->"Tailgate";"suv"->"Liftgate";else->"Trunk lid"}
    return when(view) {
        "top" -> {
            // Hood at top of each longitudinal image, tail at bottom.
            val cabEnd=if(body=="pickup") .65f else if(body=="suv") .74f else .68f
            buildList {
                add(region("Hood",.37f to .15f,.63f to .15f,.67f to .30f,.33f to .30f))
                add(region("Roof",.37f to .38f,.63f to .38f,.66f to cabEnd,.34f to cabEnd))
                add(box(hatch,if(body=="pickup") .32f else .36f,
                    if(body=="pickup") .89f else .81f,
                    if(body=="pickup") .68f else .64f,.935f))
                add(region("Left front fender",.32f to .20f,.43f to .23f,.42f to .40f,.32f to .39f))
                add(region("Right front fender",.57f to .23f,.68f to .20f,.68f to .39f,.58f to .40f))
                add(box("Left front door",.33f,.43f,.42f,.57f))
                add(box("Right front door",.58f,.43f,.67f,.57f))
                if(body!="coupe") {
                    add(box("Left rear door",.33f,.58f,.42f,if(body=="pickup") .69f else .71f))
                    add(box("Right rear door",.58f,.58f,.67f,if(body=="pickup") .69f else .71f))
                }
                add(box(if(body=="pickup")"Bedside left" else "Left quarter panel",.32f,if(body=="pickup") .72f else .73f,.42f,.87f))
                add(box(if(body=="pickup")"Bedside right" else "Right quarter panel",.58f,if(body=="pickup") .72f else .73f,.68f,.87f))
            }
        }
        "driver","passenger" -> {
            val prefix=if(view=="driver") "Left" else "Right"
            // Supplied driver PNGs have nose at left; passenger PNGs are mirrored.
            fun tx(x:Float)=if(view=="driver")x else 1f-x
            fun mapped(n:String,vararg pts:Pair<Float,Float>)=
                region(n,*pts.map{tx(it.first) to it.second}.toTypedArray())
            val frontDoorEnd=if(body=="coupe") .68f else .55f
            val rearEnd=if(body=="pickup") .70f else .76f
            buildList {
                add(mapped("Front bumper",.042f to .58f,.10f to .54f,.12f to .76f,.047f to .75f))
                add(mapped("$prefix front fender",.12f to .50f,.29f to .47f,.33f to .57f,.33f to .75f,.13f to .75f))
                add(mapped("$prefix front door",.35f to .48f,frontDoorEnd to .48f,frontDoorEnd to .77f,.35f to .77f))
                if(body!="coupe") {
                    add(mapped("$prefix rear door",.56f to .50f,rearEnd to .50f,rearEnd to .77f,.56f to .77f))
                }
                add(mapped(if(body=="pickup")"Bedside ${if(view=="driver") "left" else "right"}" else "$prefix quarter panel",
                    (if(body=="coupe") .69f else if(body=="pickup") .72f else .77f) to .51f,
                    .92f to .53f,.94f to .75f,
                    (if(body=="coupe") .69f else if(body=="pickup") .72f else .77f) to .76f))
                add(mapped("Rear bumper",.945f to .59f,.98f to .61f,.98f to .76f,.945f to .76f))
            }
        }
        "front" -> listOf(
            region("Hood",.31f to .40f,.69f to .40f,.78f to .55f,.22f to .55f),
            region("Front bumper",.14f to .70f,.86f to .70f,.87f to .87f,.13f to .87f),
            region("Left front fender",.77f to .48f,.90f to .48f,.90f to .68f,.75f to .68f),
            region("Right front fender",.10f to .48f,.23f to .48f,.25f to .68f,.10f to .68f)
        )
        "rear" -> listOf(
            region(hatch,.24f to .41f,.76f to .41f,.76f to .67f,.24f to .67f),
            region("Rear bumper",.13f to .70f,.87f to .70f,.86f to .88f,.14f to .88f),
            box(if(body=="pickup")"Bedside left" else "Left quarter panel",.77f,.45f,.91f,.69f),
            box(if(body=="pickup")"Bedside right" else "Right quarter panel",.09f,.45f,.23f,.69f)
        )
        else -> emptyList()
    }
}

@DrawableRes internal fun studioArt(body:String, view:String):Int = when("${body.lowercase()}_${view.lowercase()}") {
    "sedan_top" -> R.drawable.vehicle_sedan_top
    "sedan_driver" -> R.drawable.vehicle_sedan_driver
    "sedan_passenger" -> R.drawable.vehicle_sedan_passenger
    "sedan_front" -> R.drawable.vehicle_sedan_front
    "sedan_rear" -> R.drawable.vehicle_sedan_rear
    "coupe_top" -> R.drawable.vehicle_coupe_top
    "coupe_driver" -> R.drawable.vehicle_coupe_driver
    "coupe_passenger" -> R.drawable.vehicle_coupe_passenger
    "coupe_front" -> R.drawable.vehicle_coupe_front
    "coupe_rear" -> R.drawable.vehicle_coupe_rear
    "suv_top" -> R.drawable.vehicle_suv_top
    "suv_driver" -> R.drawable.vehicle_suv_driver
    "suv_passenger" -> R.drawable.vehicle_suv_passenger
    "suv_front" -> R.drawable.vehicle_suv_front
    "suv_rear" -> R.drawable.vehicle_suv_rear
    "pickup_top" -> R.drawable.vehicle_pickup_top
    "pickup_driver" -> R.drawable.vehicle_pickup_driver
    "pickup_passenger" -> R.drawable.vehicle_pickup_passenger
    "pickup_front" -> R.drawable.vehicle_pickup_front
    "pickup_rear" -> R.drawable.vehicle_pickup_rear
    else -> R.drawable.vehicle_sedan_driver
}


private data class StudioImageBounds(val x:Float,val y:Float,val w:Float,val h:Float) {
    fun imagePoint(p:Offset)=Offset((p.x-x)/w,(p.y-y)/h)
}
private fun imageBounds(canvasW:Float,canvasH:Float,bitmap:ImageBitmap):StudioImageBounds {
    val scale=min(canvasW/bitmap.width,canvasH/bitmap.height)
    val w=bitmap.width*scale;val h=bitmap.height*scale
    return StudioImageBounds((canvasW-w)/2,(canvasH-h)/2,w,h)
}
private fun studioPath(z:StudioZone,b:StudioImageBounds):Path = Path().apply {
    z.vertices.forEachIndexed{index,p->
        val x=b.x+p.first*b.w;val y=b.y+p.second*b.h
        if(index==0)moveTo(x,y) else lineTo(x,y)
    }
    close()
}

/**
 * Integrate with the v3.0.1 editor using `Panel` from the existing Domain.kt.
 * `onTap` receives a canonical panel name. The existing caller adds/selects it.
 * Image shading is kept under semi-transparent mode color.
 */
@Composable
fun VehicleStudio302(
    body:String,
    view:String,
    panels:List<Panel>,
    activePanelId:Int?,
    onTap:(String)->Unit,
    modifier:Modifier=Modifier
) {
    val ctx=LocalContext.current
    val id=studioArt(body,view)
    val art=remember(ctx,id) { requireNotNull(BitmapFactory.decodeResource(ctx.resources,id)).asImageBitmap() }
    val zones=remember(body,view) { studioZones(body,view) }
    val current=panels.associate{it.name.lowercase() to it.mode.lowercase()}
    val active=panels.firstOrNull { it.id==activePanelId }?.name
    Column(modifier.fillMaxWidth().border(1.dp,Color(0xFF66717C),RoundedCornerShape(13.dp))
        .background(Color(0xFF14202C),RoundedCornerShape(13.dp)).padding(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(if(view=="top") 350.dp else 220.dp)
            .pointerInput(body,view,zones,art) {
                detectTapGestures { point ->
                    val b=imageBounds(size.width.toFloat(),size.height.toFloat(),art)
                    val p=b.imagePoint(point)
                    if(p.x in 0f..1f && p.y in 0f..1f) {
                        zones.asReversed().firstOrNull{it.contains(p.x,p.y)}?.let{onTap(it.name)}
                    }
                }
            }) {
            val b=imageBounds(size.width,size.height,art)
            drawImage(art,
                dstOffset=IntOffset(b.x.roundToInt(),b.y.roundToInt()),
                dstSize=IntSize(b.w.roundToInt(),b.h.roundToInt()),
                filterQuality=FilterQuality.High)
            zones.forEach { z ->
                val mode=current[z.name.lowercase()]
                val tint=when(mode) {
                    "full"->Color(0xFFD71920)
                    "blend"->Color(0xFF2166CD)
                    "bodywork"->Color(0xFFFF932A)
                    else->null
                }
                val path=studioPath(z,b)
                if(tint!=null) drawPath(path,tint.copy(alpha=.43f))
                drawPath(path,Color(0xFFE3EDF5).copy(alpha=if(tint!=null).70f else .38f),
                    style=Stroke(width=.85.dp.toPx()))
                if(z.name.equals(active,ignoreCase=true)) {
                    drawPath(path,Color(0xFF40F777),style=Stroke(width=3.dp.toPx()))
                }
            }
        }
        Text("${body.uppercase()} · ${view.uppercase()}    •    Tap a body panel",
            fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=Color(0xFFDAE1E7),
            modifier=Modifier.padding(5.dp))
    }
}

// Panel controls are in this replacement file so no additional Kotlin files need to be added.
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
fun Studio302PanelStep(
    job:Job, prefs:Preferences, body:String, view:String, activeId:Int,
    onBodyChange:(String)->Unit, onViewChange:(String)->Unit,
    onActiveChange:(Int)->Unit, onChanged:()->Unit
) {
    val total=Pricing.compute(job,prefs)
    val tone=MaterialTheme.colorScheme.onSurface
    fun choosePanel(name:String) {
        val panel=job.panels.firstOrNull {it.name.equals(name,true)}
            ?:newPanel((job.panels.maxOfOrNull{it.id}?:0)+1,name).also {job.panels.add(it)}
        onActiveChange(panel.id)
        onChanged()
    }
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Text("DC AUTO PAINTING / SELECT YOUR VEHICLE",fontWeight=FontWeight.Bold,
            color=accent302,fontSize=12.sp)
        HorizontalDivider(color=metallic302.copy(alpha=.5f))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            listOf("sedan","coupe","suv","pickup").forEach {t->StudioChip302(t.uppercase(),body==t){onBodyChange(t);onViewChange("driver")}}
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            listOf("top","driver","passenger","front","rear").forEach {v->StudioChip302(v.uppercase(),view==v){onViewChange(v)}}
        }
        VehicleStudio302(body,view,job.panels,activeId.takeIf{it>=0},::choosePanel)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("● FULL",color=accent302,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Text("● BLEND",color=blue302,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Text("● BODYWORK",color=orange302,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Text("◯ ACTIVE",color=green302,fontSize=11.sp,fontWeight=FontWeight.Bold)
        }
        val editor=job.panels.firstOrNull{it.id==activeId}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Text("SELECTED PANELS · ${job.panels.size}",fontWeight=FontWeight.Bold,color=tone)
            Text(dollars(total.total),fontWeight=FontWeight.Black,color=green302,fontSize=19.sp)
        }
        job.panels.toList().forEach {panel->
            Row(Modifier.fillMaxWidth().background(Color(0xFF222A31),RoundedCornerShape(6.dp)).padding(4.dp),
                verticalAlignment=Alignment.CenterVertically) {
                val col=when(panel.mode) {"full"->accent302;"blend"->blue302;"bodywork"->orange302;else->metallic302}
                Text("●",color=col)
                TextButton(onClick={onActiveChange(panel.id)},modifier=Modifier.weight(1f)) {
                    Text(panel.name,color=Color.White,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Text(String.format(Locale.US,"%.1fh",panel.hours),fontSize=11.sp,color=metallic302)
                TextButton(onClick={job.panels.removeAll{it.id==panel.id};if(activeId==panel.id)onActiveChange(-1);onChanged()}) {
                    Text("✕",color=accent302,fontSize=16.sp)
                }
            }
        }
        // Selectable fallback for panels not easily hit in the illustration.
        var addMenu by remember{mutableStateOf(false)}
        Box {
            OutlinedButton(onClick={addMenu=true}) {Text("＋ Add a panel from list")}
            DropdownMenu(expanded=addMenu,onDismissRequest={addMenu=false}) {
                templates.keys.forEach {name->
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
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if(maxWidth >= 740.dp) {
                        Row(horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                            Column(Modifier.weight(1f)) {
                                StudioField302("Labor hours",p.hours,{p.hours=it;onChanged()})
                                StudioField302("Primer (mixed oz)",p.primer,{p.primer=it;onChanged()})
                                StudioField302("Basecoat (mixed oz)",p.base,{p.base=it;onChanged()})
                            }
                            Column(Modifier.weight(1f)) {
                                StudioField302("Clearcoat (mixed oz)",p.clear,{p.clear=it;onChanged()})
                                StudioField302("Promoter (oz)",p.bulldog,{p.bulldog=it;onChanged()})
                                StudioField302("Repair charge ($)",p.repairCharge,{p.repairCharge=it;onChanged()},5.0)
                            }
                        }
                    } else {
                        StudioField302("Labor hours",p.hours,{p.hours=it;onChanged()})
                        StudioField302("Primer (mixed oz)",p.primer,{p.primer=it;onChanged()})
                        StudioField302("Basecoat (mixed oz)",p.base,{p.base=it;onChanged()})
                        StudioField302("Clearcoat (mixed oz)",p.clear,{p.clear=it;onChanged()})
                        StudioField302("Promoter (oz)",p.bulldog,{p.bulldog=it;onChanged()})
                        StudioField302("Repair charge ($)",p.repairCharge,{p.repairCharge=it;onChanged()},5.0)
                    }
                }
                val copy=deepCopy(job).also{it.panels.removeAll{q->q.id==p.id}}
                val contribution=Pricing.compute(job,prefs).total-Pricing.compute(copy,prefs).total
                Text("Estimated panel contribution: ${dollars(contribution)}",color=green302,fontWeight=FontWeight.Bold)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={onActiveChange(-1)},modifier=Modifier.weight(1f)) {Text("Done")}
                    OutlinedButton(onClick={job.panels.removeAll{it.id==p.id};onActiveChange(-1);onChanged()},
                        modifier=Modifier.weight(1f)) {Text("Remove panel",color=accent302)}
                }
            }
        }
        Text("${String.format(Locale.US,"%.1f",total.hours)} labor hours. Pricing uses this job’s existing settings; missing product prices remain flagged at Finalize.",
            fontSize=11.sp,color=metallic302)
    }
}
