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


class PersonalInfo : Fragment(R.layout.fragment_personal_info) {


    // TODO effects
    private lateinit var btn: MaterialButton
    private lateinit var nameInput: TextInputEditText
    private lateinit var universityInput: AutoCompleteTextView
    private lateinit var cityInput: AutoCompleteTextView
    private lateinit var facultyInput: AutoCompleteTextView
    private lateinit var studyLevelInput: AutoCompleteTextView
    private lateinit var errorText: TextView

    private var receivedEmail: String? = null
    private var receivedPassword: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            receivedEmail = it.getString("ARG_EMAIL")
            receivedPassword = it.getString("ARG_PASSWORD")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameInput =  view.findViewById(R.id.nameInput)
        universityInput =  view.findViewById(R.id.universityDropdown)
        cityInput =  view.findViewById(R.id.cityDropdown)
        facultyInput =  view.findViewById(R.id.facultyDropdown)
        studyLevelInput =  view.findViewById(R.id.studyLevelDropdown)

        errorText = view.findViewById(R.id.error)

        btn = view.findViewById(R.id.continueRegister)

        btn.setOnClickListener {
            val nameText = nameInput.text.toString()
            val selectedUniversity = universityInput.text.toString()
            val selectedCity = cityInput.text.toString()
            val selectedFaculty = facultyInput.text.toString()
            val selectedStudyLevel = studyLevelInput.text.toString()


            if (nameText.isEmpty() ||
                selectedUniversity.isEmpty() ||
                selectedCity.isEmpty() ||
                selectedFaculty.isEmpty() ||
                selectedStudyLevel.isEmpty()) {

                errorText.visibility = View.VISIBLE
            } else {
                errorText.visibility = View.GONE

                val bundle = Bundle().apply {
                    putString("ARG_EMAIL", receivedEmail)
                    putString("ARG_PASSWORD", receivedPassword)
                    putString("ARG_NAME", nameText)
                    putString("ARG_UNIVERSITY", selectedUniversity)
                    putString("ARG_CITY", selectedCity)
                    putString("ARG_FACULTY", selectedFaculty)
                    putString("ARG_STUDY_LEVEL", selectedStudyLevel)
                }

                val fragmentManager = requireActivity().supportFragmentManager
                val nextFragment = GenderAndImage()

                nextFragment.arguments = bundle

                fragmentManager.beginTransaction().apply {
                    replace(R.id.flFragment, nextFragment)
                    addToBackStack(null)
                    commit()
                }
            }

        }


        val universityDropdown: AutoCompleteTextView = view.findViewById(R.id.universityDropdown)

        val universities = listOf("Univerzitet u Beogradu", "Univerzitet u Novom Sadu", "Univerzitet u Nišu", "Univerzitet u Kragujevcu")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            universities
        )
//android.R.layout.simple_dropdown_item_1line,
        universityDropdown.setAdapter(adapter)
        universityDropdown.setOnItemClickListener { parent, _, position, _ ->
            val selectedUniversity = parent.getItemAtPosition(position).toString()
            println("Selected: $selectedUniversity")
        }

        universityDropdown.threshold = 1

        val cityDropdown: AutoCompleteTextView = view.findViewById(R.id.cityDropdown)

        val cities = listOf("Beograd", "Novi Sad", "Niš", "Kragujevac", "Subotica", "Čačak")

        val cityAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            cities
        )

        cityDropdown.setAdapter(cityAdapter)

        cityDropdown.setOnItemClickListener { parent, _, position, _ ->
            val selectedCity = parent.getItemAtPosition(position).toString()
            println("Selected City: $selectedCity")
        }


        val facultyDropdown: AutoCompleteTextView = view.findViewById(R.id.facultyDropdown)

        val faculties = listOf(
            "Fakultet organizacionih nauka",
            "Elektrotehnički fakultet",
            "Mašinski fakultet",
            "Pravni fakultet",
            "Medicinski fakultet"
        )

        val facultyAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            faculties
        )

        facultyDropdown.setAdapter(facultyAdapter)

        facultyDropdown.setOnItemClickListener { parent, _, position, _ ->
            val selectedFaculty = parent.getItemAtPosition(position).toString()
            println("Selected Faculty: $selectedFaculty")
        }


        val studyLevelDropdown: AutoCompleteTextView = view.findViewById(R.id.studyLevelDropdown)

        val studyLevelCodes = listOf(
            "OAS1", "OAS2", "OAS3", "OAS4", "OAS5", "OAS6",
            "MAS1", "MAS2",
            "DAS1", "DAS2", "DAS3"
        )

        val studyLevelAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            studyLevelCodes // Uses the codes for display
        )

        studyLevelDropdown.setAdapter(studyLevelAdapter)

        studyLevelDropdown.setOnItemClickListener { parent, _, position, _ ->
            val selectedCode = parent.getItemAtPosition(position).toString()
            println("Selected Code: $selectedCode")
        }
        // todo - make a function for populating dropdowns
    }
}
