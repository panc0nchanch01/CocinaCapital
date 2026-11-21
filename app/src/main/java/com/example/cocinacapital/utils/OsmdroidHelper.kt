package com.example.cocinacapital.utils

import android.content.Context
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView

object OsmdroidHelper {

    val esriStreets = object : OnlineTileSourceBase(
        "EsriWorldStreetMap",
        0, 19, 256, "",
        arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "$baseUrl$zoom/$y/$x"
        }
    }

    fun configurarOsmdroid(context: Context) {
        val config = Configuration.getInstance()
        config.userAgentValue = "CocinaCapitalApp/1.0 (Android; DuocUC)"
        config.load(context, context.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE))
    }

    fun aplicarTileSource(mapView: MapView, context: Context) {
        configurarOsmdroid(context)
        mapView.setTileSource(esriStreets)
        mapView.tileProvider.clearTileCache()
    }
}