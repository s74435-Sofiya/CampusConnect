
package com.example.campusconnect.partE

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.campusconnect.databinding.ActivityNotificationBinding
import com.google.android.material.snackbar.Snackbar

class NotificationActivity : AppCompatActivity() {

    companion object {
        const val CH_UPDATES = "updates"
        const val CH_URGENT = "urgent"
    }

    private lateinit var binding: ActivityNotificationBinding

    private var pendingChannel = CH_UPDATES
    private var nextId = 1

    // Request notification permission on Android 13+
    private val askPost =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                send(pendingChannel)
            } else {

                Snackbar.make(
                    binding.root,
                    "Notifications are off for this app.",
                    Snackbar.LENGTH_LONG
                )
                    .setAction("Settings") {
                        openNotificationSettings()
                    }
                    .show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Create notification channels
        createChannels()

        binding.btnDefault.setOnClickListener {
            notifyOn(CH_UPDATES)
        }

        binding.btnUrgent.setOnClickListener {
            notifyOn(CH_URGENT)
        }
    }

    // Part 1: Create notification channels
    private fun createChannels() {

        val manager =
            getSystemService(NotificationManager::class.java)

        val updatesChannel = NotificationChannel(
            CH_UPDATES,
            "Course updates",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Lab and class announcements"
        }

        val urgentChannel = NotificationChannel(
            CH_URGENT,
            "Urgent alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Exam and deadline changes"
        }

        manager.createNotificationChannel(updatesChannel)
        manager.createNotificationChannel(urgentChannel)
    }

    // Part 2: Check Android 13 notification permission
    private fun notifyOn(channelId: String) {

        pendingChannel = channelId

        val needsPermission =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {

            askPost.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {
            send(channelId)
        }
    }

    // Part 3: Build and send notification
    private fun send(channelId: String) {

        val open = Intent(
            this,
            NotificationTargetActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            putExtra(
                NotificationTargetActivity.EXTRA_MSG,
                "Opened from channel: $channelId"
            )
        }

        val pending = PendingIntent.getActivity(
            this,
            nextId,
            open,
            PendingIntent.FLAG_IMMUTABLE or
                    PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification =
            NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("CampusConnect")
                .setContentText("Lab 5 is open. Tap to continue.")
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(this)
            .notify(nextId++, notification)
    }

    // Open app notification settings
    private fun openNotificationSettings() {

        val intent = Intent(
            Settings.ACTION_APP_NOTIFICATION_SETTINGS
        ).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }

        startActivity(intent)
    }
}