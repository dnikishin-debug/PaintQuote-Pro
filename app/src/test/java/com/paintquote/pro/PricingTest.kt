package com.paintquote.pro

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.json.JSONObject

@RunWith(RobolectricTestRunner::class)
class PricingTest {
    @Test fun defaultsAndMissingBasecoat() {
        val p=Preferences()
        assertEquals(30.0,p.rate,0.000001)
        assertEquals(0.0,p.markup,0.000001)
        assertEquals(50.0,p.overhead,0.000001)
        val j=Job(panels= mutableListOf(newPanel(1,"Front door")))
        assertTrue("base" in Pricing.compute(j,p).missing)
    }
    @Test fun mixesExactRatioAndComputes() {
        val p=Preferences();val j=Job(basecoatPrice=90.0,basecoatSize=32.0,
            panels= mutableListOf(newPanel(1,"Front door")))
        val t=Pricing.compute(j,p)
        val primer=((100.0/128)*4+(55.0/32)+(50.0/128)*2)/7
        val base=((90.0/32)*2+(50.0/128))/3
        val clear=((95.0/128)*4+(40.0/32))/5
        val coat=5*primer+8*base+14*clear
        val material=coat+95
        val expected=2.5*30+material+50
        assertEquals(material,t.materials,0.00001)
        assertEquals(expected,t.total,0.00001)
        assertTrue(t.missing.isEmpty())
    }
    @Test fun legacyBackupParsesAndPreservesJobBasecoat() {
        val p=Preferences()
        val j=Job(customer="Sample",basecoatPrice=90.0,panels= mutableListOf(newPanel(1,"Hood")))
        val doc=Document("EST-2026-0001","estimate","EST-2026-0001","2026-12-16T00:00:00Z",j,p,123.0)
        val b=JSONObject().put("format","paintquote-pro-backup").put("schema",1)
            .put("preferences",p.json()).put("history",JSONObject().put("nextEstimate",2)
                .put("nextInvoice",1).put("records",org.json.JSONArray().put(doc.json())))
        validateBackup(b)
        val restored=parseDocument(b.getJSONObject("history").getJSONArray("records").getJSONObject(0))
        assertEquals(90.0,restored.job.basecoatPrice!!,0.00001)
        assertEquals("EST-2026-0001",restored.id)
    }
    @Test fun deletedNumbersNotReusedBySchema() {
        val history=JSONObject().put("nextEstimate",7).put("nextInvoice",4)
            .put("records",org.json.JSONArray())
        val b=JSONObject().put("format","paintquote-pro-backup").put("schema",1)
            .put("preferences",Preferences().json()).put("history",history)
        validateBackup(b)
        assertEquals(7,b.getJSONObject("history").getInt("nextEstimate"))
    }
}
