package com.paintquote.pro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

/** Local, drawable vector panel geometry. All coordinates are in a 1000 × 460 viewBox. */
internal data class VPoint(val x: Float, val y: Float)
internal data class VZone(val name: String, val vertices: List<VPoint>) {
    // Ray casting against the actual outline. Reject blank canvas clicks.
    fun contains(x: Float, y: Float): Boolean {
        var inside = false
        var j = vertices.lastIndex
        for (i in vertices.indices) {
            val a = vertices[i]; val b = vertices[j]
            if ((a.y > y) != (b.y > y) &&
                x < (b.x - a.x) * (y - a.y) / (b.y - a.y) + a.x) inside = !inside
            j = i
        }
        return inside
    }
}
private fun poly(vararg xy: Int): List<VPoint> = xy.toList().chunked(2).map { VPoint(it[0].toFloat(), it[1].toFloat()) }
private fun z(name: String, vararg xy: Int) = VZone(name, poly(*xy))
private fun leftOrRight(view: String) = if (view == "passenger") "Right" else "Left"

/** Public-in-package to support small non-Android geometry tests. */
internal fun vehicleZones(body: String, view: String): List<VZone> {
    val kind = body.lowercase()
    val side = leftOrRight(view)
    val rearClosure = when (kind) { "pickup" -> "Tailgate"; "suv" -> "Liftgate"; else -> "Trunk lid" }
    val zones = when (view) {
        "top" -> {
            val roofEnd = if (kind == "pickup") 560 else if (kind == "suv") 680 else 650
            val rearFront = if (kind == "pickup") 820 else if (kind == "suv") 750 else 815
            listOf(
                z("Front bumper", 52,160, 94,145, 100,315, 52,300),
                z("Hood", 106,155, 260,150, 283,310, 106,305),
                z("Left front fender", 105,96, 273,88, 260,145, 106,150),
                z("Right front fender", 106,310, 260,315, 273,371, 105,364),
                z("Roof", 310,151, roofEnd,151, roofEnd,309, 310,309),
                z("Left front door", 313,90, 475,90, 475,145, 313,145),
                z("Right front door", 313,315, 475,315, 475,370, 313,370),
                *(if(kind=="coupe") emptyArray<VZone>() else arrayOf(
                    z("Left rear door", 479,90, roofEnd,90, roofEnd,145, 479,145),
                    z("Right rear door", 479,315, roofEnd,315, roofEnd,370, 479,370)
                )),
                z(if(kind=="pickup") "Bedside left" else "Left quarter panel", roofEnd+6,90, 905,98, 905,153, roofEnd+6,145),
                z(if(kind=="pickup") "Bedside right" else "Right quarter panel", roofEnd+6,315, 905,308, 905,362, roofEnd+6,370),
                z(rearClosure, if(kind=="pickup")870 else roofEnd+8,154,
                    if(kind=="pickup")909 else rearFront.coerceAtLeast(roofEnd+14),154,
                    if(kind=="pickup")909 else rearFront.coerceAtLeast(roofEnd+14),306,
                    if(kind=="pickup")870 else roofEnd+8,306),
                z("Rear bumper", 912,158, 947,166, 947,294, 912,302)
            )
        }
        "driver", "passenger" -> {
            val pickup = kind=="pickup"; val coupe = kind=="coupe"; val suv = kind=="suv"
            val backWindow = if(pickup) 535 else if(suv) 690 else 650
            val cabinPeak = if(suv) 88 else if(pickup) 99 else 109
            val sidePanels = mutableListOf(
                z("Front bumper", 44,273, 100,249, 112,334, 48,340),
                z("$side front fender", 108,240, 255,235, 290,341, 109,341),
                z("$side front door", 282,229, if(coupe)590 else 473,226, if(coupe)610 else 476,341, 297,341),
            )
            if(!coupe) sidePanels += z("$side rear door", 484,226, if(pickup)540 else 666,231, if(pickup)555 else 673,341, 479,341)
            sidePanels += z(if(pickup)"Bedside ${side.lowercase()}" else "$side quarter panel",
                if(coupe)620 else if(pickup)565 else 677,240, 892,248, 900,340,
                if(coupe)617 else if(pickup)558 else 676,341)
            sidePanels += z("Rear bumper", 901,271, 950,280, 952,341, 905,341)
            // The window/roof is an actual selectable surface separate from glass.
            sidePanels += z("Roof", 322,cabinPeak, backWindow-37,cabinPeak, backWindow,158, 285,158)
            sidePanels
        }
        "front" -> listOf(
            z("Hood", 195,139, 805,139, 868,224, 132,224),
            z("Left front fender", 80,190, 194,145, 232,314, 68,314),
            z("Right front fender", 806,145, 920,190, 932,314, 768,314),
            z("Front bumper", 185,320, 815,320, 902,394, 98,394)
        )
        "rear" -> listOf(
            z(rearClosure, 202,147, 798,147, 823,280, 177,280),
            z(if(kind=="pickup")"Bedside left" else "Left quarter panel", 93,178, 202,147, 177,326, 75,326),
            z(if(kind=="pickup")"Bedside right" else "Right quarter panel", 798,147, 907,178, 925,326, 823,326),
            z("Rear bumper", 178,328, 822,328, 908,397, 92,397)
        )
        else -> emptyList()
    }
    if(view != "passenger") return zones
    // Mirror the drawing but keep unique *right*-side names and identities.
    return zones.map { it.copy(vertices = it.vertices.map { pt -> VPoint(1000f-pt.x, pt.y) }) }
}

