package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MatchEntity
import com.example.data.MatchEventEntity
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    matchId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val matches by viewModel.matches.collectAsState()
    val matchEvents by viewModel.matchEvents.collectAsState()
    val athletes by viewModel.athletes.collectAsState()
    val userRole by viewModel.currentUserRole.collectAsState()

    val match = matches.firstOrNull { idMatches(it.id, matchId) }
    val events = matchEvents.filter { it.matchId == matchId }

    var showEventDialog by remember { mutableStateOf(false) }
    var showScoreDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(match?.let { "vs ${it.opponent}" } ?: "Detalhes da Partida", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (userRole == UserRole.PRESIDENTE || userRole == UserRole.TECNICO || userRole == UserRole.AUXILIAR) {
                        IconButton(onClick = { showScoreDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar Placar")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            if ((userRole == UserRole.PRESIDENTE || userRole == UserRole.TECNICO || userRole == UserRole.AUXILIAR) && match?.isFinished == true) {
                FloatingActionButton(onClick = { showEventDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar Evento (Súmula)")
                }
            }
        }
    ) { padding ->
        if (match == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Partida não encontrada.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Scoreboard Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(match.championship, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text("Renascença Fênix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(if (match.isHome) "Mandante" else "Visitante", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${match.homeGoals} x ${match.awayGoals}",
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(match.opponent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(if (match.isHome) "Visitante" else "Mandante", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Data: ${match.date} às ${match.time}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Local: ${match.stadium}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Match Events / Súmula Digital
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Súmula Digital & Acontecimentos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (userRole == UserRole.PRESIDENTE || userRole == UserRole.TECNICO || userRole == UserRole.AUXILIAR) {
                            TextButton(onClick = { showEventDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Adicionar Evento")
                            }
                        }
                    }
                }

                if (events.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("Nenhum evento registrado na súmula ainda.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(events) { event ->
                        MatchEventCard(event = event, onDelete = { viewModel.deleteMatchEvent(event) })
                    }
                }
            }
        }
    }

    if (showScoreDialog && match != null) {
        EditScoreDialog(
            match = match,
            onDismiss = { showScoreDialog = false },
            onSave = { home, away, finished ->
                viewModel.updateMatch(match.copy(homeGoals = home, awayGoals = away, isFinished = finished))
                showScoreDialog = false
            }
        )
    }

    if (showEventDialog && match != null) {
        AddMatchEventDialog(
            athletes = athletes,
            matchId = matchId,
            onDismiss = { showEventDialog = false },
            onSave = { event ->
                viewModel.addMatchEvent(event)
                showEventDialog = false
            }
        )
    }
}

fun idMatches(a: Long, b: Long) = a == b

@Composable
fun MatchEventCard(event: MatchEventEntity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when (event.eventType) {
                    "GOAL" -> MaterialTheme.colorScheme.primaryContainer
                    "YELLOW_CARD" -> MaterialTheme.colorScheme.secondaryContainer
                    "RED_CARD" -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = "${event.minute}'",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${event.athleteName} (${event.eventType})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                if (event.details.isNotBlank()) {
                    Text(
                        text = event.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun EditScoreDialog(match: MatchEntity, onDismiss: () -> Unit, onSave: (Int, Int, Boolean) -> Unit) {
    var home by remember { mutableStateOf(match.homeGoals.toString()) }
    var away by remember { mutableStateOf(match.awayGoals.toString()) }
    var finished by remember { mutableStateOf(match.isFinished) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atualizar Placar e Súmula") },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = home, onValueChange = { home = it }, label = { Text("Gols Fênix") }, singleLine = true)
                OutlinedTextField(value = away, onValueChange = { away = it }, label = { Text("Gols Adversário") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = finished, onCheckedChange = { finished = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Partida Encerrada")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(home.toIntOrNull() ?: 0, away.toIntOrNull() ?: 0, finished)
            }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun AddMatchEventDialog(athletes: List<com.example.data.AthleteEntity>, matchId: Long, onDismiss: () -> Unit, onSave: (MatchEventEntity) -> Unit) {
    var selectedAthlete by remember { mutableStateOf(athletes.firstOrNull()) }
    var minute by remember { mutableStateOf("10") }
    var eventType by remember { mutableStateOf("GOAL") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Evento na Súmula") },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = minute, onValueChange = { minute = it }, label = { Text("Minuto do Jogo") }, singleLine = true)
                OutlinedTextField(value = eventType, onValueChange = { eventType = it }, label = { Text("Tipo (GOAL, ASSIST, YELLOW_CARD, RED_CARD)") }, singleLine = true)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Detalhes / Observação") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val min = minute.toIntOrNull() ?: 1
                selectedAthlete?.let { ath ->
                    onSave(
                        MatchEventEntity(
                            matchId = matchId,
                            athleteId = ath.id,
                            athleteName = ath.sportsName,
                            minute = min,
                            eventType = eventType,
                            details = details
                        )
                    )
                }
            }) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
