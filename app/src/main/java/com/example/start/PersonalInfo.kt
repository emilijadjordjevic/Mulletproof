package com.example.start

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response



// TODO - when user chooses from every dropdown, to navigate to gender selection and image upload, and finish registration
// TODO - make dropdowns for faculty and university disabled
// TODO - when user exits app, to return them to the page they were on
// TODO - send verification link limit
// TODO - if registration process stops, user gets deleted from db

class PersonalInfo : Fragment(R.layout.fragment_personal_info) {


    // TODO effects
    private lateinit var btn: MaterialButton
    private lateinit var nameInput: TextInputEditText
    private lateinit var universityInput: AutoCompleteTextView
    private lateinit var cityInput: AutoCompleteTextView
    private lateinit var facultyInput: AutoCompleteTextView
    private lateinit var studyLevelInput: AutoCompleteTextView
    private lateinit var studyProgramInput: AutoCompleteTextView
    private lateinit var errorText: TextView

    private var receivedEmail: String? = null
//    private var receivedPassword: String? = null
    private var lastSentName: String? = null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)




        nameInput =  view.findViewById(R.id.nameInput)
        universityInput =  view.findViewById(R.id.universityDropdown)
        cityInput =  view.findViewById(R.id.cityDropdown)
        facultyInput =  view.findViewById(R.id.facultyDropdown)
        studyLevelInput =  view.findViewById(R.id.studyLevelDropdown)
        studyProgramInput = view.findViewById(R.id.studyProgramDropdown)

        errorText = view.findViewById(R.id.error)

        btn = view.findViewById(R.id.continueRegister)

        // when user stops typing, first and last name get updated in db
        nameInput.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                sendProfileIfValid()
            }
        }

        receivedEmail = arguments?.getString("email")
        Log.d("PersonalInfo", "Received email: $receivedEmail")
        if (!receivedEmail.isNullOrEmpty()) {
            fetchUniversityAndFaculty(receivedEmail!!)
        }


        btn.setOnClickListener {
            val nameText = nameInput.text.toString()
            val selectedUniversity = universityInput.text.toString()
            val selectedCity = cityInput.text.toString()
            val selectedFaculty = facultyInput.text.toString()
            val selectedStudyLevel = studyLevelInput.text.toString()
            val selectedStudyProgram = studyProgramInput.text.toString()


            if (nameText.isEmpty() ||
                selectedUniversity.isEmpty() ||
                selectedCity.isEmpty() ||
                selectedFaculty.isEmpty() ||
                selectedStudyLevel.isEmpty() ||
                selectedStudyProgram.isEmpty()
            ) {

                errorText.visibility = View.VISIBLE
            } else {
                errorText.visibility = View.GONE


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


                val studyLevelDropdown: AutoCompleteTextView =
                    view.findViewById(R.id.studyLevelDropdown)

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
    }
    private fun sendProfileIfValid() {

        val fullName = nameInput.text.toString().trim()

        if (fullName == lastSentName) return   // prevent resending same data

        // Must contain first + last name
        if (!fullName.contains(" ")) {
            Toast.makeText(
                requireContext(),
                "Please enter both first and last name",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val parts = fullName.split(" ")
        val firstName = parts.first()
        val lastName = parts.drop(1).joinToString(" ")

        val request = CompleteProfileDto(
            email = receivedEmail!!,
            firstName = firstName,
            lastName = lastName,
            city = "A",
            studyYearId = "A"
            // todo add study program, and add study program to backend
        )

        RetrofitInstance.api.completeProfile(request)
            .enqueue(object : Callback<VerifyResponse> {

                override fun onResponse(
                    call: Call<VerifyResponse>,
                    response: Response<VerifyResponse>
                ) {
                    if (response.isSuccessful) {
                        lastSentName = fullName
                        Toast.makeText(
                            requireContext(),
                            "Profile updated",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Error ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                    Toast.makeText(
                        requireContext(),
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }


    private fun fetchUniversityAndFaculty(email: String) {
        RetrofitInstance.api.getUniversityAndFaculty(email)
            .enqueue(object : Callback<UniversityFacultyDto> {
                override fun onResponse(
                    call: Call<UniversityFacultyDto>,
                    response: Response<UniversityFacultyDto>
                ) {
                    Log.d("API", "Code: ${response.code()}, Body: ${response.errorBody()?.string()}")
                    if (response.isSuccessful) {
                        val data = response.body()
                        data?.let {
                            // University
                            val uniAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                listOf(it.universityName)
                            )
                            universityInput.setAdapter(uniAdapter)
                            universityInput.setText(it.universityName, false)
                            universityInput.threshold = 1

                            // Faculty
                            val facultyAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                listOf(it.facultyName)
                            )
                            facultyInput.setAdapter(facultyAdapter)
                            facultyInput.setText(it.facultyName, false)
                            facultyInput.threshold = 1


                            fetchStudyPrograms(it.facultyId)

                        }
                    } else {
                        Toast.makeText(requireContext(), "Error fetching data", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<UniversityFacultyDto>, t: Throwable) {
                    Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }


    private fun fetchStudyPrograms(facultyId: String) {
        RetrofitInstance.api.getStudyPrograms(facultyId)
            .enqueue(object : Callback<List<StudyProgramDto>> {

                override fun onResponse(
                    call: Call<List<StudyProgramDto>>,
                    response: Response<List<StudyProgramDto>>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(requireContext(), "Failed to load study years", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val studyPrograms = response.body() ?: return

                    setupStudyProgramDropdown(studyPrograms)
                }

                override fun onFailure(call: Call<List<StudyProgramDto>>, t: Throwable) {
                    Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private var selectedStudyProgramId: String? = null

    // todo fetch studyYear after selecting studyProgram
    // todo city?
    //
    private fun setupStudyProgramDropdown(studyPrograms: List<StudyProgramDto>) {

        val studyProgramDropdown: AutoCompleteTextView =
            requireView().findViewById(R.id.studyProgramDropdown)

        // Display only names
        val names = studyPrograms.map { it.name }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            names
        )

        studyProgramDropdown.setAdapter(adapter)

        // Map selected name → ID
        studyProgramDropdown.setOnItemClickListener { _, _, position, _ ->
            val selectedStudyProgram = studyPrograms[position]
            selectedStudyProgramId = selectedStudyProgram.id

            Log.d("StudyYear", "Selected: ${selectedStudyProgram.name}, ID: ${selectedStudyProgram.id}")
        }
    }




}
