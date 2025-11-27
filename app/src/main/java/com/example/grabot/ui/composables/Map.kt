package com.example.grabot.ui.composables

import android.util.Log
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.grabot.R
import com.example.grabot.model.Location
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.ScaleBarOverlay
import kotlin.math.abs
import kotlin.math.log2

val defaultLocation = Location(
    id = "UKM",
    name = "UKM",
    latitude = 2.9290, longitude = 101.7801

)
@Composable
fun OsmMapView(fromLocation: Location? = null, toLocation: Location? = null) {

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        factory = { context ->
            val mapView = MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                minZoomLevel = 4.0
                maxZoomLevel = 20.0
                controller.setZoom(18.0)

                overlays.add(ScaleBarOverlay(this))
            }
            mapView
        },
        update = { mapView ->
            val controller = mapView.controller

            // Clear old markers on every update to prevent duplicates
            mapView.overlays.removeAll { it is Marker }

            // Helper to create and add a marker
            fun addMarker(location: Location, title: String, isPerson: Boolean = false) {
                val marker = Marker(mapView).apply {
                    position = GeoPoint(location.latitude, location.longitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    this.title = title
                    if (isPerson)
                        icon = ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.red_person
                        )
                }
                mapView.overlays.add(marker)
            }

            fromLocation?.let { addMarker(it, "From", true) }
            toLocation?.let { addMarker(it, "To") }

            when {
                fromLocation != null && toLocation != null -> {
                    val midLat = (fromLocation.latitude + toLocation.latitude) / 2
                    val midLon = (fromLocation.longitude + toLocation.longitude) / 2
                    controller.setCenter(GeoPoint(midLat, midLon))

                    val dLat = abs(fromLocation.latitude - toLocation.latitude)
                    val dLon = abs(fromLocation.longitude - toLocation.longitude)
                    val h = kotlin.math.sqrt(dLat * dLat + dLon * dLon)
                    val z = 10 - log2(h)
                    Log.d("map", "z: $z")

                    controller.setZoom(z)

                }

                fromLocation != null -> {
                    controller.setCenter(GeoPoint(fromLocation.latitude, fromLocation.longitude))
                    controller.setZoom(18.0)
                }

                toLocation != null -> {
                    controller.setCenter(GeoPoint(toLocation.latitude, toLocation.longitude))
                    controller.setZoom(18.0)
                }

                else -> {
                    controller.setCenter(
                        GeoPoint(defaultLocation.latitude, defaultLocation.longitude)
                    )
                    controller.setZoom(17.0)

                }
            }

            mapView.invalidate()  // Refresh the map to show markers
        }
    )
}