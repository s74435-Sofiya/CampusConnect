
package com.example.campusconnect.partD

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.campusconnect.databinding.ActivitySmsBinding
import java.util.ArrayList

class SmsActivity : AppCompatActivity() {

    companion object {
        const val ACTION_SMS_SENT =
            "my.edu.umt.campusconnect.SMS_SENT"
    }

    private lateinit var binding: ActivitySmsBinding

    private var partsLeft = 0
    private var receiverRegistered = false

    // Receive SMS sending status
    private val sentReceiver = object : BroadcastReceiver() {

        override fun onReceive(
            context: Context,
            intent: Intent
        ) {

            partsLeft--

            val result =
                if (resultCode == Activity.RESULT_OK) {
                    "Part sent"
                } else {
                    "Failed (code $resultCode)"
                }

            binding.tvStatus.text =
                "$result. Parts left: $partsLeft"
        }
    }

    // Request SMS permission
    private val askSms =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                sendDirect()
            } else {
                binding.tvStatus.text =
                    "Permission denied. Use the SMS app option instead."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySmsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Option 1: Open the phone SMS app
        binding.btnApp.setOnClickListener {

            val number =
                binding.etNumber.text.toString().trim()

            val message =
                binding.etMessage.text.toString()

            if (number.isEmpty()) {
                binding.etNumber.error = "Enter phone number"
                return@setOnClickListener
            }

            val intent = Intent(
                Intent.ACTION_SENDTO,
                Uri.parse("smsto:$number")
            ).apply {
                putExtra("sms_body", message)
            }

            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                binding.tvStatus.text = "No SMS app found"
            }
        }

        // Count SMS parts
        binding.btnPreview.setOnClickListener {

            val text = binding.etMessage.text.toString()

            if (text.isBlank()) {
                binding.tvStatus.text = "Enter a message first"
                return@setOnClickListener
            }

            val parts = smsManager().divideMessage(text)

            binding.tvStatus.text =
                "${text.length} characters = ${parts.size} SMS part(s)"
        }

        // Option 2: Send SMS directly
        binding.btnDirect.setOnClickListener {

            val granted =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED

            if (granted) {
                sendDirect()
            } else {
                askSms.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    private fun smsManager(): SmsManager {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendDirect() {

        val number =
            binding.etNumber.text.toString().trim()

        val text =
            binding.etMessage.text.toString()

        if (number.isEmpty() || text.isBlank()) {
            binding.tvStatus.text =
                "Enter a number and a message"
            return
        }

        val sms = smsManager()

        // Split long messages into SMS parts
        val parts = sms.divideMessage(text)

        val sentIntents = ArrayList<PendingIntent>()

        parts.forEachIndexed { index, _ ->

            val sentIntent = PendingIntent.getBroadcast(
                this,
                index,
                Intent(ACTION_SMS_SENT)
                    .setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            sentIntents.add(sentIntent)
        }

        partsLeft = parts.size

        sms.sendMultipartTextMessage(
            number,
            null,
            parts,
            sentIntents,
            null
        )

        binding.tvStatus.text =
            "Sending ${parts.size} part(s)..."
    }

    override fun onStart() {
        super.onStart()

        val filter = IntentFilter(ACTION_SMS_SENT)

        ContextCompat.registerReceiver(
            this,
            sentReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        receiverRegistered = true
    }

    override fun onStop() {
        super.onStop()

        if (receiverRegistered) {
            unregisterReceiver(sentReceiver)
            receiverRegistered = false
        }
    }
}
