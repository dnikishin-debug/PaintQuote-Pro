package com.paintquote.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val pricingRedV4 = Color(0xFFE32935)
private val pricingMutedV4 = Color(0xFFB4C0CC)
private val pricingGreenV4 = Color(0xFF4CE18A)
private val pricingBorderV4 = Color(0xFF465360)

/** Visual-only redesign: retains all existing Job/Preferences fields and Pricing.compute(). */
@Composable
fun EstimatePricingV4(
    job: Job,
    prefs: Preferences,
    onJobChanged: () -> Unit,
    onPrefsChanged: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PricingGroupV4("04  /  LABOR RATES") {
            PricingNumberV4("Hourly labor rate ($)", prefs.rate) { prefs.rate = it; onPrefsChanged() }
            PricingNumberV4("Additional bodywork hours", job.extraHours) { job.extraHours = it; onJobChanged() }
            PricingNumberV4("R&I hours", job.riHours) { job.riHours = it; onJobChanged() }
        }
        PricingGroupV4("PAINT & MATERIALS") {
            PricingNumberV4("Material markup (%)", prefs.markup) { prefs.markup = it; onPrefsChanged() }
            PricingNumberV4("Basecoat purchase price ($, this job)", job.basecoatPrice, allowEmpty = true) {
                job.basecoatPrice = it; onJobChanged()
            }
            PricingNumberV4("Basecoat container size (fl oz)", job.basecoatSize) { job.basecoatSize = it; onJobChanged() }
            Text("Color-specific basecoat price is saved per job, not in Materials.",
                color = pricingMutedV4, fontSize = 11.sp)
        }
        PricingGroupV4("FEES & ADJUSTMENTS") {
            PricingNumberV4("Garage / equipment fee ($)", prefs.overhead) { prefs.overhead = it; onPrefsChanged() }
            PricingNumberV4("Discount ($)", prefs.discount) { prefs.discount = it; onPrefsChanged() }
            PricingNumberV4("Applicable tax (%)", prefs.tax) { prefs.tax = it; onPrefsChanged() }
        }
        PricingGroupV4("ESTIMATE SUMMARY") {
            val result = Pricing.compute(job, prefs)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Labor hours", color = pricingMutedV4)
                Text("${result.hours} hr", color = Color.White, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = pricingBorderV4)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Current estimate", color = Color.White, fontWeight = FontWeight.Bold)
                Text(dollars(result.total), color = pricingGreenV4,
                    fontWeight = FontWeight.Black, fontSize = 20.sp)
            }
            if (result.missing.isNotEmpty()) {
                Text("PRELIMINARY: Missing material prices: ${result.missing.joinToString()}",
                    color = pricingRedV4, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PricingGroupV4(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1E23)),
        border = BorderStroke(1.dp, pricingBorderV4)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = pricingRedV4.copy(alpha = 0.6f))
            content()
        }
    }
}

@Composable
private fun PricingNumberV4(label: String, value: Double, onChange: (Double) -> Unit) {
    PricingNumberV4(label, value as Double?, false) { newValue -> newValue?.let(onChange) }
}

@Composable
private fun PricingNumberV4(
    label: String,
    value: Double?,
    allowEmpty: Boolean,
    onChange: (Double?) -> Unit
) {
    var text by remember(label, value) { mutableStateOf(value?.toString() ?: "") }
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            text = input
            if (input.isBlank() && allowEmpty) onChange(null)
            else input.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.let(onChange)
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = pricingRedV4,
            unfocusedBorderColor = pricingBorderV4,
            focusedLabelColor = pricingRedV4
        )
    )
}
