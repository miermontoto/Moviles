package es.uniovi.biblioteca_freetoplay.data.repository

import android.content.SharedPreferences
import android.util.Log
import es.uniovi.biblioteca_freetoplay.data.api.FreeToGameApi
import es.uniovi.biblioteca_freetoplay.data.api.models.GameApiModel
import es.uniovi.biblioteca_freetoplay.data.db.GameDao
import es.uniovi.biblioteca_freetoplay.data.db.entities.GameEntity
import es.uniovi.biblioteca_freetoplay.domain.models.Game
import es.uniovi.biblioteca_freetoplay.domain.models.Requirements
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio de juegos. La UI siempre lee de la base de datos (Single Source of Truth).
 * Solo se llama a la API de red si la caché tiene más de 24 horas.
 */
class GameRepository(
    private val api: FreeToGameApi,
    private val dao: GameDao,
    private val prefs: SharedPreferences
) {
    companion object {
        private const val LAST_SYNC_KEY = "last_sync_timestamp"
        private const val SYNC_INTERVAL_MS = 24 * 60 * 60 * 1000L
    }

    /** Obtiene los juegos de la BD. El filtro de texto se hace en SQL. */
    fun getGames(searchQuery: String = ""): Flow<List<Game>> {
        return dao.searchGames(searchQuery).map { entities -> 
            entities.map { it.toDomain() } 
        }
    }

    /** 
     * Descarga el catálogo de la API y lo guarda en Room. 
     * Solo se ejecuta si pasaron 24h desde la última vez (o si se fuerza). 
     */
    suspend fun syncCatalog(forceSync: Boolean = false) {
        val currentTime = System.currentTimeMillis()
        val lastSync = prefs.getLong(LAST_SYNC_KEY, 0L)

        if (!forceSync && (currentTime - lastSync) < SYNC_INTERVAL_MS) {
            Log.d("GameRepository", "Caché válida. Saltando bajada de internet.")
            return
        }

        try {
            val response = api.getGames()
            if (response.isSuccessful) {
                response.body()?.let { apiModels ->
                    val remoteEntities = apiModels.map { it.toEntity() }
                    
                    val localGamesMap = dao.getAllGames().associateBy { it.id }
                    
                    val mergedEntities = remoteEntities.map { remote ->
                        val local = localGamesMap[remote.id]
                        if (local != null) {
                            remote.copy(
                                description = local.description,
                                screenshots = local.screenshots,
                                requirements = local.requirements,
                                hasFullDetails = local.hasFullDetails,
                                isWishlisted = local.isWishlisted,
                                userRating = local.userRating,
                                userNotes = local.userNotes
                            )
                        } else {
                            remote
                        }
                    }
                    
                    dao.insertGames(mergedEntities)
                    
                    prefs.edit().putLong(LAST_SYNC_KEY, currentTime).apply()
                    Log.d("GameRepository", "Catálogo bajado y guardado con éxito.")
                }
            }
        } catch (e: Exception) {
            Log.e("GameRepository", "Fallo al bajar el catálogo: \${e.message}")
        }
    }

    /** Obtiene los datos de un juego reactivamente desde Room. */
    fun getGame(gameId: Int): Flow<Game?> {
        return dao.getGame(gameId).map { it?.toDomain() }
    }

    /** Baja de internet la info extra de un juego (imágenes, requisitos) y la guarda en BD. */
    suspend fun syncGameDetails(gameId: Int) {
        try {
            val response = api.getGame(gameId)
            if (response.isSuccessful) {
                response.body()?.let { m ->
                    val reqs = m.minimumSystemRequirements?.let { 
                        Requirements(it.os, it.processor, it.memory, it.graphics, it.storage) 
                    }
                    val screens = m.screenshots?.map { it.image }
                    
                    dao.updateDetails(
                        gameId = m.id, 
                        desc = m.description, 
                        screenshots = screens, 
                        reqs = reqs
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("GameRepository", "Fallo al bajar los detalles: \${e.message}")
        }
    }

    /** Saca de la BD los juegos guardados como favoritos. */
    fun getWishlist(): Flow<List<Game>> {
        return dao.getWishlist().map { entities -> 
            entities.map { it.toDomain() } 
        }
    }

    /** Marca o desmarca un juego como favorito en la BD. */
    suspend fun setWishlistStatus(gameId: Int, isWishlisted: Boolean) {
        dao.setWishlistStatus(gameId, isWishlisted)
    }

    /** Guarda la valoración y notas del usuario en la BD. */
    suspend fun saveDiaryEntry(gameId: Int, rating: Float, notes: String) {
        dao.updateDiary(gameId, rating, notes)
    }

    /** Pasa los datos de la red al formato de nuestra base de datos. */
    private fun GameApiModel.toEntity() = GameEntity(
        id = id,
        title = title,
        thumbnail = thumbnail,
        shortDescription = shortDescription,
        gameUrl = gameUrl,
        genre = genre,
        platform = platform,
        publisher = publisher,
        developer = developer,
        releaseDate = releaseDate
    )

    /** Pasa los datos de la base de datos al formato de nuestra app. */
    private fun GameEntity.toDomain() = Game(
        id = id,
        title = title,
        thumbnail = thumbnail,
        shortDescription = shortDescription,
        genre = genre,
        platform = platform,
        developer = developer,
        publisher = publisher,
        releaseDate = releaseDate,
        gameUrl = gameUrl,
        description = description,
        screenshots = screenshots,
        requirements = requirements,
        isWishlisted = isWishlisted,
        userRating = userRating,
        userNotes = userNotes
    )
}