private val steel = Color(0xFFB9C5CE)
private val seam = Color(0xFF34414F)
private val glass = Color(0xFF243E50)
private val shine = Color(0xFFE1E9F0)
private val shadow = Color(0xFF586776)
private val red = Color(0xFFDF2734)
private val blue = Color(0xFF327BD0)
private val orange = Color(0xFFEE9536)
private val focus = Color(0xFF40E6A5)

private fun outline(points: List<VPoint>): Path = Path().apply {
    if(points.isNotEmpty()) {moveTo(points[0].x,points[0].y); points.drop(1).forEach {lineTo(it.x,it.y)};close()}
}
private fun DrawScope.silhouette(points: List<VPoint>, fill: Color = steel) {
    drawPath(outline(points), Brush.linearGradient(listOf(shine,fill,shadow),Offset(0f,92f),Offset(0f,390f)))
    drawPath(outline(points),seam,style=Stroke(width=3f))
}
private fun DrawScope.detail(points: List<VPoint>, color: Color, edge: Color = seam) {
    drawPath(outline(points),color)
    drawPath(outline(points),edge,style=Stroke(width=3f))
}
private fun DrawScope.wheel(x: Float, y: Float, radius: Float = 61f) {
    drawCircle(Color(0xFF111820),radius,Offset(x,y))
    drawCircle(Color(0xFF56616C),radius*.69f,Offset(x,y))
    drawCircle(shine,radius*.43f,Offset(x,y))
    for(i in 0..4) {
        val a=i*Math.PI*2/5
        drawCircle(seam,7f,Offset(x+(kotlin.math.cos(a)*radius*.27).toFloat(),y+(kotlin.math.sin(a)*radius*.27).toFloat()))
    }
}
private fun DrawScope.decorations(body: String, view: String) {
    val pickup = body=="pickup"; val suv=body=="suv"; val coupe=body=="coupe"
    when(view) {
        "driver", "passenger" -> {
            val flip=view=="passenger"
            fun pt(x:Int,y:Int)=VPoint(if(flip)1000f-x else x.toFloat(),y.toFloat())
            fun path(vararg nums:Int)=nums.toList().chunked(2).map{pt(it[0],it[1])}
            wheel(if(flip)804f else 196f,341f); wheel(if(flip)190f else 810f,341f)
            detail(path(288,219,328,if(suv)116 else 128,if(pickup)496 else 475,if(suv)108 else 122,if(pickup)520 else 480,219),glass)
            if(!coupe && !pickup) detail(path(487,219,489,122,if(suv)653 else 620,133,if(suv)684 else 654,219),glass)
            if(coupe) detail(path(490,219,480,132,628,170,661,219),glass)
            if(pickup) {
                detail(path(532,225,536,158,650,158,680,226),Color(0xFF8896A1))
                detail(path(578,238,881,244,881,260,578,258),Color(0xFF677784))
            }
            detail(path(291,221,322,200,341,220),shine)
            drawLine(shadow,Offset(pt(105,280).x,280f),Offset(pt(890,280).x,280f),1.4f)
            detail(path(85,251,118,241,119,265,86,270),Color(0xFFF5F0D5))
            detail(path(895,256,919,267,921,285,895,282),red)
        }
        "top" -> {
            detail(poly(290,150,326,113,if(pickup)535 else 615,113,if(pickup)558 else 672,150),glass)
            detail(poly(310,310,326,344,if(pickup)535 else 615,344,if(pickup)558 else 672,310),glass)
            drawLine(shine,Offset(110f,180f),Offset(258f,180f),4f)
            drawLine(shine,Offset(110f,286f),Offset(258f,286f),4f)
            if(pickup) {
                detail(poly(588,163,883,163,883,298,588,298),Color(0xFF65727F))
                drawLine(seam,Offset(595f,186f),Offset(873f,186f),3f)
            }
            listOf(180f,760f).forEach { x ->
                drawRoundRect(Color(0xFF131A22),Offset(x-44,55f),Size(88f,37f))
                drawRoundRect(Color(0xFF131A22),Offset(x-44,367f),Size(88f,37f))
            }
            drawLine(red,Offset(925f,180f),Offset(925f,280f),8f)
            drawLine(Color(0xFFFFF8DE),Offset(76f,180f),Offset(76f,280f),8f)
        }
        "front", "rear" -> {
            val front=view=="front"
            detail(poly(245,92,755,92,810,175,190,175),glass)
            detail(poly(195,272,805,272,774,320,226,320),Color(0xFF3A4752))
            for(x in listOf(260f,340f,420f,500f,580f,660f,740f))
                drawLine(steel,Offset(x,280f),Offset(x,313f),4f)
            if(front) {
                detail(poly(99,234,246,233,234,273,109,278),Color(0xFFFFF2CF))
                detail(poly(754,233,901,234,891,278,766,273),Color(0xFFFFF2CF))
            } else {
                detail(poly(100,233,222,233,217,279,103,278),red)
                detail(poly(778,233,900,233,897,278,783,279),red)
            }
        }
    }
}

