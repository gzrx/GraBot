package com.example.grabot.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.grabot.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PollingService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private val channelId = "PollingChannel"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        // 1. Create the persistent notification required for Foreground Services
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("App Service")
            .setContentText("Checking for updates...")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your icon
            .build()

        // 2. Start Foreground immediately (ID must not be 0)
        startForeground(1, notification)

        // 3. Start your polling logic
        startPolling()

        // START_STICKY tells OS to recreate the service if it gets killed
        return START_STICKY
    }

    private fun startPolling() {
        serviceScope.launch {
            while (isActive) {
                try {
                    // SERVER POLLING LOGIC HERE

                    sendUserAlert("New Data Found!", "Tap to view details.")
                    delay(10_000)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }


    private fun sendUserAlert(title: String, message: String) {
        val manager = getSystemService(NotificationManager::class.java)
        val alert = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(2, alert)
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            channelId,
            "Background Polling Service",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()

        val broadcastIntent = Intent(this, BootReceiver::class.java)
        sendBroadcast(broadcastIntent)
    }
}