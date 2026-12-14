package es.uniovi.biblioteca_freetoplay.di

import android.content.Context
import android.content.SharedPreferences
import es.uniovi.biblioteca_freetoplay.data.api.FreeToGameApi
import es.uniovi.biblioteca_freetoplay.data.db.GameDatabase
import es.uniovi.biblioteca_freetoplay.data.repository.GameRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** 
 * Contenedor de dependencias. Crea de forma perezosa la base de datos, la API y el repositorio
 * para que solo haya una instancia de cada cosa en toda la app. 
 */
class AppContainer(private val context: Context) {
    
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.freetogame.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    private val freeToGameApi: FreeToGameApi by lazy {
        retrofit.create(FreeToGameApi::class.java)
    }

    private val database: GameDatabase by lazy {
        GameDatabase.getDatabase(context)
    }

    val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences("free2play_prefs", Context.MODE_PRIVATE)
    }

    val gameRepository: GameRepository by lazy {
        GameRepository(
            api = freeToGameApi, 
            dao = database.gameDao(), 
            prefs = sharedPreferences
        )
    }
}
