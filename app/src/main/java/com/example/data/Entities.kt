package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "athletes")
data class AthleteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val sportsName: String,
    val shirtNumber: Int,
    val birthDate: String,
    val position: String, // Goleiro, Zagueiro, Lateral-direito, Lateral-esquerdo, Volante, Meio-campo, Meia-atacante, Ponta, Centroavante
    val dominantFoot: String, // Destro, Canhoto, Ambidestro
    val height: String,
    val weight: String,
    val phone: String,
    val emergencyContact: String,
    val joinDate: String,
    val status: String, // Ativo, Afastado, Desligado
    val photoUrl: String = "",
    val seasonYear: String = "2026",
    val role: String = "ATLETA" // PRESIDENTE, TECNICO, AUXILIAR, ATLETA
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val opponent: String,
    val opponentCrest: String = "",
    val date: String,
    val time: String,
    val location: String,
    val stadium: String,
    val championship: String,
    val matchType: String, // Campeonato, Amistoso, Copa
    val isHome: Boolean,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val isFinished: Boolean = false,
    val mvpAthleteId: Long = 0L,
    val notes: String = "",
    val lineupJson: String = "",
    val substitutesJson: String = "",
    val staffJson: String = ""
)

@Entity(tableName = "match_events")
data class MatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val athleteId: Long,
    val athleteName: String,
    val minute: Int,
    val eventType: String, // GOAL, ASSIST, YELLOW_CARD, RED_CARD, PENALTY_SCORED, PENALTY_MISSED, SAVE, GOAL_CONCEDED
    val details: String = ""
)

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val date: String,
    val category: String, // Comunicado, Convocação, Partida, Aniversário, Aviso
    val imageUrl: String = ""
)

@Entity(tableName = "call_ups")
data class CallUpEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val athleteId: Long,
    val athleteName: String,
    val position: String,
    val number: Int,
    val status: String // CONFIRMED, PENDING, UNAVAILABLE
)

@Entity(tableName = "museum_items")
data class MuseumItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val year: String,
    val category: String, // Trophy, HistoricSquad, Milestone, Photo
    val imageUrl: String = ""
)

@Entity(tableName = "seasons")
data class SeasonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val yearName: String,
    val isCurrent: Boolean = false,
    val description: String = ""
)
