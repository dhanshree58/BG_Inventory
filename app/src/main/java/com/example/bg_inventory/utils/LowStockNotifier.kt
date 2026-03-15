package com.example.bg_inventory.utils

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.bg_inventory.R

object LowStockNotifier {

    fun show(context: Context, productName: String, quantity: Int) {

        val notification = NotificationCompat.Builder(
            context,
            NotificationHelper.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⚠️ Low Stock Alert")
            .setContentText("$productName is low (Only $quantity left)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        manager.notify(productName.hashCode(), notification)
    }
}
