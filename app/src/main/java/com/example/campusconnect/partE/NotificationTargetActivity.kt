
package com.example.campusconnect.partE

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.databinding.ActivityNotificationTargetBinding

class NotificationTargetActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MSG = "extra_msg"
    }

    private lateinit var binding: ActivityNotificationTargetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNotificationTargetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read message passed through the notification
        val message = intent.getStringExtra(EXTRA_MSG)

        binding.tvMessage.text =
            message ?: "No notification message"

        // Close this screen
        binding.btnDone.setOnClickListener {
            finish()
        }
    }
}