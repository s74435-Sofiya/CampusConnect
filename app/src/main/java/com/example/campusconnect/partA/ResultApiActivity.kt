
package com.example.campusconnect.partA

import android.Manifest
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import android.content.Intent
import com.example.campusconnect.databinding.ActivityResultApiBinding

class ResultApiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultApiBinding

    // 1. Register and 2. Contract: Pick image
    private val pickImage =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            // 3. Receive result
            if (uri != null) {
                binding.imgPreview.setImageURI(uri)
                binding.tvInfo.text = "Picked: $uri"
            } else {
                binding.tvInfo.text = "No image chosen"
            }
        }

    // Register and contract: Take photo
    private val takePhoto =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bmp: Bitmap? ->

            if (bmp != null) {
                binding.imgPreview.setImageBitmap(bmp)
            } else {
                binding.tvInfo.text = "No photo taken"
            }
        }

    // Register and contract: Ask another Activity
    private val askChoice =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            binding.tvInfo.text =
                if (result.resultCode == RESULT_OK) {
                    "Choice: ${
                        result.data?.getStringExtra(
                            ChoiceActivity.EXTRA_CHOICE
                        )
                    }"
                } else {
                    "Cancelled"
                }
        }

    // Register and contract: Request permission
    private val askLocation =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            binding.tvInfo.text =
                if (granted) {
                    "Permission granted"
                } else {
                    "Permission denied"
                }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityResultApiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Open gallery
        binding.btnPick.setOnClickListener {
            pickImage.launch("image/*")
        }

        // Open camera
        binding.btnPhoto.setOnClickListener {
            takePhoto.launch(null)
        }

        // Open ChoiceActivity
        binding.btnAsk.setOnClickListener {
            askChoice.launch(
                Intent(this, ChoiceActivity::class.java)
            )
        }

        // Request location permission
        binding.btnPermission.setOnClickListener {
            askLocation.launch(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }
}
