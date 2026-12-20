package com.paintquote.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val finalRed = Color(0xFFE32935)
private val finalGreen = Color(0xFF4CE18A)
private val finalMuted = Color(0xFFB4C0CC)
private val finalBorder = Color(0xFF465360)
private val finalSurface = Color(0xFF1C1E23)

/**
 * PaintQuote Pro v4 final estimate screen.
 * Visual component only: the caller owns saving, preview and delivery.
 * Uses Pricing.compute() as the single source of estimate totals.
 */
@Composable
fun EstimateFinalV4(
    job: Job,
    prefs: Preferences,
    onJobChanged: () -> Unit,
    onViewQuote: () -> Unit,
    onSaveEstimate: () -> Unit,
    onSaveAndDeliver: () -> Unit
) {
    val totals = Pricing.compute(job, prefs)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FinalCardV4("05  /  FINALIZE & DELIVER") {
            Text("Review your estimate before saving or sharing.",
                color = finalMuted, fontSize = 12.sp)
            FinalDetailV4("Estimate", job.estimate.ifBlank { "Not assigned" })
            FinalDetailV4("Customer", job.customer.ifBlank { "Not entered" })
            FinalDetailV4("Vehicle", listOf(job.year, job.vehicle).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Not entered" })
            FinalDetailV4("Paint code", job.code.ifBlank { "Not entered" })
            FinalDetailV4("Selected panels", job.panels.size.toString())
            FinalDetailV4("Labor hours", "${totals.hours} hr")
            HorizontalDivider(color = finalBorder)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ESTIMATE TOTAL", color = Color.White, fontWeight = FontWeight.Bold)
                Text(dollars(totals.total), color = finalGreen,
                    fontWeight = FontWeight.Black, fontSize = 22.sp)
            }
            if (totals.missing.isNotEmpty()) {
                Text(
                    "PRELIMINARY: Missing material prices: ${totals.missing.joinToString()}",
                    color = finalRed, fontSize = 12.sp
                )
            }
        }

        FinalCardV4("WORK NOTES") {
            OutlinedTextField(
                value = job.notes,
                onValueChange = { job.notes = it; onJobChanged() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp),
                label = { Text("Repair details and customer notes") },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(11.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = finalRed,
                    unfocusedBorderColor = finalBorder,
                    focusedLabelColor = finalRed
                )
            )
        }

        FinalCardV4("ESTIMATE ACTIONS") {
            OutlinedButton(
                onClick = onViewQuote,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                border = BorderStroke(1.dp, finalMuted),
                shape = RoundedCornerShape(11.dp)
            ) { Text("View Quote", color = Color.White, fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = onSaveEstimate,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                border = BorderStroke(1.dp, finalRed),
                shape = RoundedCornerShape(11.dp)
            ) { Text("Save Estimate", color = Color.White, fontWeight = FontWeight.Bold) }
            Button(
                onClick = onSaveAndDeliver,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = finalRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(11.dp)
            ) { Text("Save & Deliver", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun FinalCardV4(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = finalSurface),
        border = BorderStroke(1.dp, finalBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = finalRed.copy(alpha = 0.65f))
            content()
        }
    }
}

@Composable
private fun FinalDetailV4(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, modifier = Modifier.weight(1f), color = finalMuted, fontSize = 13.sp)
        Text(value, modifier = Modifier.weight(1.4f), color = Color.White,
            fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
