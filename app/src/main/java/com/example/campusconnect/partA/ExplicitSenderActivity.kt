
package com.example.campusconnect.partA

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.campusconnect.databinding.ActivityExplicitSenderBinding

class ExplicitSenderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExplicitSenderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityExplicitSenderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener {

            val intent = Intent(this, ExplicitReceiverActivity::class.java)

            intent.putExtra(
                ExplicitReceiverActivity.EXTRA_NAME,
                binding.etName.text.toString()
            )

            intent.putExtra(
                ExplicitReceiverActivity.EXTRA_YEAR,
                2
            )

            startActivity(intent)
        }
    }
}
