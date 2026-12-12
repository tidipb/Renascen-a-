package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsHubScreen(
    viewModel: MainViewModel,
    onNavigateToLineup: () -> Unit
) {
    val currentRole by viewModel.currentUserRole.collectAsState()
    val athletes by viewModel.athletes.collectAsState()
    val selectedAthlete = athletes.firstOrNull()

    var showCardDialog by remember { mutableStateOf(false) }
    var showArtDialog by remember { mutableStateOf(false) }
    var selectedArtType by remember { mutableStateOf("Resultado Final") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ferramentas & Gestão", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Role Switcher Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("Perfil de Acesso (Simulação)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Alterne o perfil para testar permissões da diretoria, comissão e atletas:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserRole.values().forEach { role ->
                                FilterChip(
                                    selected = currentRole == role,
                                    onClick = { viewModel.setUserRole(role) },
                                    label = { Text(role.name.take(4)) }
                                )
                            }
                        }
                    }
                }
            }

            // Tools Section
            item {
                Text("Funcionalidades Operacionais", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolCard(
                        title = "Carteirinha Digital",
                        subtitle = "QR Code & ID",
                        icon = Icons.Default.Badge,
                        modifier = Modifier.weight(1f),
                        onClick = { showCardDialog = true }
                    )
                    ToolCard(
                        title = "Artes p/ Redes",
                        subtitle = "Gerador de Posts",
                        icon = Icons.Default.Share,
                        modifier = Modifier.weight(1f),
                        onClick = { showArtDialog = true }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolCard(
                        title = "Montar Escalação",
                        subtitle = "Prancheta Tática",
                        icon = Icons.Default.Sports,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToLineup
                    )
                    ToolCard(
                        title = "Figurinhas do Elenco",
                        subtitle = "Cards de Atletas",
                        icon = Icons.Default.Portrait,
                        modifier = Modifier.weight(1f),
                        onClick = { showCardDialog = true }
                    )
                }
            }
        }
    }

    if (showCardDialog && selectedAthlete != null) {
        AlertDialog(
            onDismissRequest = { showCardDialog = false },
            title = { Text("Carteirinha Digital — Renascença Fênix") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = selectedAthlete.shirtNumber.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(selectedAthlete.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${selectedAthlete.position} • Temporada 2026", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(
                        modifier = Modifier.size(120.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(100.dp), tint = Color.Black)
                        }
                    }
                    Text("ID Interno: RFC-2026-${selectedAthlete.id}", style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = { showCardDialog = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    if (showArtDialog) {
        AlertDialog(
            onDismissRequest = { showArtDialog = false },
            title = { Text("Gerador de Artes para Redes Sociais") },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Selecione o modelo de arte esportiva:", style = MaterialTheme.typography.bodyMedium)
                    listOf("Resultado Final", "Escalação Oficial", "Artilheiro da Partida", "Melhor Jogador", "Próximo Confronto").forEach { art ->
                        OutlinedButton(
                            onClick = { selectedArtType = art; showArtDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(art)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showArtDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun ToolCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
