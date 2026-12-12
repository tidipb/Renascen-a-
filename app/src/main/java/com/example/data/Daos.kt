package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FenixDao {
    // Athletes
    @Query("SELECT * FROM athletes ORDER BY shirtNumber ASC")
    fun getAllAthletes(): Flow<List<AthleteEntity>>

    @Query("SELECT * FROM athletes WHERE id = :id")
    suspend fun getAthleteById(id: Long): AthleteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthlete(athlete: AthleteEntity): Long

    @Update
    suspend fun updateAthlete(athlete: AthleteEntity)

    @Delete
    suspend fun deleteAthlete(athlete: AthleteEntity)

    // Matches
    @Query("SELECT * FROM matches ORDER BY date DESC, time DESC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Long): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Delete
    suspend fun deleteMatch(match: MatchEntity)

    // Match Events
    @Query("SELECT * FROM match_events WHERE matchId = :matchId")
    fun getEventsForMatch(matchId: Long): Flow<List<MatchEventEntity>>

    @Query("SELECT * FROM match_events")
    fun getAllMatchEvents(): Flow<List<MatchEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchEvent(event: MatchEventEntity): Long

    @Delete
    suspend fun deleteMatchEvent(event: MatchEventEntity)

    // News
    @Query("SELECT * FROM news ORDER BY id DESC")
    fun getAllNews(): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity): Long

    @Delete
    suspend fun deleteNews(news: NewsEntity)

    // CallUps
    @Query("SELECT * FROM call_ups WHERE matchId = :matchId")
    fun getCallUpsForMatch(matchId: Long): Flow<List<CallUpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallUp(callUp: CallUpEntity): Long

    @Update
    suspend fun updateCallUp(callUp: CallUpEntity)

    @Query("DELETE FROM call_ups WHERE matchId = :matchId")
    suspend fun clearCallUpsForMatch(matchId: Long)

    // Museum
    @Query("SELECT * FROM museum_items ORDER BY year DESC")
    fun getAllMuseumItems(): Flow<List<MuseumItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMuseumItem(item: MuseumItemEntity): Long

    // Seasons
    @Query("SELECT * FROM seasons ORDER BY yearName DESC")
    fun getAllSeasons(): Flow<List<SeasonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeason(season: SeasonEntity): Long
}
