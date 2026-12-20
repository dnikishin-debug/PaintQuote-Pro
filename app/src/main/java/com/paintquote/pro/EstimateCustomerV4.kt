package com.paintquote.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val customerRed = Color(0xFFE32935)
private val customerBorder = Color(0xFF48515D)
private val customerMuted = Color(0xFFADB8C5)

/** Customer form for the v4 Estimate workflow. Uses existing Job fields and caller refresh. */
@Composable
fun EstimateCustomerV4(job: Job, onChanged: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1E23)),
        border = BorderStroke(1.dp, customerBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("01  /  CUSTOMER INFORMATION", color = Color.White,
                fontSize = 16.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = customerRed.copy(alpha = 0.6f))
            Text("Enter the contact details for this estimate.",
                color = customerMuted, fontSize = 12.sp)

            CustomerInputV4("Customer name", job.customer, KeyboardType.Text) {
                job.customer = it
                onChanged()
            }
            CustomerInputV4("Phone", job.phone, KeyboardType.Phone) {
                job.phone = it
                onChanged()
            }
            CustomerInputV4("Email", job.email, KeyboardType.Email) {
                job.email = it
                onChanged()
            }
        }
    }
}

@Composable
private fun CustomerInputV4(
    label: String,
    value: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(11.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = customerRed,
            unfocusedBorderColor = customerBorder,
            focusedLabelColor = customerRed
        )
    )
}
