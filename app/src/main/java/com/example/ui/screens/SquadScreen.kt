package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AthleteEntity
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadScreen(
    viewModel: MainViewModel,
    onSelectAthlete: (Long) -> Unit
) {
    val athletes by viewModel.athletes.collectAsState()
    val userRole by viewModel.currentUserRole.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPosition by remember { mutableStateOf("Todos") }
    var showAddDialog by remember { mutableStateOf(false) }

    val positions = listOf("Todos", "Goleiro", "Zagueiro", "Lateral", "Volante", "Meia-campo", "Ponta", "Centroavante")

    val filteredAthletes = athletes.filter { athlete ->
        val matchesSearch = athlete.fullName.contains(searchQuery, ignoreCase = true) ||
                athlete.sportsName.contains(searchQuery, ignoreCase = true) ||
                athlete.shirtNumber.toString().contains(searchQuery)
        val matchesPos = selectedPosition == "Todos" || athlete.position.contains(selectedPosition, ignoreCase = true)
        matchesSearch && matchesPos
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Elenco Oficial", fontWeight = FontWeight.Bold) },
                actions = {
                    if (userRole == UserRole.PRESIDENTE || userRole == UserRole.TECNICO) {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Adicionar Atleta")
                        }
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search & Filter
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Pesquisar por nome, apelido ou camisa...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Position Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(positions) { pos ->
                    FilterChip(
                        selected = selectedPosition == pos,
                        onClick = { selectedPosition = pos },
                        label = { Text(pos) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Athletes List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAthletes) { athlete ->
                    AthleteCard(athlete = athlete, onClick = { onSelectAthlete(athlete.id) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddAthleteDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newAthlete ->
                viewModel.addAthlete(newAthlete)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AthleteCard(athlete: AthleteEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number Box
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = athlete.shirtNumber.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = athlete.sportsName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (athlete.role != "ATLETA") {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondary
                        ) {
                            Text(
                                text = athlete.role,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = "${athlete.position} • ${athlete.dominantFoot}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AddAthleteDialog(onDismiss: () -> Unit, onSave: (AthleteEntity) -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var sportsName by remember { mutableStateOf("") }
    var shirtNumber by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("Meia-campo") }
    var dominantFoot by remember { mutableStateOf("Destro") }
    var phone by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar Novo Atleta") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nome Completo") }, singleLine = true)
                OutlinedTextField(value = sportsName, onValueChange = { sportsName = it }, label = { Text("Apelido Esportivo") }, singleLine = true)
                OutlinedTextField(value = shirtNumber, onValueChange = { shirtNumber = it }, label = { Text("Número da Camisa") }, singleLine = true)
                OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Posição") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefone") }, singleLine = true)
                OutlinedTextField(value = emergencyContact, onValueChange = { emergencyContact = it }, label = { Text("Contato de Emergência") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = shirtNumber.toIntOrNull() ?: 10
                    if (fullName.isNotBlank() && sportsName.isNotBlank()) {
                        onSave(
                            AthleteEntity(
                                fullName = fullName,
                                sportsName = sportsName,
                                shirtNumber = num,
                                birthDate = "01/01/2000",
                                position = position,
                                dominantFoot = dominantFoot,
                                height = "1.75m",
                                weight = "73kg",
                                phone = phone,
                                emergencyContact = emergencyContact,
                                joinDate = "2026",
                                status = "Ativo"
                            )
                        )
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
