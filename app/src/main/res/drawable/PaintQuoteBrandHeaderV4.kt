package com.paintquote.pro

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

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
