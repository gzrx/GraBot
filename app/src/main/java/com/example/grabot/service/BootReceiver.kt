package com.example.grabot.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.grabot.api.NotificationWebSocketService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {

            val serviceIntent = Intent(context, NotificationWebSocketService::class.java)

            context.startForegroundService(serviceIntent)
        }
    }
}