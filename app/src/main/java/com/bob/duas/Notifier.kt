package com.bob.duas

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri

object Notifier {
    private const val PREFIX = "duas_alarm_"
    private const val ID = 1

    // A channel's sound cannot be changed once created, so each chosen sound gets its own channel.
    private fun channelId(c: Context): String {
        val s = Store.sound(c)
        return if (s == null) PREFIX + "default" else PREFIX + Integer.toHexString(s.hashCode())
    }

    fun soundUri(c: Context): Uri {
        val s = Store.sound(c)
        if (s != null) return Uri.parse(s)
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }

    fun soundTitle(c: Context): String {
        return try {
            RingtoneManager.getRingtone(c, soundUri(c))?.getTitle(c) ?: "Default alarm sound"
        } catch (e: Exception) {
            "Default alarm sound"
        }
    }

    fun ensureChannel(c: Context) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val id = channelId(c)
        for (ch in nm.notificationChannels) {
            if (ch.id.startsWith("duas_alarm") && ch.id != id) nm.deleteNotificationChannel(ch.id)
        }
        if (nm.getNotificationChannel(id) != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val ch = NotificationChannel(id, "Dua reminder", NotificationManager.IMPORTANCE_HIGH)
        ch.description = "Nightly alarm to recite your 6 duas"
        ch.setSound(soundUri(c), attrs)
        ch.enableVibration(true)
        ch.vibrationPattern = longArrayOf(0, 500, 300, 500, 300, 500)
        ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        nm.createNotificationChannel(ch)
    }

    fun ring(c: Context, night: Int) {
        ensureChannel(c)
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val open = PendingIntent.getActivity(
            c, 0,
            Intent(c, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(c, channelId(c))
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Time for your 6 duas")
            .setContentText("Night ${night + 1} of 7. Tap to open.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setContentIntent(open)
            .setFullScreenIntent(open, true)
            .setAutoCancel(true)
            .setTimeoutAfter(10 * 60 * 1000L)
            .build()
        // Keep repeating the sound until the notification is tapped or dismissed.
        n.flags = n.flags or Notification.FLAG_INSISTENT
        nm.notify(ID, n)
    }

    fun stop(c: Context) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(ID)
    }
}