/** The caller owns selection and persistence; this composable never creates jobs or mutates panels. */
@Composable
internal fun VehicleSelector(
    body: String,
    view: String,
    panels: List<Panel>,
    selectedName: String?,
    onTap: (String) -> Unit
) {
    val zones=vehicleZones(body,view)
    val signature=panels.joinToString { "${it.id}:${it.name}:${it.mode}" }
    val dark=Color(0xFF111922)
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1000f/460f)
            .background(dark,RoundedCornerShape(13.dp))
            .pointerInput(body,view,signature,selectedName) {
                detectTapGestures { tap ->
                    val scale=min(size.width/1000f,size.height/460f)
                    if(scale <= 0f) return@detectTapGestures
                    val x=(tap.x-(size.width-1000f*scale)/2f)/scale
                    val y=(tap.y-(size.height-460f*scale)/2f)/scale
                    // Reverse priority only for overlapping borders: one tap selects one panel.
                    zones.lastOrNull { it.contains(x,y) }?.let { onTap(it.name) }
                }
            }
        ) {
            val scale=min(size.width/1000f,size.height/460f)
            withTransform({translate((size.width-1000f*scale)/2f,(size.height-460f*scale)/2f);scale(scale,scale,pivot=Offset.Zero)}) {
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF1E2B39),dark)), size=Size(1000f,460f))
                if(view=="driver" || view=="passenger") {
                    wheel(if(view=="passenger")804f else 196f,341f)
                    wheel(if(view=="passenger")190f else 810f,341f)
                }
                val silhouettePoints=when(view) {
                    "top" -> poly(95,95,905,95,955,160,955,300,905,369,95,369,48,302,48,157)
                    "driver","passenger" -> poly(48,262,105,236,274,218,330,113,if(body=="pickup")538 else if(body=="suv")652 else 626,103,if(body=="pickup")560 else if(body=="suv")711 else 687,218,900,250,950,281,952,343,48,343)
                    else -> poly(191,136,248,90,752,90,809,136,914,204,926,326,904,397,96,397,74,326,86,204)
                }
                silhouette(silhouettePoints)
                zones.forEach { zone ->
                    val panel=panels.firstOrNull { it.name.equals(zone.name,ignoreCase=true) }
                    val color=when(panel?.mode?.lowercase()) {
                        "full" -> red.copy(alpha=.88f)
                        "blend" -> blue.copy(alpha=.87f)
                        "bodywork" -> orange.copy(alpha=.88f)
                        else -> steel.copy(alpha=.37f)
                    }
                    drawPath(outline(zone.vertices),color)
                    drawPath(outline(zone.vertices),Color(0xFF323E4A),style=Stroke(width=3f))
                }
                decorations(body,view)
                zones.firstOrNull {it.name==selectedName}?.let {active ->
                    drawPath(outline(active.vertices),focus.copy(alpha=.20f))
                    drawPath(outline(active.vertices),focus,style=Stroke(width=7f))
                }
                // Details are visual-only; hit testing always uses the underlying named polygons.
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("● FULL",color=red,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Text("● BLEND",color=blue,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Text("● BODYWORK",color=orange,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Text("◯ ACTIVE",color=focus,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
        Text("${body.uppercase()} · ${view.uppercase()} · Tap a painted body panel to edit.",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
