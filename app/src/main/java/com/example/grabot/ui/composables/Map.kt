package com.example.grabot.ui.composables

import android.util.Log
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.grabot.R
import com.example.grabot.model.Location
import com.example.grabot.model.RealTimeLocation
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
fun OsmMapView(fromLocation: Location? = null, toLocation: Location? = null, driverLocation: RealTimeLocation? = null) {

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

            mapView.overlays.removeAll { it is Marker }

            fun addMarker(latitude: Double, longitude: Double, title: String, isPerson: Boolean = false, isCar: Boolean = false) {
                val marker = Marker(mapView).apply {
                    position = GeoPoint(latitude, longitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    this.title = title
                    if (isPerson)
                        icon = ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.red_person
                        )
                    if (isCar)
                        icon = ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.front_car__1_
                        )
                }
                mapView.overlays.add(marker)
            }

            fromLocation?.let { addMarker(it.latitude, it.longitude, "From", true) }
            toLocation?.let { addMarker(it.latitude, it.longitude, "To") }
            driverLocation?.let { addMarker(it.latitude, it.longitude, "Driver", isCar = true)}
            Log.d("map", "fromLocation: $fromLocation, toLocation: $toLocation driverLocation: $driverLocation")


            when {
                fromLocation != null && toLocation != null -> {
                    val midLat = (fromLocation.latitude + toLocation.latitude) / 2
                    val midLon = (fromLocation.longitude + toLocation.longitude) / 2
                    controller.setCenter(GeoPoint(midLat, midLon))

                    val dLat = abs(fromLocation.latitude - toLocation.latitude)
                    val dLon = abs(fromLocation.longitude - toLocation.longitude)
                    val h = kotlin.math.sqrt(dLat * dLat + dLon * dLon)
                    val z = 10 - log2(h) - 1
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

            mapView.invalidate()
        }
    )
}