
package com.example.campusconnect.partA

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.core.os.bundleOf
import com.example.campusconnect.R

class InputFragment : Fragment(R.layout.activity_input_fragment) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val et = view.findViewById<EditText>(R.id.etNote)

        val btnSend = view.findViewById<Button>(R.id.btnSendNote)

        btnSend.setOnClickListener {

            parentFragmentManager.setFragmentResult(
                "note_request",
                bundleOf("note" to et.text.toString())
            )
        }
    }
}
