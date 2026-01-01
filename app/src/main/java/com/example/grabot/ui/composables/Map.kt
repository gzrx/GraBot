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
fun OsmMapView(
    fromLocation: Location? = null,
    toLocation: Location? = null,
    driverLocation: RealTimeLocation? = null
) {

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

            fun addMarker(
                latitude: Double,
                longitude: Double,
                title: String,
                isPerson: Boolean = false,
                isCar: Boolean = false
            ) {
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

// 1. Add Markers
            fromLocation?.let { addMarker(it.latitude, it.longitude, "From", true) }
            toLocation?.let { addMarker(it.latitude, it.longitude, "To") }
            driverLocation?.let { addMarker(it.latitude, it.longitude, "Driver", isCar = true) }

            Log.d(
                "map",
                "Locations -> From: $fromLocation, To: $toLocation, Driver: $driverLocation"
            )

// 2. Collect all available coordinates into a list of Pairs
            val points = mutableListOf<Pair<Double, Double>>()
            fromLocation?.let { points.add(it.latitude to it.longitude) }
            toLocation?.let { points.add(it.latitude to it.longitude) }
            driverLocation?.let { points.add(it.latitude to it.longitude) }

// 3. Update Camera View based on available points
            when {
                points.isNotEmpty() -> {
                    val minLat = points.minOf { it.first }
                    val maxLat = points.maxOf { it.first }
                    val minLon = points.minOf { it.second }
                    val maxLon = points.maxOf { it.second }

                    // Calculate Center of the bounding box
                    val centerLat = (minLat + maxLat) / 2
                    val centerLon = (minLon + maxLon) / 2
                    controller.setCenter(GeoPoint(centerLat, centerLon))

                    if (points.size >= 2) {
                        // Calculate span for zoom level
                        val dLat = maxLat - minLat
                        val dLon = maxLon - minLon
                        val maxDelta = maxOf(dLat, dLon)

                        // Zoom formula: lower 'offset' (the 1.2) means more padding/zoomed out
                        val calculatedZoom = 10 - log2(maxDelta) - 1.2

                        // Apply Min/Max zoom constraints (adjust 17.0 for your preferred max zoom)
                        val finalZoom = calculatedZoom.coerceIn(5.0, 17.0)
                        controller.setZoom(finalZoom)
                        Log.d("map", "Calculated Zoom for ${points.size} points: $finalZoom")
                    } else {
                        // Only one point exists (From, To, OR Driver)
                        controller.setZoom(18.0)
                    }
                }

                else -> {
                    // No locations available, use default
                    controller.setCenter(
                        GeoPoint(
                            defaultLocation.latitude,
                            defaultLocation.longitude
                        )
                    )
                    controller.setZoom(17.0)
                }
            }

            mapView.invalidate()
        }
    )
}