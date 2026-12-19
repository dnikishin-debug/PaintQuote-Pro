package com.paintquote.pro

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
/**
 * American-flag and chrome PaintQuote Pro header branding.
 * Visual only: no changes to navigation, database, pricing, or app version metadata.
 * PNG placed in app/src/main/res/drawable/paintquote_brand_header.png
 */
@Composable
fun PaintQuoteBrandHeaderV4(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(id = R.drawable.paintquote_brand_header),
            contentDescription = "PaintQuote Pro branding with American flag",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 92.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.FillWidth
        )
    }
}
@Composable
fun PaintQuoteCompactHeaderV4(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF111820))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.paintquote_brand_header
            ),
            contentDescription = "PaintQuote Pro American flag branding",
            modifier = Modifier
                .width(110.dp)
                .height(55.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit
        )

        Column {
            Text(
                "PAINTQUOTE PRO",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "DC AUTO PAINTING • ESTIMATING",
                color = Color(0xFFA1A7B0),
                fontSize = 10.sp
            )
        }
    }
}
