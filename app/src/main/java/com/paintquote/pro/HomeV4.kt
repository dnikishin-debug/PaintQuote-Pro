package com.paintquote.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val V4Canvas = Color(0xFF080D14)
private val V4Surface = Color(0xFF111C27)
private val V4Raised = Color(0xFF172532)
private val V4Red = Color(0xFFE32935)
private val V4Muted = Color(0xFFB5C1CC)
private val V4Green = Color(0xFF4CE18A)
private val V4Border = Color(0xFF354758)

/**
 * PaintQuote Pro v4 Home screen, second visual iteration.
 * Keeps the existing public interface and all data/pricing code unchanged.
 * Relies on HomeHeroV4.kt and its paintquote_home_car drawable.
 */
@Composable
fun HomeV4(
    records: List<Document>,
    onNewEstimate: () -> Unit,
    onJobs: () -> Unit,
    onMaterials: () -> Unit,
    onOpenRecord: (Document) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(V4Canvas),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Single hero card instead of a separate hero and oversized welcome card.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = V4Surface),
                border = BorderStroke(1.dp, V4Border)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(
                        Brush.verticalGradient(listOf(V4Raised, V4Surface))
                    ),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    HomeHeroV4()
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "PAINTQUOTE PRO  /  ESTIMATING STUDIO",
                            color = V4Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = onNewEstimate,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = V4Red,
                                contentColor = Color.White
                            )
                        ) {
                            Text("+  New Estimate", color = Color.White, fontSize = 17.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("QUICK ACCESS", fontSize = 12.sp,
                fontWeight = FontWeight.Bold, color = V4Muted)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeShortcutV4("JOBS", "Estimates & repairs", "J", onJobs,
                    Modifier.weight(1f))
                HomeShortcutV4("MATERIALS", "Products & ratios", "M", onMaterials,
                    Modifier.weight(1f))
                // Customer directory isn't implemented yet. Do not route it to a fake screen.
                HomeShortcutV4("CUSTOMERS", "Coming soon", "C", {},
                    Modifier.weight(1f), enabled = false)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("RECENT ACTIVITY", modifier = Modifier.weight(1f),
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onJobs) {
                    Text("View all jobs  >", color = V4Red)
                }
            }
        }
        if (records.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = V4Surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("No estimates yet. Start with New Estimate.",
                        color = V4Muted, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(records.take(5), key = { it.id }) { doc ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenRecord(doc) },
                    colors = CardDefaults.cardColors(containerColor = V4Surface),
                    border = BorderStroke(1.dp, V4Border),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (doc.kind == "invoice") "I" else "E",
                            color = V4Red, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(doc.id, color = Color.White,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "${doc.job.customer.ifBlank { "Unnamed customer" }} | ${doc.job.year} ${doc.job.vehicle}",
                                color = V4Muted, fontSize = 11.sp, maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(doc.status, color = V4Muted, fontSize = 10.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(dollars(doc.total), color = V4Green,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(doc.savedAt.take(10), color = V4Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun HomeShortcutV4(
    title: String,
    caption: String,
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 103.dp),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = V4Surface,
            disabledContainerColor = Color(0xFF1A232C)
        ),
        border = BorderStroke(1.dp, V4Border)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(symbol, color = if (enabled) V4Red else V4Muted,
                fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text(title, color = Color.White, fontWeight = FontWeight.Bold,
                fontSize = 10.sp, maxLines = 1)
            Text(caption, color = V4Muted, fontSize = 10.sp,
                lineHeight = 13.sp, maxLines = 2)
        }
    }
}
