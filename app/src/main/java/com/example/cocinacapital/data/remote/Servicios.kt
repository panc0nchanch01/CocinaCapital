package com.example.cocinacapital.data.remote

import com.example.cocinacapital.BuildConfig
import com.example.cocinacapital.data.room.LocalEntity
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface CatalogoApi {
    @GET("api/locales") suspend fun listar(): List<LocalEntity>
    @POST("api/locales") suspend fun crear(@Header("Authorization") auth: String, @Body local: LocalEntity)
    @PUT("api/locales/{id}") suspend fun actualizar(@Header("Authorization") auth: String, @Path("id") id: Int, @Body local: LocalEntity)
    @DELETE("api/locales/{id}") suspend fun eliminar(@Header("Authorization") auth: String, @Path("id") id: Int)
}

data class Receta(val strMeal: String?, val strArea: String?)
data class Recetas(val meals: List<Receta>?)
interface RecetasApi {
    @GET("api/json/v1/1/random.php") suspend fun sugerir(): Recetas
}

object Servicios {
    private fun cliente(url: String) = Retrofit.Builder().baseUrl(url)
        .addConverterFactory(GsonConverterFactory.create()).build()

    val catalogo by lazy { cliente(BuildConfig.CATALOGO_URL).create(CatalogoApi::class.java) }
    val recetas by lazy { cliente("https://www.themealdb.com/").create(RecetasApi::class.java) }
}

class CartaRepository(private val api: RecetasApi) {
    suspend fun sugerencia(): String {
        val receta = api.sugerir().meals.orEmpty().firstOrNull() ?: return "Sin recetas disponibles"
        val nombre = receta.strMeal?.takeIf { it.isNotBlank() } ?: return "Sin recetas disponibles"
        return listOfNotNull(nombre, receta.strArea?.takeIf { it.isNotBlank() }).joinToString(" · ")
    }
}
