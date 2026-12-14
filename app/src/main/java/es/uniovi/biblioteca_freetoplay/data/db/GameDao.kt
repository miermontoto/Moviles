package es.uniovi.biblioteca_freetoplay.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import es.uniovi.biblioteca_freetoplay.data.db.entities.GameEntity
import es.uniovi.biblioteca_freetoplay.domain.models.Requirements
import kotlinx.coroutines.flow.Flow

/**
 * DAO para la tabla de juegos.
 * Usa Flow para avisar a la UI en cuanto hay cambios en la base de datos local.
 */
@Dao
interface GameDao {

    /** Busca por título directamente en SQL. */
    @Query("SELECT * FROM games WHERE title LIKE '%' || :searchQuery || '%'")
    fun searchGames(searchQuery: String): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :gameId LIMIT 1")
    fun getGame(gameId: Int): Flow<GameEntity?>

    @Query("SELECT * FROM games WHERE isWishlisted = 1")
    fun getWishlist(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games")
    suspend fun getAllGames(): List<GameEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>): List<Long>
    
    @Query("UPDATE games SET description = :desc, screenshots = :screenshots, requirements = :reqs, hasFullDetails = 1 WHERE id = :gameId")
    suspend fun updateDetails(gameId: Int, desc: String?, screenshots: List<String>?, reqs: Requirements?): Int

    @Query("UPDATE games SET isWishlisted = :isWishlisted WHERE id = :gameId")
    suspend fun setWishlistStatus(gameId: Int, isWishlisted: Boolean): Int
    
    @Query("UPDATE games SET userRating = :rating, userNotes = :notes WHERE id = :gameId")
    suspend fun updateDiary(gameId: Int, rating: Float, notes: String): Int
    
    @Query("DELETE FROM games")
    suspend fun deleteAllGames(): Int
}
