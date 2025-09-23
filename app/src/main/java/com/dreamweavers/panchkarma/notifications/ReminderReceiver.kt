package com.dreamweavers.panchkarma.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationHelper.KEY_TITLE) ?: return
        val body = intent.getStringExtra(NotificationHelper.KEY_BODY) ?: ""
        val id = intent.getIntExtra(NotificationHelper.KEY_NOTIFICATION_ID, title.hashCode())
        NotificationHelper.showNow(context, id, title, body)
    }
}


