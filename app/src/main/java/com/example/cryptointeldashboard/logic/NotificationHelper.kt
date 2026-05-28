package com.example.cryptointeldashboard.logic

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.cryptointeldashboard.MainActivity
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType

object NotificationHelper {
    private const val CHANNEL_ID = "trade_signals_channel"
    private const val CHANNEL_NAME = "Trade Signals"
    private const val CHANNEL_DESC = "Notifications for new trading signals and market structure shifts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showSignalNotification(context: Context, alert: Alert) {
        val title = when (alert.type) {
            AlertType.BUY_LIMIT -> "🚀 Buy Signal: ${alert.tokenSymbol}"
            AlertType.SELL_LIMIT -> "⚠️ Sell Signal: ${alert.tokenSymbol}"
            AlertType.WAIT -> "👀 Watch: ${alert.tokenSymbol}"
            AlertType.NO_SAFE_TRADE -> "❄️ Market Freeze"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(alert.reason)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "${alert.reason}\n\n" +
                (if (alert.entryPrice != null) "Entry: $${String.format("%.4f", alert.entryPrice)}\n" else "") +
                (if (alert.takeProfit != null) "TP: $${String.format("%.4f", alert.takeProfit)}\n" else "") +
                (if (alert.stopLoss != null) "SL: $${String.format("%.4f", alert.stopLoss)}" else "")
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(alert.tokenId.hashCode(), builder.build())
    }
}
