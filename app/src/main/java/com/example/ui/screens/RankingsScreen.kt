package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingsScreen(
    viewModel: MainViewModel
) {
    val athletes by viewModel.athletes.collectAsState()
    val matchEvents by viewModel.matchEvents.collectAsState()

    var selectedCategory by remember { mutableStateOf(0) } // 0: Artilheiros, 1: Assistências, 2: Cartões

    val scorerList = athletes.map { athlete ->
        val goals = matchEvents.count { it.athleteId == athlete.id && (it.eventType == "GOAL" || it.eventType == "PENALTY_SCORED") }
        val assists = matchEvents.count { it.athleteId == athlete.id && it.eventType == "ASSIST" }
        Triple(athlete, goals, assists)
    }.sortedByDescending { if (selectedCategory == 1) it.third else it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rankings do Elenco", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(selectedTabIndex = selectedCategory) {
                Tab(selected = selectedCategory == 0, onClick = { selectedCategory = 0 }, text = { Text("Artilheiros") })
                Tab(selected = selectedCategory == 1, onClick = { selectedCategory = 1 }, text = { Text("Assistências") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(scorerList) { index, item ->
                    val athlete = item.first
                    val primaryStat = if (selectedCategory == 0) item.second else item.third

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Position index badge
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = when (index) {
                                    0 -> MaterialTheme.colorScheme.secondary
                                    1 -> MaterialTheme.colorScheme.surfaceVariant
                                    2 -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}º",
                                        fontWeight = FontWeight.Bold,
                                        color = if (index == 0) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(athlete.sportsName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${athlete.position} • Camisa ${athlete.shirtNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "$primaryStat ${if (selectedCategory == 0) "Gols" else "Assists"}",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
