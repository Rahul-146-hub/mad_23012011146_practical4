package com.example.practical4

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.widget.Toast

class AlarmReceiver : BroadcastReceiver() {

    // This method is called when the alarm goes off
    override fun onReceive(context: Context, intent: Intent) {
        // Show a toast message to the user
        Toast.makeText(context, "Alarm! Wake up!", Toast.LENGTH_LONG).show()

        // Play the default alarm sound
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val ringtone = RingtoneManager.getRingtone(context, alarmUri)
            ringtone.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}