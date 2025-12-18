package com.photocleanassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.photocleanassistant.ui.state.CompareState
import com.photocleanassistant.ui.state.PreviewPhoto

@Composable
fun FullPreviewCompareScreen(
    state: CompareState,
    onSelectKeep: () -> Unit,
    onBack: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B1120)) {
        Column {
            TopAppBar(
                title = { Text("Preview compare", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    state.matchReason,
                    color = Color(0xFF38BDF8),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PreviewColumn(
                        photo = state.keepCandidate,
                        highlight = true,
                        modifier = Modifier.weight(1f)
                    )
                    PreviewColumn(
                        photo = state.altCandidate,
                        highlight = false,
                        modifier = Modifier.weight(1f)
                    )
                }
                SuggestionsCard(state.suggestions)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onSelectKeep,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                    ) {
                        Text("Keep ${state.keepCandidate.title}")
                    }
                    Button(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Back", color = Color(0xFF0F172A))
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewColumn(
    photo: PreviewPhoto,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = if (highlight) Color(0xFF1E293B) else Color(0xFF111827)),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(photo.title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("${photo.source} • ${photo.size}", color = Color(0xFF94A3B8))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFF0F172A), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Preview",
                    color = Color(0xFF475569)
                )
            }
            Text(photo.timestamp, color = Color(0xFF94A3B8))
            Text("Resolution: ${photo.resolution}", color = Color(0xFF94A3B8))
            Text("Similarity score ${photo.similarityScore}%", color = Color(0xFF38BDF8))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                photo.qualityNotes.forEach { note ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (highlight) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (highlight) Color(0xFF22C55E) else Color(0xFFFBBF24)
                        )
                        Text(
                            text = note,
                            color = Color.White,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionsCard(items: List<String>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Assistant suggestions", color = Color.White, fontWeight = FontWeight.SemiBold)
            items.forEach { suggestion ->
                Text(
                    text = suggestion,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
