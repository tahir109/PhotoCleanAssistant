package com.photocleanassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.photocleanassistant.model.MediaItem
import com.photocleanassistant.model.PhotoCluster

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    cluster: PhotoCluster,
    onNavigateBack: () -> Unit,
    onConfirmSelection: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review Duplicates") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Keeping 1 of ${cluster.count}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { onConfirmSelection(cluster.suggestedKeepId ?: "") }) {
                        Text("Confirm Selection")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            InfoBanner(cluster.clusterType)

            cluster.items.forEach { item ->
                PhotoComparisonCard(
                    item = item,
                    isSuggested = item.id == cluster.suggestedKeepId
                )
            }
        }
    }
}

@Composable
fun InfoBanner(type: PhotoCluster.ClusterType) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = when (type) {
                    PhotoCluster.ClusterType.EXACT_DUPLICATE -> "These files are identical in quality and content."
                    PhotoCluster.ClusterType.NEAR_DUPLICATE -> "These photos look almost identical. We recommend keeping the one with higher resolution."
                    else -> "These photos are very similar. Review carefully before deleting."
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun PhotoComparisonCard(item: MediaItem, isSuggested: Boolean) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        border = if (isSuggested) CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
            width = 2.dp
        ) else null
    ) {
        Column {
            // Placeholder for actual image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.TopEnd
            ) {
                if (isSuggested) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Recommended",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.filename,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                    Text(
                        text = String.format("%.2f MB", item.sizeInMb),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${item.resolution} • ${item.mimeType.split("/").last().uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
