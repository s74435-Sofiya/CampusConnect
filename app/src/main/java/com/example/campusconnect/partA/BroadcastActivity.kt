
package com.example.campusconnect.partA

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.campusconnect.databinding.ActivityBroadcastBinding

class BroadcastActivity : AppCompatActivity() {

    companion object {
        const val ACTION_PING =
            "com.example.campusconnect.LAB_PING"
    }

    private lateinit var binding: ActivityBroadcastBinding

    private var pingCount = 0

    // System Broadcast Receiver
    private val airplaneReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            val on = intent.getBooleanExtra("state", false)

            val msg = if (on) {
                "Airplane Mode ON"
            } else {
                "Airplane Mode OFF"
            }

            Toast.makeText(
                context,
                msg,
                Toast.LENGTH_SHORT
            ).show()

            binding.tvAirplane.text = msg
        }
    }

    // Custom Broadcast Receiver A
    private val pingReceiverA = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            val number = intent.getIntExtra("n", 0)

            binding.tvPing.text = "Receiver A got ping #$number"
        }
    }

    // Custom Broadcast Receiver B
    private val pingReceiverB = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            val number = intent.getIntExtra("n", 0)

            Log.d("LAB", "Receiver B also got ping #$number")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBroadcastBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPing.setOnClickListener {

            val ping = Intent(ACTION_PING)
                .setPackage(packageName)
                .putExtra("n", ++pingCount)

            sendBroadcast(ping)
        }
    }

    override fun onStart() {
        super.onStart()

        val flag = ContextCompat.RECEIVER_NOT_EXPORTED

        // Register system receiver
        ContextCompat.registerReceiver(
            this,
            airplaneReceiver,
            IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
            flag
        )

        // Register custom receiver A
        ContextCompat.registerReceiver(
            this,
            pingReceiverA,
            IntentFilter(ACTION_PING),
            flag
        )

        // Register custom receiver B
        ContextCompat.registerReceiver(
            this,
            pingReceiverB,
            IntentFilter(ACTION_PING),
            flag
        )
    }

    override fun onStop() {
        super.onStop()

        // Unregister all receivers
        unregisterReceiver(airplaneReceiver)
        unregisterReceiver(pingReceiverA)
        unregisterReceiver(pingReceiverB)
    }
}
