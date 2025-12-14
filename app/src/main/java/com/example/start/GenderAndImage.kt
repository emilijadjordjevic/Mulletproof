package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment


import android.view.View
import com.google.android.material.button.MaterialButton


class GenderAndImage : Fragment(R.layout.fragment_gender_image) {

//    private var receivedEmail: String? = null
//    private var receivedPassword: String? = null
//    private var receivedName: String? = null
//    private var receivedUniversity: String? = null
//    private var receivedCity: String? = null
//    private var receivedFaculty: String? = null
//    private var receivedStudyLevel: String? = null

    private lateinit var uploadBtn: MaterialButton

    private lateinit var registerBtn: MaterialButton

//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        arguments?.let {
//            receivedEmail = it.getString("ARG_EMAIL")
//            receivedPassword = it.getString("ARG_PASSWORD")
//            receivedName = it.getString("ARG_NAME")
//            receivedUniversity = it.getString("ARG_UNIVERSITY")
//            receivedCity = it.getString("ARG_CITY")
//            receivedFaculty = it.getString("ARG_FACULTY")
//            receivedStudyLevel = it.getString("ARG_STUDY_LEVEL")
//        }
//    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        if (!receivedEmail.isNullOrEmpty()) {
//            println(receivedEmail)
//        }

        uploadBtn = view.findViewById(R.id.btnUploadImage)

        uploadBtn.setOnClickListener {
            // todo + validacija slike

        }

        registerBtn = view.findViewById(R.id.register)

        registerBtn.setOnClickListener {
            // todo if gender set and image uploaded

            val homeIntent = Intent(requireActivity(), Home::class.java)
            startActivity(homeIntent)
            requireActivity().finish() // to close this activity (so you cannot go back once you finish registration)
        }
    }

}

