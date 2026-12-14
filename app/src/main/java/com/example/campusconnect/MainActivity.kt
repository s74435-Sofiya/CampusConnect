
package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.example.campusconnect.databinding.ActivityMainBinding

import com.example.campusconnect.partA.ExplicitSenderActivity
import com.example.campusconnect.partA.ImplicitActivity
import com.example.campusconnect.partA.ParcelSenderActivity
import com.example.campusconnect.partA.ResultApiActivity
import com.example.campusconnect.partA.FragmentLabActivity
import com.example.campusconnect.partA.BroadcastActivity

import com.example.campusconnect.partB.BoundServiceActivity

data class Lab(
    val code: String,
    val title: String,
    val slide: String,
    val target: Class<*>
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val labs = listOf(

        Lab("A1", "Explicit Intent", "5.2",
            ExplicitSenderActivity::class.java),

        Lab("A2", "Implicit Intent", "5.2",
            ImplicitActivity::class.java),

        Lab("A3", "Parcelable and Size Limit", "5.3",
            ParcelSenderActivity::class.java),

        Lab("A4", "Activity Result API", "5.4",
            ResultApiActivity::class.java),

        Lab("A5", "Fragments and ViewModel", "5.5",
            FragmentLabActivity::class.java),

        Lab("A6", "Broadcast", "5.6",
            BroadcastActivity::class.java),

        Lab("B1", "Bound Service", "5.8",
            BoundServiceActivity::class.java)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "CampusConnect Labs"

        labs.forEach { lab ->

            val button = MaterialButton(this).apply {

                text = "${lab.code} ${lab.title} (slide ${lab.slide})"
                isAllCaps = false

                setOnClickListener {
                    startActivity(
                        Intent(this@MainActivity, lab.target)
                    )
                }
            }

            binding.labList.addView(button)
        }
    }
}
