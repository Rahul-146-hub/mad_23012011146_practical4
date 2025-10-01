package com.example.practical4

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import android.os.Build
import android.provider.Settings
import java.util.*

class MainActivity : AppCompatActivity() {

    // Declare views and Alarm components at the class level
    private lateinit var btnCreateAlarm: MaterialButton
    private lateinit var btnCancelAlarm: MaterialButton
    private lateinit var cardSetAlarm: MaterialCardView
    private lateinit var tvSetAlarmTime: TextView
    private lateinit var alarmManager: AlarmManager
    private var pendingIntent: PendingIntent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize all the views from the layout
        btnCreateAlarm = findViewById(R.id.btnCreateAlarm)
        btnCancelAlarm = findViewById(R.id.btnCancelAlarm)
        cardSetAlarm = findViewById(R.id.cardSetAlarm)
        tvSetAlarmTime = findViewById(R.id.tvSetAlarmTime)

        // Initialize AlarmManager
        alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Set listener for the "Create Alarm" button
        btnCreateAlarm.setOnClickListener {
            showTimePickerDialog()
        }

        // Set listener for the "Cancel Alarm" button
        btnCancelAlarm.setOnClickListener {
            cancelAlarm()
        }
    }

    private fun showTimePickerDialog() {
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)

        // Create and show the TimePickerDialog
        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val alarmCalendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, selectedHour)
                    set(Calendar.MINUTE, selectedMinute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                // If the selected time is in the past, set it for the next day
                if (alarmCalendar.timeInMillis <= System.currentTimeMillis()) {
                    alarmCalendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                // Format the time to display (e.g., "11:47:00 PM")
                val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
                val formattedTime = sdf.format(alarmCalendar.time)

                // Update the TextView with the selected time
                tvSetAlarmTime.text = formattedTime

                // ⭐️ Make the second card visible
                cardSetAlarm.visibility = View.VISIBLE

                // Set the actual alarm
                setAlarm(alarmCalendar.timeInMillis)

                Toast.makeText(this, "Alarm set for $formattedTime", Toast.LENGTH_SHORT).show()
            },
            currentHour,
            currentMinute,
            false // Use false for 12-hour format with AM/PM
        )
        timePickerDialog.show()
    }

    private fun setAlarm(timeInMillis: Long) {
        // Create an Intent to be broadcasted when the alarm goes off
        val intent = Intent(this, AlarmReceiver::class.java)

        // Create a PendingIntent that will be delivered to the AlarmManager
        pendingIntent = PendingIntent.getBroadcast(
            this,
            0, // A unique request code
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Check if the app has permission to schedule exact alarms
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Required for Android 12 and above
            // This is the check the error message is asking for
            if (alarmManager.canScheduleExactAlarms()) {
                // Permission is granted, set the alarm
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent!!
                )
            } else {
                // Permission is not granted, request it from the user
                Intent().also {
                    it.action = Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                    startActivity(it)
                }
                Toast.makeText(this, "Please grant permission to set alarms", Toast.LENGTH_LONG).show()
            }
        } else {
            // For older Android versions, set the alarm directly
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent!!
            )
        }
    }

    private fun cancelAlarm() {
        // Create a stable, local copy of the pendingIntent
        val intentToCancel = pendingIntent

        // Now, perform the null check on the local copy
        if (intentToCancel != null) {
            alarmManager.cancel(intentToCancel) // No error here
            Toast.makeText(this, "Alarm Cancelled", Toast.LENGTH_SHORT).show()
        }

        // Hide the second card
        cardSetAlarm.visibility = View.GONE
    }
}