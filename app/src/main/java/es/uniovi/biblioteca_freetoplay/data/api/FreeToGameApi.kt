package es.uniovi.biblioteca_freetoplay.data.api

import es.uniovi.biblioteca_freetoplay.data.api.models.GameApiModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** API de FreeToGame. Pide el listado de juegos o el detalle de uno concreto. */
interface FreeToGameApi {

    @GET("games")
    suspend fun getGames(): Response<List<GameApiModel>>

    @GET("game")
    suspend fun getGame(@Query("id") id: Int): Response<GameApiModel>
}
