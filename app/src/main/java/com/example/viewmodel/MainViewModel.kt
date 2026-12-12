package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AthleteEntity
import com.example.data.CallUpEntity
import com.example.data.MatchEntity
import com.example.data.MatchEventEntity
import com.example.data.MuseumItemEntity
import com.example.data.NewsEntity
import com.example.data.SeasonEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserRole {
    PRESIDENTE, TECNICO, AUXILIAR, ATLETA, VISITANTE
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).fenixDao()

    val athletes: StateFlow<List<AthleteEntity>> = dao.getAllAthletes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matches: StateFlow<List<MatchEntity>> = dao.getAllMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchEvents: StateFlow<List<MatchEventEntity>> = dao.getAllMatchEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsList: StateFlow<List<NewsEntity>> = dao.getAllNews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val museumItems: StateFlow<List<MuseumItemEntity>> = dao.getAllMuseumItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val seasons: StateFlow<List<SeasonEntity>> = dao.getAllSeasons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentUserRole = MutableStateFlow(UserRole.PRESIDENTE)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _currentSeason = MutableStateFlow("2026")
    val currentSeason: StateFlow<String> = _currentSeason.asStateFlow()

    fun setUserRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun setSeason(season: String) {
        _currentSeason.value = season
    }

    // Athlete operations
    fun addAthlete(athlete: AthleteEntity) {
        viewModelScope.launch {
            dao.insertAthlete(athlete)
        }
    }

    fun updateAthlete(athlete: AthleteEntity) {
        viewModelScope.launch {
            dao.updateAthlete(athlete)
        }
    }

    fun deleteAthlete(athlete: AthleteEntity) {
        viewModelScope.launch {
            dao.deleteAthlete(athlete)
        }
    }

    // Match operations
    fun addMatch(match: MatchEntity) {
        viewModelScope.launch {
            dao.insertMatch(match)
        }
    }

    fun updateMatch(match: MatchEntity) {
        viewModelScope.launch {
            dao.updateMatch(match)
        }
    }

    // Match Event operations
    fun addMatchEvent(event: MatchEventEntity) {
        viewModelScope.launch {
            dao.insertMatchEvent(event)
        }
    }

    fun deleteMatchEvent(event: MatchEventEntity) {
        viewModelScope.launch {
            dao.deleteMatchEvent(event)
        }
    }

    // News operations
    fun addNews(news: NewsEntity) {
        viewModelScope.launch {
            dao.insertNews(news)
        }
    }

    // Museum operations
    fun addMuseumItem(item: MuseumItemEntity) {
        viewModelScope.launch {
            dao.insertMuseumItem(item)
        }
    }
}
