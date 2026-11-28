package com.bob.duas

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val night = Store.today()
        if (night in 0 until Store.NIGHTS && !Store.complete(context, night)) {
            Notifier.ring(context, night)
        }
        Scheduler.scheduleNext(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Scheduler.scheduleNext(context)
        }
    }
}
