package com.example.grabot.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import kotlinx.coroutines.*
import java.util.Timer
import java.util.TimerTask

class LocationTrackingService : Service() {

    private val TAG = "LocationTrackingService"

    private lateinit var locationManager: LocationManager
    private lateinit var locationListener: LocationListener
    private var activeBookingIds = listOf<String>()

    private val bookingSyncTimer = Timer()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: Service starting.")
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, "location_tracking_channel")
            .setContentTitle("GraBot Driver Mode")
            .setContentText("You are online and sharing your location.")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build()

        startForeground(99, notification)

        startTimers()
        startLocationUpdates()
        isServiceRunning = true
        Log.d(TAG, "onStartCommand: Service started and running.")

        return START_STICKY
    }

    private fun startTimers() {
        Log.d(TAG, "startTimers: Initializing booking sync timer.")
        bookingSyncTimer.schedule(object : TimerTask() {
            override fun run() {
                fetchActiveBookings()
            }
        }, 0, 15000) // Fetch every 60 seconds // TODO: Fix delay
    }

    private fun fetchActiveBookings() {
        Log.d(TAG, "fetchActiveBookings: Fetching active bookings...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitInstance.grabotApi.getAcceptedBooking()
                if (response.isSuccessful) {
                    activeBookingIds = response.body()?.filter { it.status == "ACCEPTED" || it.status == "IN_TRANSIT" }?.map { it.bookId } ?: emptyList()
                    Log.d(TAG, "fetchActiveBookings: Found ${activeBookingIds.size} active bookings. IDs: $activeBookingIds")
                } else if (response.code() == 401 || response.code() == 403) {
                    Log.w(TAG, "fetchActiveBookings: Authentication error. Logging out.")
                    GlobalVM.authViewModel.logout()
                    stopSelf()
                } else {
                    Log.e(TAG, "fetchActiveBookings: Failed to fetch bookings. Code: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "fetchActiveBookings: Exception while fetching active bookings.", e)
            }
        }
    }

    private fun startLocationUpdates() {
        Log.d(TAG, "startLocationUpdates: Starting location updates.")
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        locationListener = LocationListener { location ->
            Log.d(TAG, "onLocationChanged: New location received: Lat=${location.latitude}, Lon=${location.longitude}")
            if (activeBookingIds.isNotEmpty()) {
                broadcastLocation(location)
            } else {
                Log.d(TAG, "onLocationChanged: No active bookings, skipping broadcast.")
            }
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "startLocationUpdates: Location permission not granted. Cannot request updates.")
            return
        }
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 5f, locationListener) // Update every 15s or 5 meters
        Log.d(TAG, "startLocationUpdates: Location updates requested.")
    }

    private fun broadcastLocation(location: Location) {
        val locationBody = mapOf(
            "latitude" to location.latitude,
            "longitude" to location.longitude
        )
        Log.d(TAG, "broadcastLocation: Broadcasting location to ${activeBookingIds.size} booking(s).")
        activeBookingIds.forEach { bookingId ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d(TAG, "broadcastLocation: Updating location for booking ID: $bookingId")
                    val response = RetrofitInstance.grabotApi.updateLiveLocation(bookingId, locationBody)
                    if (response.isSuccessful) {
                        Log.d(TAG, "broadcastLocation: Successfully updated location for booking ID: $bookingId")
                    } else {
                        Log.e(TAG, "broadcastLocation: Failed to update location for booking ID: $bookingId. Code: ${response.code()}")
                        if (response.code() == 401 || response.code() == 403) {
                            Log.w(TAG, "broadcastLocation: Authentication error. Logging out.")
                            GlobalVM.authViewModel.logout()
                            stopSelf()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "broadcastLocation: Exception while updating location for booking $bookingId", e)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Service is being destroyed. Stopping timers and location updates.")
        bookingSyncTimer.cancel()
        if (::locationManager.isInitialized) {
            locationManager.removeUpdates(locationListener)
        }
        isServiceRunning = false
        Log.d(TAG, "onDestroy: Service stopped.")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "location_tracking_channel",
            "Location Tracking",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        var isServiceRunning = false
    }
}