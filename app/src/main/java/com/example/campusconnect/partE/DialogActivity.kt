
package com.example.campusconnect.partE

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import com.example.campusconnect.R
import com.example.campusconnect.databinding.ActivityDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class DialogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive result from DialogFragment
        supportFragmentManager.setFragmentResultListener(
            "confirm_request",
            this
        ) { _, result ->

            binding.tvResult.text =
                "Submitted: ${result.getBoolean("answer")}"
        }

        // 1. Confirmation dialog
        binding.btnConfirm.setOnClickListener {

            MaterialAlertDialogBuilder(this)
                .setTitle("Delete this record?")
                .setMessage("This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete") { _, _ ->

                    binding.tvResult.text = "Deleted"
                }
                .show()
        }

        // 2. Single choice dialog
        binding.btnSingle.setOnClickListener {

            val cities = arrayOf(
                "Kuala Terengganu",
                "Kuala Lumpur",
                "Johor Bahru"
            )

            var selected = 0

            MaterialAlertDialogBuilder(this)
                .setTitle("Choose a city")
                .setSingleChoiceItems(
                    cities,
                    selected
                ) { _, which ->

                    selected = which
                }
                .setNegativeButton("Cancel", null)
                .setPositiveButton("OK") { _, _ ->

                    binding.tvResult.text =
                        "City: ${cities[selected]}"
                }
                .show()
        }

        // 3. Multiple choice dialog
        binding.btnMulti.setOnClickListener {

            val subjects = arrayOf(
                "Android",
                "Web",
                "AI"
            )

            val checked = booleanArrayOf(
                true,
                false,
                false
            )

            MaterialAlertDialogBuilder(this)
                .setTitle("Interests")
                .setMultiChoiceItems(
                    subjects,
                    checked
                ) { _, which, isChecked ->

                    checked[which] = isChecked
                }
                .setPositiveButton("OK") { _, _ ->

                    binding.tvResult.text =
                        subjects.filterIndexed { index, _ ->
                            checked[index]
                        }.joinToString()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // 4. Custom input dialog
        binding.btnInput.setOnClickListener {

            val view = layoutInflater.inflate(
                R.layout.dialog_input,
                null
            )

            val editText =
                view.findViewById<EditText>(
                    R.id.etInput
                )

            MaterialAlertDialogBuilder(this)
                .setTitle("Nickname")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save") { _, _ ->

                    binding.tvResult.text =
                        "Hello, ${editText.text}"
                }
                .show()
        }

        // 5. Date picker
        binding.btnDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    binding.tvResult.text =
                        "Date: %04d-%02d-%02d".format(
                            year,
                            month + 1,
                            day
                        )
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // 6. Time picker (24-hour)
        binding.btnTime.setOnClickListener {

            val calendar = Calendar.getInstance()

            TimePickerDialog(
                this,
                { _, hour, minute ->

                    binding.tvResult.text =
                        "Time: %02d:%02d".format(
                            hour,
                            minute
                        )
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        // 7. DialogFragment
        binding.btnFragment.setOnClickListener {

            ConfirmDialogFragment().show(
                supportFragmentManager,
                "confirm"
            )
        }
    }
}
