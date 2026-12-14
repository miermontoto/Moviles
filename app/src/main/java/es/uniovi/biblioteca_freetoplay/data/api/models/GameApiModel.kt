package es.uniovi.biblioteca_freetoplay.data.api.models

import com.google.gson.annotations.SerializedName

/** Molde para leer el JSON de la API. Usa SerializedName para adaptar los nombres con guiones bajos a Kotlin. */
data class GameApiModel(
    val id: Int,
    val title: String,
    val thumbnail: String,
    @SerializedName("short_description") val shortDescription: String,
    @SerializedName("game_url") val gameUrl: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    @SerializedName("release_date") val releaseDate: String,
    
    val description: String? = null,
    @SerializedName("minimum_system_requirements") val minimumSystemRequirements: RequirementsApiModel? = null,
    val screenshots: List<ScreenshotApiModel>? = null
)

/** Molde para leer los requisitos técnicos. */
data class RequirementsApiModel(
    val os: String?, val processor: String?, val memory: String?, 
    val graphics: String?, val storage: String?
)

/** Molde para leer las imágenes del juego. */
data class ScreenshotApiModel(
    val id: Int, val image: String
)
