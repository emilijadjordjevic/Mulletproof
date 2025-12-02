package com.example.start

import android.os.Bundle
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

//  todo - add image upload
//  todo - finish registration
//  todo - acitvity_register.xml - style todo's
class GenderAndImage : Fragment(R.layout.fragment_gender_image) {

    private var receivedEmail: String? = null
    private var receivedPassword: String? = null
    private var receivedName: String? = null
    private var receivedUniversity: String? = null
    private var receivedCity: String? = null
    private var receivedFaculty: String? = null
    private var receivedStudyLevel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            receivedEmail = it.getString("ARG_EMAIL")
            receivedPassword = it.getString("ARG_PASSWORD")
            receivedName = it.getString("ARG_NAME")
            receivedUniversity = it.getString("ARG_UNIVERSITY")
            receivedCity = it.getString("ARG_CITY")
            receivedFaculty = it.getString("ARG_FACULTY")
            receivedStudyLevel = it.getString("ARG_STUDY_LEVEL")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!receivedEmail.isNullOrEmpty()) {
            println(receivedEmail)
        }

    }

}

