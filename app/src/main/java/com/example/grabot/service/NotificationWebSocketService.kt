package com.example.grabot.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.grabot.R
import com.example.grabot.api.RetrofitInstance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

class NotificationWebSocketService : Service() {

    private val channelId = "service_channel"
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var webSocket: WebSocket? = null

    companion object {
        @Volatile
        var isServiceRunning = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Log.d("NotificationWebSocketService", "onStartCommand called")

        createNotificationChannels()

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("App Service")
            .setContentText("Listening for updates...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)

        connectWebSocket()

        return START_STICKY
    }

    private fun connectWebSocket() {

        Log.d("NotificationWebSocketService", "connectWebSocket called")

        val request = Request.Builder()
            .url("wss://128.199.120.76/ws/notifications")
            .build()

        webSocket = RetrofitInstance
            .getOkHttpClient()
            .newWebSocket(request, object : WebSocketListener() {

                override fun onOpen(webSocket: WebSocket, response: Response) {
                    updateForeground("Connected to server")
                    Log.d("NotificationWebSocketService", "WebSocket connected")
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    Log.d("NotificationWebSocketService", "New message received")
                    handleIncomingMessage(text)
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: Response?
                ) {
                    updateForeground("Disconnected, retrying...")
                    Log.d("NotificationWebSocketService", "WebSocket connection failed")
                    retryConnection()
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    updateForeground("Connection closed")
                    Log.d("NotificationWebSocketService", "WebSocket connection closed")
                    retryConnection()
                }
            })
    }

    private fun handleIncomingMessage(text: String) {
        try {
            val json = JSONObject(text)
            val title = json.optString("type", "New Update")
            val message = json.optString("payload", "You have a new notification")

            sendUserAlert(title, message)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun retryConnection() {
        Log.d("NotificationWebSocketService", "Retrying WebSocket connection...")
        serviceScope.launch {
            delay(5_000)
            connectWebSocket()
        }
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        // Foreground service channel (silent)
        val serviceChannel = NotificationChannel(
            "service_channel",
            "Background Service",
            NotificationManager.IMPORTANCE_LOW
        )

        // Alert channel (heads-up)
        val alertChannel = NotificationChannel(
            "alert_channel",
            "Important Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableVibration(true)
            enableLights(true)
        }

        manager.createNotificationChannel(serviceChannel)
        manager.createNotificationChannel(alertChannel)
    }


    private fun sendUserAlert(title: String, message: String) {
        val manager = getSystemService(NotificationManager::class.java)

        val alert = NotificationCompat.Builder(this, "alert_channel")
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), alert)
    }

    private fun updateForeground(text: String) {
        val manager = getSystemService(NotificationManager::class.java)

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("App Service")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        manager.notify(1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        webSocket?.close(1000, "Service destroyed")
        serviceScope.cancel()

        sendBroadcast(Intent(this, BootReceiver::class.java))
    }
}