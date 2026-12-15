
package com.example.campusconnect.partB

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import android.os.SystemClock
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.databinding.ActivityMessengerClientBinding

class MessengerClientActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessengerClientBinding

    private var serviceMessenger: Messenger? = null
    private var bound = false
    private var pending = 0
    private var t0 = 0L

    private val clientMessenger = Messenger(
        object : Handler(Looper.getMainLooper()) {

            override fun handleMessage(msg: Message) {

                if (msg.what != MessengerService.MSG_REPLY) return

                if (pending > 0) {

                    pending--

                    if (pending == 0) {

                        val elapsed =
                            SystemClock.elapsedRealtime() - t0

                        binding.tvReply.text =
                            "1000 round trips: $elapsed ms"

                        binding.btnBench.isEnabled = true
                    }

                } else {

                    binding.tvReply.text =
                        "${msg.data.getString(MessengerService.KEY_TEXT)}\n" +
                                "Service PID: ${msg.data.getInt(MessengerService.KEY_PID)}\n" +
                                "My PID: ${Process.myPid()}"
                }
            }
        }
    )

    private val connection = object : ServiceConnection {

        override fun onServiceConnected(
            name: ComponentName,
            binder: IBinder
        ) {

            serviceMessenger = Messenger(binder)
            bound = true

            Log.d("LAB", "binder class = ${binder.javaClass.name}")

            binding.tvStatus.text = "Connected"
        }

        override fun onServiceDisconnected(name: ComponentName) {

            serviceMessenger = null
            bound = false

            binding.tvStatus.text = "Disconnected"
        }
    }

    private fun send(text: String) {

        val msg = Message.obtain(
            null,
            MessengerService.MSG_HELLO
        ).apply {

            data = Bundle().apply {
                putString(MessengerService.KEY_TEXT, text)
            }

            replyTo = clientMessenger
        }

        try {
            serviceMessenger?.send(msg)

        } catch (e: RemoteException) {

            binding.tvStatus.text = "Send failed"
            Log.e("LAB", "Message failed", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMessengerClientBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener {

            if (!bound) {
                binding.tvStatus.text = "Service not connected"
                return@setOnClickListener
            }

            send(binding.etText.text.toString())
        }

        binding.btnBench.setOnClickListener {

            if (!bound) {
                binding.tvStatus.text = "Service not connected"
                return@setOnClickListener
            }

            pending = 1000
            t0 = SystemClock.elapsedRealtime()

            binding.btnBench.isEnabled = false

            binding.tvReply.text = "Running 1000 round trips..."

            repeat(1000) { i ->
                send("ping $i")
            }
        }
    }

    override fun onStart() {
        super.onStart()

        bindService(
            Intent(this, MessengerService::class.java),
            connection,
            Context.BIND_AUTO_CREATE
        )
    }

    override fun onStop() {
        super.onStop()

        if (bound) {
            unbindService(connection)
            bound = false
        }

        serviceMessenger = null
    }
}
