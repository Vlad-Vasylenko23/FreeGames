package com.example.freegames

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val CHANNEL_ID = "game_reminders_channel"

    fun showGameReminder(context: Context, game: Game) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Нагадування про ігри",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Сповіщення з каталогу FreeGames"
            }
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Нагадування: ${game.title}")
            .setContentText("Жанр: ${game.genre} • ${game.platform}. Час спробувати гру!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        manager.notify(game.id, notification)
    }
}