package com.example.bg_inventory.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

import androidx.core.app.NotificationCompat
import com.example.bg_inventory.R
import com.example.bg_inventory.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext



object NotificationHelper {

    const val CHANNEL_ID = "low_stock_channel"

    fun checkLowStock(context: Context) {

        // ✅ CREATE CHANNEL FIRST
        createChannel(context)

        CoroutineScope(Dispatchers.IO).launch {

            val lowStockItems =
                AppDatabase.getDatabase(context)
                    .productDao()
                    .getLowStockProducts()

            if (lowStockItems.isNotEmpty()) {

                withContext(Dispatchers.Main) {

                    val manager =
                        context.getSystemService(Context.NOTIFICATION_SERVICE)
                                as NotificationManager

                    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                        // ✅ SAFE SYSTEM ICON
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle("Low Stock Alert")
                        .setContentText("${lowStockItems.size} products are low in stock")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .build()

                    manager.notify(1001, notification)
                }
            }
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Low Stock Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when product stock is low"
            }

            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }
}

