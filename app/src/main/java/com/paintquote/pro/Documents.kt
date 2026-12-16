package com.paintquote.pro

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.ceil

/** Native canvas-based customer document. Internal profit and actual unit costs never appear. */
object DocumentMaker {
    private const val PAGE_W=612f
    private const val PAGE_H=792f
    private const val MARGIN=38f
    private val black=Color.rgb(25,32,42)
    private val gray=Color.rgb(92,103,116)
    private val red=Color.rgb(195,23,35)

    private fun text(canvas: Canvas, value: String, x: Float, y: Float, size: Float = 10f,
                     bold: Boolean=false, color: Int=black) {
        val p=Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color=color; textSize=size;
            typeface=if(bold) android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD)
                     else android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL) }
        canvas.drawText(value,x,y,p)
    }
    private fun lines(str: String,maxWidth: Float,fontSize:Float = 10f): List<String> {
        val paint=Paint().apply { textSize=fontSize }
        val out=mutableListOf<String>()
        for(line in str.split('\n')) {
            var current=""
            for(word in line.split(' ')) {
                val trial=if(current.isBlank())word else "$current $word"
                if(paint.measureText(trial)>maxWidth && current.isNotBlank()) { out+=current;current=word }
                else current=trial
            }
            out+=current
        }
        return out
    }
    private fun heading(canvas:Canvas,doc:Document,logo:Bitmap?) {
        canvas.drawColor(Color.WHITE)
        if(logo!=null) canvas.drawBitmap(logo,null,RectF(MARGIN,23f,268f,137f),Paint(Paint.FILTER_BITMAP_FLAG))
        text(canvas,"DC AUTO PAINTING",286f,71f,17f,true,red)
        text(canvas,"AUTOMOTIVE REFINISH & CUSTOM PAINT",286f,91f,8.5f,true)
        text(canvas,if(doc.kind=="invoice")"CUSTOMER INVOICE" else "CUSTOMER ESTIMATE",286f,115f,10f,true)
        canvas.drawRect(MARGIN,151f,PAGE_W-MARGIN,153f,Paint().apply { color=red })
        text(canvas,"Prepared for",MARGIN,180f,10f,true)
        text(canvas,doc.job.customer.ifBlank { "Customer not provided" },MARGIN,196f,11f)
        text(canvas,doc.job.phone,MARGIN,211f)
        text(canvas,doc.job.email,MARGIN,225f)
        text(canvas,(if(doc.kind=="invoice")"Invoice" else "Estimate")+": ${doc.id}",311f,180f,10f,true)
        if(doc.kind=="invoice")text(canvas,"Estimate reference: ${doc.estimateNumber}",311f,194f,9f)
        text(canvas,"Date: ${doc.savedAt.take(10)}",311f,209f)
        text(canvas,"Vehicle: ${doc.job.year} ${doc.job.vehicle}",311f,225f)
        text(canvas,"Paint code: ${doc.job.code}",311f,240f)
    }
    fun pdf(context:Context,doc:Document):ByteArray {
        val pdf=PdfDocument()
        val logo=BitmapFactory.decodeResource(context.resources,R.drawable.dc_auto_painting_logo)
        val rows=doc.job.panels
        val totals=Pricing.compute(doc.job,doc.prefs)
        var pageNo=0;var page:PdfDocument.Page?=null;var canvas:Canvas?=null;var y=0f
        fun pageStart() {
            page?.let { pdf.finishPage(it) }
            pageNo++
            val info=PdfDocument.PageInfo.Builder(PAGE_W.toInt(),PAGE_H.toInt(),pageNo).create()
            page=pdf.startPage(info);canvas=page!!.canvas
            heading(canvas!!,doc,logo)
            y=276f
        }
        fun ensure(height:Float) { if(canvas==null || y+height>PAGE_H-54)pageStart() }
        try {
            ensure(38f)
            text(canvas!!,"WORK DESCRIPTION / ITEMIZATION",MARGIN,y,11f,true,red);y+=18f
            text(canvas!!,"Hours",292f,y,8f,false,gray)
            text(canvas!!,"Labor",354f,y,8f,false,gray)
            text(canvas!!,"Materials",416f,y,8f,false,gray)
            text(canvas!!,"Total",477f,y,8f,false,gray)
            y+=16f
            for(p in rows) {
                ensure(58f)
                val pMaterial=panelCharge(doc,p)
                val labor=p.hours*doc.prefs.rate
                lines(p.name+"  ·  "+p.mode,MARGIN+235f).forEach { text(canvas!!,it,MARGIN,y,10f,true);y+=13f }
                text(canvas!!,"${p.hours} hr",292f,y-13f,9f)
                text(canvas!!,dollars(labor),354f,y-13f,9f)
                text(canvas!!,dollars(pMaterial),416f,y-13f,9f)
                text(canvas!!,dollars(labor+pMaterial),477f,y-13f,9f,true)
                canvas!!.drawLine(MARGIN,y+5f,PAGE_W-MARGIN,y+5f,Paint().apply { color=Color.LTGRAY })
                y+=18f
            }
            val other=(doc.job.extraHours+doc.job.riHours)*doc.prefs.rate
            val charges=listOf("Additional labor / R&I" to other,"Garage / equipment fee" to totals.overhead,
                "Discount" to -totals.discount,"Tax" to totals.tax)
            for((label,value) in charges) {
                if(value==0.0)continue
                ensure(25f);text(canvas!!,label,MARGIN,y,10f);text(canvas!!,dollars(value),466f,y,10f,true);y+=23f
            }
            ensure(50f)
            canvas!!.drawRoundRect(RectF(300f,y-6f,PAGE_W-MARGIN,y+42f),9f,9f,Paint().apply { color=Color.rgb(244,246,248) })
            text(canvas!!,if(doc.kind=="invoice")"INVOICE TOTAL" else "ESTIMATED TOTAL",315f,y+11f,10f,true)
            text(canvas!!,dollars(doc.total),315f,y+33f,19f,true,red);y+=70f
            if(totals.missing.isNotEmpty()) {
                ensure(37f);text(canvas!!,"PRELIMINARY: Missing material price: ${totals.missing.joinToString()}",MARGIN,y,9f,true,red);y+=30f
            }
            ensure(60f);text(canvas!!,"WORK NOTES",MARGIN,y,11f,true,red);y+=19f
            for(line in lines(doc.job.notes.ifBlank { "Surface preparation, masking and selected refinish/repair services." },PAGE_W-MARGIN*2,10f)) {
                ensure(16f);text(canvas!!,line,MARGIN,y);y+=15f
            }
            y+=23f
            val note=if(doc.kind=="invoice")"Payment due upon completion unless otherwise agreed." else
                "Estimate based on visible work; additional damage requires separate authorization. Valid for 30 days."
            for(line in lines(note,PAGE_W-MARGIN*2,9f)){ensure(16f);text(canvas!!,line,MARGIN,y,9f,false,gray);y+=14f}
            y+=24f;ensure(45f)
            text(canvas!!,"Customer signature: __________________________",MARGIN,y,9f)
            text(canvas!!,"Date: ______________",370f,y,9f)
            page?.let { pdf.finishPage(it) }
            val stream=ByteArrayOutputStream();pdf.writeTo(stream);return stream.toByteArray()
        } finally { pdf.close();logo?.recycle() }
    }
    private fun panelCharge(doc:Document,p:Panel):Double {
        val unit=Pricing.compute(doc.job,doc.prefs).unitRates
        val parts=mapOf("primer" to p.primer,"base" to p.base,"clear" to p.clear,"bulldog" to p.bulldog)
        val cost=parts.entries.sumOf { (k,v)->v*(unit[k] ?: 0.0) }
        val consumables=if(doc.job.panels.isEmpty())0.0 else doc.prefs.consumables.values.sum()/doc.job.panels.size
        return (cost+consumables)*(1+doc.prefs.markup/100)+p.repairCharge
    }
    fun jpeg(context:Context,doc:Document):ByteArray {
        val logo=BitmapFactory.decodeResource(context.resources,R.drawable.dc_auto_painting_logo)
        val height=(480+doc.job.panels.size*58+doc.job.notes.length/58*20).coerceAtLeast(790).coerceAtMost(6000)
        val bm=Bitmap.createBitmap(1224,height*2,Bitmap.Config.RGB_565)
        try {
            val c=Canvas(bm);c.drawColor(Color.WHITE);c.save();c.scale(2f,2f)
            heading(c,doc,logo)
            var y=282f
            text(c,"WORK DESCRIPTION / ITEMIZATION",MARGIN,y,11f,true,red);y+=23f
            for(p in doc.job.panels){
                for(l in lines(p.name+" · "+p.mode,310f)) { text(c,l,MARGIN,y,10f,true);y+=14f }
                text(c,dollars(p.hours*doc.prefs.rate+panelCharge(doc,p)),460f,y-14f,10f,true)
                y+=16f
            }
            val t=Pricing.compute(doc.job,doc.prefs)
            for((name,value) in listOf("Additional labor / R&I" to (doc.job.extraHours+doc.job.riHours)*doc.prefs.rate,
                "Garage / equipment fee" to t.overhead,"Discount" to -t.discount,"Tax" to t.tax)) {
                if(value!=0.0){text(c,name,MARGIN,y);text(c,dollars(value),460f,y,10f,true);y+=21f}
            }
            y+=16f;text(c,"TOTAL: ${dollars(doc.total)}",MARGIN,y,23f,true,red);y+=35f
            if(t.missing.isNotEmpty()){text(c,"PRELIMINARY — missing ${t.missing.joinToString()}",MARGIN,y,9f,true,red);y+=24f}
            text(c,"WORK NOTES",MARGIN,y,11f,true);y+=18f
            lines(doc.job.notes.ifBlank { "Surface preparation and selected refinishing services." },535f).forEach { text(c,it,MARGIN,y);y+=14f }
            y+=22f
            text(c,"Additional damage requires authorization. Thank you for your business.",MARGIN,y,9f,false,gray)
            c.restore()
            val output=ByteArrayOutputStream();bm.compress(Bitmap.CompressFormat.JPEG,92,output);return output.toByteArray()
        } finally { bm.recycle();logo?.recycle() }
    }
    fun cache(context:Context,doc:Document,pdf:Boolean):Uri {
        val folder=File(context.cacheDir,"shared").apply { mkdirs() }
        val safe=doc.id.replace(Regex("[^A-Za-z0-9_.-]"),"_")
        val file=File(folder,"DC_Auto_Painting_${safe}."+(if(pdf)"pdf" else "jpg"))
        FileOutputStream(file).use { it.write(if(pdf)pdf(context,doc) else jpeg(context,doc)) }
        return FileProvider.getUriForFile(context,"${context.packageName}.files",file)
    }
    fun print(context:Context,doc:Document) {
        val bytes=pdf(context,doc)
        val adapter=object:PrintDocumentAdapter(){
            override fun onLayout(oldAttributes:PrintAttributes?, newAttributes:PrintAttributes?, cancellationSignal:CancellationSignal?, callback:LayoutResultCallback?,extras:Bundle?) {
                if(cancellationSignal?.isCanceled==true){callback?.onLayoutCancelled();return}
                callback?.onLayoutFinished(PrintDocumentInfo.Builder("${doc.id}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN).build(),true)
            }
            override fun onWrite(pages:Array<out android.print.PageRange>?,destination:ParcelFileDescriptor?,cancellationSignal:CancellationSignal?,callback:WriteResultCallback?) {
                if(destination==null){callback?.onWriteFailed("Missing output");return}
                try { android.os.ParcelFileDescriptor.AutoCloseOutputStream(destination).use{it.write(bytes)}
                    callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES)) }
                catch(e:Exception){callback?.onWriteFailed(e.message)}
            }
        }
        (context.getSystemService(Context.PRINT_SERVICE) as PrintManager).print("DC Auto Painting ${doc.id}",adapter,null)
    }
    fun shareJpeg(context:Context,doc:Document,email:Boolean) {
        val uri=cache(context,doc,false)
        val intent=Intent(Intent.ACTION_SEND).apply {
            type="image/jpeg"
            putExtra(Intent.EXTRA_STREAM,uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_SUBJECT,"DC Auto Painting quote ${doc.id}")
            putExtra(Intent.EXTRA_TEXT,"DC Auto Painting estimate ${doc.id} for ${doc.job.customer}. JPEG quote attached.")
            if(email && doc.job.email.isNotBlank())putExtra(Intent.EXTRA_EMAIL,arrayOf(doc.job.email))
            if(!email && doc.job.phone.isNotBlank())putExtra("address",doc.job.phone)
            clipData=android.content.ClipData.newUri(context.contentResolver,"Quote JPEG",uri)
        }
        // ACTION_SEND is required to carry image/jpeg; recipients are prefilled only when supported by the chosen app.
        context.startActivity(Intent.createChooser(intent,if(email)"Email Quote • JPEG attachment" else "Text Quote • JPEG attachment"))
    }
}
