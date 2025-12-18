package com.photocleanassistant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Timeline
import com.photocleanassistant.ui.state.CleanupState
import com.photocleanassistant.ui.state.ClusterState
import com.photocleanassistant.ui.state.ClusterItem
import com.photocleanassistant.ui.state.PreventionState
import com.photocleanassistant.ui.state.SettingsState

@Composable
fun DuplicateGroupsScreen(
    state: ClusterState,
    onOpenCompare: () -> Unit,
    onOpenCleanup: () -> Unit,
    onBack: () -> Unit
) {
    Surface {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("${state.id} - ${state.items.size} items - ${state.matchPercent}% match", style = MaterialTheme.typography.titleLarge)
            StatusChip(state.reason)
            val hero = state.items.firstOrNull { it.isRecommended } ?: state.items.firstOrNull()
            hero?.let {
                RecommendedClusterCard(item = it, matchPercent = state.matchPercent)
            }
            state.items.filter { it.id != hero?.id }.forEach { item ->
                DuplicateCard(item)
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onOpenCompare,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Preview side-by-side")
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onOpenCleanup,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                    ) {
                        Text("Accept keep + cleanup")
                    }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(text: String) {
    Surface(
        color = Color(0xFFE0F2FE),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            color = Color(0xFF1D4ED8),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RecommendedClusterCard(
    item: ClusterItem,
    matchPercent: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(item.accentColor)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Recommended keep", color = Color(0xFF059669), fontWeight = FontWeight.SemiBold)
            Text(item.label, style = MaterialTheme.typography.titleLarge)
            Text("${item.size} • ${item.source}", color = Color(0xFF475569))
            Text(item.qualityNote, color = Color(0xFF475569))
            StatusChip("$matchPercent% match confidence")
        }
    }
}

@Composable
private fun DuplicateCard(item: ClusterItem) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(item.accentColor)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(item.label, fontWeight = FontWeight.SemiBold)
            Text("${item.size} • ${item.source}", color = Color(0xFF475569))
            Text(item.qualityNote, color = Color(0xFF94A3B8))
        }
    }
}

@Composable
fun CleanupAssistantScreen(
    state: CleanupState,
    onOpenLink: (String) -> Unit,
    onMarkCleaned: () -> Unit,
    onBack: () -> Unit
) {
    val resolved = state.duplicates.count { it.opened }
    val total = state.duplicates.size
    val progress = if (total == 0) 0f else resolved / total.toFloat()
    val readyToMark = resolved > 0

    Surface {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Cleanup assistant", style = MaterialTheme.typography.titleLarge)
            Text("Cluster ${state.clusterId}", fontWeight = FontWeight.SemiBold)
            Text("Keep ${state.keepLabel} - Resolve duplicates below")
            Stepper(progress = progress)
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1DB954),
                trackColor = Color(0xFFE2E8F0)
            )
            state.duplicates.forEach { duplicate ->
                CleanupDuplicateCard(
                    label = duplicate.label,
                    source = duplicate.source,
                    size = duplicate.size,
                    completed = duplicate.opened,
                    onOpenLink = { onOpenLink(duplicate.id) }
                )
            }
            Text(state.reminder, color = Color(0xFF0F172A))
            Button(
                onClick = onMarkCleaned,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                enabled = readyToMark
            ) {
                Text("Mark as cleaned")
            }
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip for now")
            }
        }
    }
}

@Composable
private fun Stepper(progress: Float) {
    val steps = listOf("Resolve", "Open in Google Photos", "Mark as cleaned")
    val activeIndex = when {
        progress >= 0.99f -> 2
        progress > 0f -> 1
        else -> 0
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = if (index <= activeIndex) Color(0xFF1DB954) else Color(0xFFE2E8F0),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${index + 1}",
                            color = if (index <= activeIndex) Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(label, color = Color(0xFF475569), modifier = Modifier.padding(top = 4.dp))
            }
            if (index < steps.lastIndex) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (index < activeIndex) Color(0xFF1DB954) else Color(0xFFE2E8F0))
                )
            }
        }
    }
}

@Composable
private fun CleanupDuplicateCard(
    label: String,
    source: String,
    size: String,
    completed: Boolean,
    onOpenLink: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, fontWeight = FontWeight.Medium)
                Text("$size - $source", color = Color(0xFF475569))
            }
            if (completed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF059669))
                    Text("Opened", color = Color(0xFF059669), modifier = Modifier.padding(start = 4.dp))
                }
            } else {
                Button(
                    onClick = onOpenLink,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFF2563EB))
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF2563EB))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open", color = Color(0xFF2563EB))
                }
            }
        }
    }
}

@Composable
fun PreventionScreen(
    state: PreventionState,
    onToggle: (String) -> Unit,
    onBack: () -> Unit
) {
    Surface {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Prevention & tips", style = MaterialTheme.typography.titleLarge)
            state.tiles.forEach { tile ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (tile.enabled) Color(0xFFE0F2F1) else Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(tile.title, fontWeight = FontWeight.SemiBold)
                            Text(tile.subtitle, color = Color(0xFF475569))
                        }
                        Switch(
                            checked = tile.enabled,
                            onCheckedChange = { onToggle(tile.id) }
                        )
                    }
                }
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onBack: () -> Unit,
    onExportReport: () -> Unit
) {
    Surface {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Settings & history", style = MaterialTheme.typography.titleLarge)
            SettingsSection("Scan defaults") {
                Text(state.scanDefault, color = Color(0xFF475569))
            }
            SettingsSection("Excluded folders") {
                state.excludedFolders.forEach { folder ->
                    Text(folder, color = Color(0xFF475569))
                }
            }
            SettingsSection("Cache") {
                Text("${state.cacheSizeMb} MB (Reset cache)", color = Color(0xFF475569))
            }
            SettingsSection("History") {
                HistoryTimeline(state.historyEntries)
            }
            Button(
                onClick = onExportReport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
            ) {
                Text("Export cleanup report")
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun HistoryTimeline(entries: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        entries.forEachIndexed { index, entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Timeline, contentDescription = null, tint = Color(0xFF2563EB))
                    if (index < entries.lastIndex) {
                        Spacer(
                            modifier = Modifier
                                .width(2.dp)
                                .height(16.dp)
                                .background(Color(0xFFE2E8F0))
                        )
                    }
                }
                Text(
                    entry,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}
