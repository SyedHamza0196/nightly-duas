package com.bob.duas

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.ZoneId

object Scheduler {

    private fun alarmIntent(c: Context): PendingIntent = PendingIntent.getBroadcast(
        c, 1, Intent(c, AlarmReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun showIntent(c: Context): PendingIntent = PendingIntent.getActivity(
        c, 2, Intent(c, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    /** Sets one alarm for the next night (of the 7) that is not yet complete. */
    fun scheduleNext(c: Context) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = alarmIntent(c)
        am.cancel(pi)
        val now = System.currentTimeMillis()
        for (night in 0 until Store.NIGHTS) {
            if (Store.complete(c, night)) continue
            val at = LocalDate.ofEpochDay(Store.START + night)
                .atTime(Store.hour(c), Store.minute(c))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            if (at > now) {
                // setAlarmClock needs no special permission and fires even in Doze.
                try {
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showIntent(c)), pi)
                } catch (e: SecurityException) {
                    // Permission missing: never crash the app because of it.
                }
                return
            }
        }
    }
}
