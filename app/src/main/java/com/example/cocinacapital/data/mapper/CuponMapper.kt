package com.example.cocinacapital.data.mapper

import com.example.cocinacapital.R
import com.example.cocinacapital.data.api.CuponDto
import com.example.cocinacapital.data.room.LocalEntity
import kotlin.math.abs

object CuponMapper {

    private val fotosAsiatica = listOf(
        "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=800&q=80",
        "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800&q=80",
        "https://images.unsplash.com/photo-1553621042-f6e147245754?w=800&q=80",
        "https://images.unsplash.com/photo-1617196034183-421b4917c92d?w=800&q=80"
    )

    private val fotosBurger = listOf(
        "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800&q=80",
        "https://images.unsplash.com/photo-1550547660-d9450f859349?w=800&q=80",
        "https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=800&q=80",
        "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=800&q=80"
    )

    private val fotosChilena = listOf(
        "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800&q=80",
        "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800&q=80",
        "https://images.unsplash.com/photo-1529042410759-befb1204b468?w=800&q=80"
    )

    private val fotosItaliana = listOf(
        "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=800&q=80",
        "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=800&q=80",
        "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80"
    )

    private val fotosCarnes = listOf(
        "https://images.unsplash.com/photo-1544025162-d76694265947?w=800&q=80",
        "https://images.unsplash.com/photo-1558030006-450675393462?w=800&q=80",
        "https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=800&q=80"
    )

    private val fotosSaludable = listOf(
        "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800&q=80",
        "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=800&q=80",
        "https://images.unsplash.com/photo-1490645935967-10de6ba17061?w=800&q=80"
    )

    private val fotosDefault = listOf(
        "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800&q=80",
        "https://images.unsplash.com/photo-1504754524776-8f4f37790ca0?w=800&q=80",
        "https://images.unsplash.com/photo-1476224203421-9ac39bcb3327?w=800&q=80"
    )

    fun obtenerUrlFotoComida(especialidad: String, tituloPromo: String = "", seed: Int = 0): String {
        val p = "$especialidad $tituloPromo".lowercase()
        val s = abs(if (seed != 0) seed else p.hashCode())
        return when {
            p.contains("asiática") || p.contains("asiatica") || p.contains("sushi") || p.contains("ramen") || p.contains("roll") || p.contains("nikkei") || p.contains("poke") || p.contains("gyoza") ->
                fotosAsiatica[s % fotosAsiatica.size]
            p.contains("churrasco") || p.contains("sánguche") || p.contains("sanguche") || p.contains("burger") || p.contains("hamburguesa") || p.contains("completo") || p.contains("wrap") || p.contains("sandwich") ->
                fotosBurger[s % fotosBurger.size]
            p.contains("pastel de choclo") || p.contains("cazuela") || p.contains("empanada") || p.contains("chilena") ->
                fotosChilena[s % fotosChilena.size]
            p.contains("italiana") || p.contains("pasta") || p.contains("pizza") || p.contains("lasaña") || p.contains("lasana") || p.contains("fetuccini") || p.contains("sorrentinos") ->
                fotosItaliana[s % fotosItaliana.size]
            p.contains("carnes") || p.contains("parrilla") || p.contains("asado") || p.contains("lomo") || p.contains("bife") ->
                fotosCarnes[s % fotosCarnes.size]
            p.contains("saludable") || p.contains("ensalada") || p.contains("bowl") || p.contains("menú") || p.contains("menu") ->
                fotosSaludable[s % fotosSaludable.size]
            else ->
                fotosDefault[s % fotosDefault.size]
        }
    }

    fun obtenerImagenLocal(imagenNombre: String, especialidad: String): Int {
        val p = "$imagenNombre $especialidad".lowercase()
        return when {
            p.contains("empanada") -> R.drawable.ic_empanadas
            p.contains("marisco") || p.contains("pescado") || p.contains("ceviche") || p.contains("reineta") || p.contains("congrio") || p.contains("paila") || p.contains("macha") || p.contains("chupe") || p.contains("jardín") || p.contains("jardin") -> R.drawable.ic_mariscos
            p.contains("sushi") || p.contains("nikkei") || p.contains("roll") || p.contains("ramen") || p.contains("poke") || p.contains("gyoza") -> R.drawable.ic_sushi
            p.contains("burger") || p.contains("hamburguesa") || p.contains("sandwich") || p.contains("sándwich") || p.contains("parrilla") || p.contains("carne") || p.contains("bife") || p.contains("lomo") || p.contains("chorrillana") || p.contains("chacarero") || p.contains("taco") || p.contains("burrito") || p.contains("wrap") -> R.drawable.ic_burger
            p.contains("pizza") || p.contains("pasta") || p.contains("lasaña") || p.contains("lasana") || p.contains("fetuccini") || p.contains("sorrentinos") || p.contains("italiana") -> R.drawable.ic_pizza
            p.contains("café") || p.contains("cafe") || p.contains("postre") || p.contains("torta") || p.contains("waffle") || p.contains("kuchen") || p.contains("cheesecake") || p.contains("tiramis") || p.contains("brunch") || p.contains("desayuno") || p.contains("medialuna") || p.contains("tostada") -> R.drawable.ic_cafe
            else -> R.drawable.ic_comida_default
        }
    }

    fun obtenerDrawableResId(plato: String): Int {
        return obtenerImagenLocal("", plato)
    }

    fun toLocalEntity(dto: CuponDto, distanciaKm: Double = 0.0): LocalEntity {
        val seedVal = dto.id.toIntOrNull() ?: dto.nombreLocal.hashCode()
        val url = obtenerUrlFotoComida(dto.plato, dto.nombreLocal, seedVal)
        return LocalEntity(
            id = dto.id.toIntOrNull() ?: 0,
            nombre = dto.nombreLocal,
            especialidad = dto.plato,
            direccion = dto.direccion,
            distanciaKm = distanciaKm,
            valorConsumo = dto.precioOriginal,
            valorConTicket = dto.precioCupon,
            calificacion = 4.8,
            resenas = 120,
            imagenUrl = url,
            ranking = "${dto.descuento}% OFF",
            horarioLimite = "Hasta 22:00 hrs",
            beneficioExtra = "Descuento del ${dto.descuento}% en ${dto.plato}",
            lat = dto.latitud,
            lon = dto.longitud,
            drawableResId = obtenerImagenLocal(dto.nombreLocal, dto.plato),
            comuna = dto.comuna
        )
    }
}