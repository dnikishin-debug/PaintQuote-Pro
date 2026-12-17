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

/**
 * First v4 visual milestone: Home only, deliberately no database or pricing changes.
 * Customer management is not yet implemented; its shortcut is disabled intentionally.
 * Use this inside the existing Scaffold's Home branch.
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = V4Surface),
                border = BorderStroke(1.dp, Color(0xFF354758))
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF371018), V4Raised, V4Surface)))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("PROFESSIONAL AUTOMOTIVE", color = V4Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Paint estimating, made simple.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, lineHeight = 30.sp)
                    Text("Create accurate estimates and manage work, even offline.", color = V4Muted, fontSize = 13.sp)
                    Button(
                        onClick = onNewEstimate,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = V4Red),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text("＋  New Estimate", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
        item {
            Text("QUICK ACCESS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = V4Muted)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HomeShortcutV4("JOBS", "Estimates & repairs", "▤", onJobs, Modifier.weight(1f))
                HomeShortcutV4("MATERIALS", "Products & ratios", "◈", onMaterials, Modifier.weight(1f))
            }
        }
        item {
            // Placeholder until v4 introduces a dedicated customer directory and records.
            Card(
                colors = CardDefaults.cardColors(containerColor = V4Surface),
                border = BorderStroke(1.dp, Color(0xFF364557)),
                shape = RoundedCornerShape(13.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("♙", color = V4Muted, fontSize = 22.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Customers", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Customer directory planned for v4", color = V4Muted, fontSize = 12.sp)
                    }
                    Text("COMING SOON", color = V4Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("RECENT ACTIVITY", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onJobs) { Text("View all jobs  ›", color = V4Red) }
            }
        }
        if (records.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = V4Surface), shape = RoundedCornerShape(12.dp)) {
                    Text("No estimates yet. Start with New Estimate.", color = V4Muted, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(records.take(5), key = { it.id }) { doc ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenRecord(doc) },
                    colors = CardDefaults.cardColors(containerColor = V4Surface),
                    border = BorderStroke(1.dp, Color(0xFF344554)),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (doc.kind == "invoice") "▣" else "▤", color = V4Red, fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(doc.id, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${doc.job.customer.ifBlank { "Unnamed customer" }} • ${doc.job.year} ${doc.job.vehicle}", color = V4Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(doc.status, color = V4Muted, fontSize = 10.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(dollars(doc.total), color = V4Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 110.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = V4Surface),
        border = BorderStroke(1.dp, Color(0xFF3A4D60))
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(symbol, color = V4Red, fontSize = 24.sp)
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(caption, color = V4Muted, fontSize = 10.sp, maxLines = 2)
        }
    }
}
