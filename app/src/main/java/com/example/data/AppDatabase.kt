package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AthleteEntity::class,
        MatchEntity::class,
        MatchEventEntity::class,
        NewsEntity::class,
        CallUpEntity::class,
        MuseumItemEntity::class,
        SeasonEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fenixDao(): FenixDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "renascenca_fenix_db"
                )
                    .addCallback(FenixDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class FenixDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.fenixDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: FenixDao) {
            // Seed Seasons
            dao.insertSeason(SeasonEntity(yearName = "2026", isCurrent = true, description = "Temporada oficial 2026"))
            dao.insertSeason(SeasonEntity(yearName = "2025", isCurrent = false, description = "Temporada histórica do acesso e título"))

            // Seed Staff & Athletes
            val staffAndAthletes = listOf(
                AthleteEntity(
                    fullName = "Diego Silva",
                    sportsName = "Diego",
                    shirtNumber = 10,
                    birthDate = "15/03/1985",
                    position = "Meia-campista",
                    dominantFoot = "Destro",
                    height = "1.78m",
                    weight = "76kg",
                    phone = "(11) 98888-1111",
                    emergencyContact = "Ana Silva (Esposa)",
                    joinDate = "10/01/2022",
                    status = "Ativo",
                    role = "PRESIDENTE"
                ),
                AthleteEntity(
                    fullName = "Josa Oliveira",
                    sportsName = "Josa",
                    shirtNumber = 1,
                    birthDate = "22/07/1980",
                    position = "Goleiro",
                    dominantFoot = "Destro",
                    height = "1.85m",
                    weight = "82kg",
                    phone = "(11) 97777-2222",
                    emergencyContact = "Carla Oliveira",
                    joinDate = "10/01/2022",
                    status = "Ativo",
                    role = "TECNICO"
                ),
                AthleteEntity(
                    fullName = "Ricardo Santos",
                    sportsName = "Ricardo",
                    shirtNumber = 5,
                    birthDate = "05/11/1982",
                    position = "Volante",
                    dominantFoot = "Destro",
                    height = "1.80m",
                    weight = "78kg",
                    phone = "(11) 96666-3333",
                    emergencyContact = "Mariana Santos",
                    joinDate = "10/01/2022",
                    status = "Ativo",
                    role = "PRESIDENTE"
                ),
                AthleteEntity(
                    fullName = "Marcos Vinicius",
                    sportsName = "Marquinhos",
                    shirtNumber = 7,
                    birthDate = "12/04",
                    position = "Ponta",
                    dominantFoot = "Destro",
                    height = "1.75m",
                    weight = "70kg",
                    phone = "(11) 95555-4444",
                    emergencyContact = "Mãe",
                    joinDate = "15/02/2023",
                    status = "Ativo",
                    role = "ATLETA"
                ),
                AthleteEntity(
                    fullName = "Lucas Fênix",
                    sportsName = "Fênix Jr",
                    shirtNumber = 9,
                    birthDate = "20/09",
                    position = "Centroavante",
                    dominantFoot = "Ambidestro",
                    height = "1.82m",
                    weight = "79kg",
                    phone = "(11) 94444-5555",
                    emergencyContact = "Pai",
                    joinDate = "20/02/2023",
                    status = "Ativo",
                    role = "ATLETA"
                ),
                AthleteEntity(
                    fullName = "Gabriel Souza",
                    sportsName = "Gabi",
                    shirtNumber = 8,
                    birthDate = "03/06",
                    position = "Meia-atacante",
                    dominantFoot = "Canhoto",
                    height = "1.74m",
                    weight = "68kg",
                    phone = "(11) 93333-6666",
                    emergencyContact = "Irmã",
                    joinDate = "10/03/2024",
                    status = "Ativo",
                    role = "ATLETA"
                ),
                AthleteEntity(
                    fullName = "Rafael Costa",
                    sportsName = "Rafa",
                    shirtNumber = 4,
                    birthDate = "18/12",
                    position = "Zagueiro",
                    dominantFoot = "Destro",
                    height = "1.88m",
                    weight = "85kg",
                    phone = "(11) 92222-7777",
                    emergencyContact = "Esposa",
                    joinDate = "10/01/2022",
                    status = "Ativo",
                    role = "ATLETA"
                ),
                AthleteEntity(
                    fullName = "Bruno Mendes",
                    sportsName = "Bruninho",
                    shirtNumber = 2,
                    birthDate = "25/08",
                    position = "Lateral-direito",
                    dominantFoot = "Destro",
                    height = "1.72m",
                    weight = "69kg",
                    phone = "(11) 91111-8888",
                    emergencyContact = "Mãe",
                    joinDate = "05/04/2024",
                    status = "Ativo",
                    role = "ATLETA"
                ),
                AthleteEntity(
                    fullName = "Thiago Lima",
                    sportsName = "Thiaguinho",
                    shirtNumber = 6,
                    birthDate = "14/02",
                    position = "Lateral-esquerdo",
                    dominantFoot = "Canhoto",
                    height = "1.73m",
                    weight = "71kg",
                    phone = "(11) 90000-9999",
                    emergencyContact = "Pai",
                    joinDate = "12/04/2024",
                    status = "Ativo",
                    role = "ATLETA"
                )
            )

            for (a in staffAndAthletes) {
                dao.insertAthlete(a)
            }

            // Seed Matches
            val m1Id = dao.insertMatch(
                MatchEntity(
                    opponent = "Real Fênix FC",
                    date = "20/05/2026",
                    time = "15:30",
                    location = "Campo Municipal",
                    stadium = "Arena Fênix",
                    championship = "Copa Amigos 2026",
                    matchType = "Campeonato",
                    isHome = true,
                    homeGoals = 3,
                    awayGoals = 1,
                    isFinished = true,
                    notes = "Grande atuação coletiva com hat-trick do Fênix Jr."
                )
            )

            val m2Id = dao.insertMatch(
                MatchEntity(
                    opponent = "Esporte Clube Alvorada",
                    date = "12/05/2026",
                    time = "16:00",
                    location = "Estádio Alvorada",
                    stadium = "Estádio Municipal",
                    championship = "Copa Amigos 2026",
                    matchType = "Campeonato",
                    isHome = false,
                    homeGoals = 2,
                    awayGoals = 2,
                    isFinished = true,
                    notes = "Empate emocionante com gol no último minuto de Marquinhos."
                )
            )

            dao.insertMatch(
                MatchEntity(
                    opponent = "União Futebol Club",
                    date = "28/05/2026",
                    time = "15:00",
                    location = "Arena Fênix",
                    stadium = "Arena Principal",
                    championship = "Copa Amigos 2026",
                    matchType = "Campeonato",
                    isHome = true,
                    isFinished = false,
                    notes = "Próximo confronto decisivo pela liderança do grupo."
                )
            )

            // Seed Match Events for Match 1
            dao.insertMatchEvent(MatchEventEntity(matchId = m1Id, athleteId = 5L, athleteName = "Fênix Jr", minute = 15, eventType = "GOAL", details = "Chute forte de fora da área"))
            dao.insertMatchEvent(MatchEventEntity(matchId = m1Id, athleteId = 8L, athleteName = "Gabi", minute = 15, eventType = "ASSIST", details = "Passe em profundidade"))
            dao.insertMatchEvent(MatchEventEntity(matchId = m1Id, athleteId = 5L, athleteName = "Fênix Jr", minute = 44, eventType = "GOAL", details = "Cabeceio certeiro após cruzamento"))
            dao.insertMatchEvent(MatchEventEntity(matchId = m1Id, athleteId = 7L, athleteName = "Rafa", minute = 44, eventType = "ASSIST", details = "Cruzamento da zaga"))
            dao.insertMatchEvent(MatchEventEntity(matchId = m1Id, athleteId = 5L, athleteName = "Fênix Jr", minute = 78, eventType = "GOAL", details = "Pênalti convertido"))

            // Seed News
            dao.insertNews(
                NewsEntity(
                    title = "Renascença Fênix vence o clássico e assume a liderança!",
                    content = "Com atuação brilhante de Fênix Jr e solidez defensiva, nossa equipe bateu o Real Fênix por 3x1 na Arena Fênix.",
                    date = "21/05/2026",
                    category = "Partida"
                )
            )
            dao.insertNews(
                NewsEntity(
                    title = "Convocação Oficial para partida contra o União FC",
                    content = "O técnico Josa divulgou a lista de convocados para o confronto do próximo domingo. Concentração às 13h30.",
                    date = "25/05/2026",
                    category = "Convocação"
                )
            )
            dao.insertNews(
                NewsEntity(
                    title = "Parabéns ao nosso presidente Diego!",
                    content = "Toda a diretoria, comissão técnica e atletas desejam um feliz aniversário ao nosso querido presidente Diego!",
                    date = "15/03/2026",
                    category = "Aniversário"
                )
            )

            // Seed Museum Items
            dao.insertMuseumItem(
                MuseumItemEntity(
                    title = "Campeão da Copa Amigos 2025",
                    description = "Conquista invicta coroando a temporada histórica do Renascença Fênix Clube.",
                    year = "2025",
                    category = "Trophy"
                )
            )
            dao.insertMuseumItem(
                MuseumItemEntity(
                    title = "Fundação do Clube",
                    description = "O início da paixão pelo Futebol & Amigos reunindo diretoria e fundadores.",
                    year = "2022",
                    category = "Milestone"
                )
            )
        }
    }
}
