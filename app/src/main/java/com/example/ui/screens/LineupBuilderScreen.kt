package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineupBuilderScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val athletes by viewModel.athletes.collectAsState()
    var formation by remember { mutableStateOf("4-3-3") }

    val formations = listOf("4-3-3", "4-4-2", "3-5-2")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Montador de Escalação", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Formation Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Esquema Tático:", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formations.forEach { f ->
                        FilterChip(
                            selected = formation == f,
                            onClick = { formation = f },
                            label = { Text(f) }
                        )
                    }
                }
            }

            // Virtual Football Pitch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(16.dp)
                    .background(Color(0xFF1B5E20), RoundedCornerShape(16.dp))
            ) {
                // Pitch lines canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    // Center line
                    drawLine(Color.White.copy(alpha = 0.5f), Offset(0f, height / 2f), Offset(width, height / 2f), strokeWidth = 2.dp.toPx())
                    // Center circle
                    drawCircle(Color.White.copy(alpha = 0.5f), radius = 50.dp.toPx(), center = Offset(width / 2f, height / 2f), style = Stroke(width = 2.dp.toPx()))
                    // Penalty boxes
                    drawRect(Color.White.copy(alpha = 0.5f), topLeft = Offset(width / 4f, 0f), size = androidx.compose.ui.geometry.Size(width / 2f, 60.dp.toPx()), style = Stroke(width = 2.dp.toPx()))
                    drawRect(Color.White.copy(alpha = 0.5f), topLeft = Offset(width / 4f, height - 60.dp.toPx()), size = androidx.compose.ui.geometry.Size(width / 2f, 60.dp.toPx()), style = Stroke(width = 2.dp.toPx()))
                }

                // Pitch Overlay info
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Esquema: $formation • Renascença Fênix", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Titulares em Campo", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Titulares Selecionados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start).padding(horizontal = 16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(athletes.take(11)) { athlete ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        text = "${athlete.shirtNumber}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(athlete.sportsName, fontWeight = FontWeight.Bold)
                            }
                            Text(athlete.position, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
