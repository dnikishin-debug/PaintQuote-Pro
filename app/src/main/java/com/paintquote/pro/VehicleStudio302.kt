package com.paintquote.pro

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.BlendMode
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
 * PaintQuote Pro 3.0.2 visual module. Does NOT modify the existing Repository,
 * DocumentMaker, Pricing, Document, Job or Panel implementations.
 * Artwork and hit maps are image-relative, so resizing retains alignment.
 * The sample generic body map must be calibrated on-device against the images.
 */
internal data class StudioZone(val name:String, val vertices:List<Pair<Float,Float>>) {
    fun contains(x:Float,y:Float):Boolean {
        var inside=false
        var j=vertices.lastIndex
        for(i in vertices.indices){
            val a=vertices[i];val b=vertices[j]
            if((a.second>y)!=(b.second>y) &&
                x < (b.first-a.first)*(y-a.second)/(b.second-a.second)+a.first) inside=!inside
            j=i
        }
        return inside
    }
}
private fun zone(name:String,vararg pt:Pair<Float,Float>)=StudioZone(name,pt.toList())
private fun rect(name:String,x0:Float,y0:Float,x1:Float,y1:Float)=zone(name,x0 to y0,x1 to y0,x1 to y1,x0 to y1)

/** Generic polygons approximate visible metal; not manufacturer-verified panel masks. */
internal fun studioZones(body:String,view:String):List<StudioZone> = when(view.lowercase()) {
    "top" -> listOf(
        zone("Hood",.24f to .08f,.76f to .08f,.78f to .24f,.22f to .24f),
        zone("Roof",.23f to .43f,.77f to .43f,.78f to .66f,.22f to .66f),
        rect(if(body=="pickup")"Tailgate" else if(body=="suv")"Liftgate" else "Trunk lid",.18f,.84f,.82f,.94f),
        rect("Left front fender",.08f,.26f,.23f,.42f),
        rect("Right front fender",.77f,.26f,.92f,.42f),
        rect("Left front door",.07f,.46f,.21f,.62f),
        rect("Right front door",.79f,.46f,.93f,.62f),
        rect("Left rear door",.08f,.63f,.22f,.77f),
        rect("Right rear door",.78f,.63f,.92f,.77f),
        rect("Left quarter panel",.07f,.77f,.21f,.87f),
        rect("Right quarter panel",.79f,.77f,.93f,.87f)
    )
    "driver","passenger" -> {
        val left=view=="driver"
        fun flip(x:Float)=if(left)x else 1f-x
        fun sideZone(name:String,x0:Float,y0:Float,x1:Float,y1:Float)=
            rect(name, min(flip(x0),flip(x1)),y0,maxOf(flip(x0),flip(x1)),y1)
        val prefix=if(left)"Left" else "Right"
        val base= mutableListOf(
            sideZone("Front bumper",.03f,.48f,.13f,.78f),
            sideZone("$prefix front fender",.14f,.42f,.34f,.76f),
            sideZone("$prefix front door",.36f,.37f,if(body=="coupe") .68f else .52f,.78f),
            sideZone("$prefix quarter panel",if(body=="coupe") .70f else .79f,.44f,.89f,.77f),
            sideZone("Rear bumper",.92f,.51f,.98f,.78f)
        )
        if(body!="coupe") base.add(sideZone("$prefix rear door",.54f,.38f,.77f,.78f))
        if(body=="pickup") base.add(sideZone("$prefix bedside",.77f,.48f,.94f,.76f))
        base
    }
    "front" -> listOf(
        rect("Hood",.18f,.21f,.82f,.38f),
        rect("Front bumper",.11f,.65f,.89f,.91f),
        rect("Left front fender",.05f,.39f,.30f,.66f),
        rect("Right front fender",.70f,.39f,.95f,.66f)
    )
    "rear" -> listOf(
        rect(if(body=="pickup")"Tailgate" else if(body=="suv")"Liftgate" else "Trunk lid",.22f,.35f,.78f,.65f),
        rect("Rear bumper",.10f,.67f,.90f,.91f),
        rect("Left quarter panel",.05f,.42f,.22f,.68f),
        rect("Right quarter panel",.78f,.42f,.95f,.68f)
    )
    else -> emptyList()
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
    val art=remember(id) { BitmapFactory.decodeResource(ctx.resources,id).asImageBitmap() }
    val zones=remember(body,view) { studioZones(body,view) }
    val current=panels.map{it.name.lowercase() to it.mode.lowercase()}.toMap()
    val active=panels.firstOrNull { it.id==activePanelId }?.name
    Column(modifier.fillMaxWidth().border(1.dp,Color(0xFF66717C),RoundedCornerShape(13.dp))
        .background(Color(0xFF14202C),RoundedCornerShape(13.dp)).padding(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(if(view=="top") 290.dp else 230.dp)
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
