package es.uniovi.biblioteca_freetoplay.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import es.uniovi.biblioteca_freetoplay.domain.models.Requirements

/** 
 * Fila de la tabla de juegos en Room. 
 * Los campos opcionales se rellenan al bajar los detalles completos del juego.
 */
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val thumbnail: String,
    val shortDescription: String,
    val gameUrl: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    val releaseDate: String,
    
    val description: String? = null,
    val screenshots: List<String>? = null,
    val requirements: Requirements? = null,
    val hasFullDetails: Boolean = false, 
    
    val isWishlisted: Boolean = false,
    
    val userRating: Float = 0f,
    val userNotes: String = ""
)
