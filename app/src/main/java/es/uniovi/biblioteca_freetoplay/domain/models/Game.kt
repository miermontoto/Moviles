package es.uniovi.biblioteca_freetoplay.domain.models

/** Requisitos mínimos de PC para jugar. */
data class Requirements(
    val os: String?, val processor: String?, val memory: String?, 
    val graphics: String?, val storage: String?
)

/** Juego de la biblioteca. Modelo limpio, separado de la base de datos y de la red. */
data class Game(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val shortDescription: String,
    val genre: String,
    val platform: String,
    val developer: String,
    val publisher: String,
    val releaseDate: String,
    val gameUrl: String,
    val description: String?,
    val screenshots: List<String>?,
    val requirements: Requirements?,
    val isWishlisted: Boolean,
    val userRating: Float,
    val userNotes: String
)
