package com.example.start.auth.register

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.example.start.shared.data_classes.dtos.CompleteProfileDto
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.data_classes.dtos.StudyProgramDto
import com.example.start.shared.data_classes.dtos.StudyYearDto
import com.example.start.shared.data_classes.dtos.UniversityFacultyDto
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.example.start.shared.services.RegistrationGuardService
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


// TODO - on backend, automatically from email address add universityId and facultyId to db !!!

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
    private lateinit var studyYearInput: AutoCompleteTextView
    private lateinit var studyProgramInput: AutoCompleteTextView
    private lateinit var errorText: TextView

    private var receivedEmail: String? = null

    private var selectedStudyProgramId: String? = null
    private var selectedStudyYearId: String? = null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LocaleManager.applySavedLocale(requireContext())

        val session = SessionManager(requireContext())

        nameInput =  view.findViewById(R.id.nameInput)
        universityInput =  view.findViewById(R.id.universityDropdown)
        cityInput =  view.findViewById(R.id.cityDropdown)
        facultyInput =  view.findViewById(R.id.facultyDropdown)
        studyYearInput =  view.findViewById(R.id.studyYearDropdown)
        studyProgramInput = view.findViewById(R.id.studyProgramDropdown)

        errorText = view.findViewById(R.id.error)
        errorText.visibility = View.INVISIBLE

        btn = view.findViewById(R.id.continueRegister)

        // when user stops typing, first and last name get updated in db


        receivedEmail = arguments?.getString("email")


        Log.d("PersonalInfo", "Received email: $receivedEmail")

        if (!receivedEmail.isNullOrEmpty()) {
            fetchUniversityAndFaculty(receivedEmail!!)
            studyYearInput.isEnabled = false

//            val cityDropdown: AutoCompleteTextView = view.findViewById(R.id.cityDropdown)

            val cities = listOf("Beograd", "Novi Sad", "Niš", "Kragujevac", "Priština", "Novi Pazar", "Čačak")

            val cityAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                cities
            )

            cityInput.setAdapter(cityAdapter)

            cityInput.setOnItemClickListener { parent, _, position, _ ->
                val selectedCity = parent.getItemAtPosition(position).toString()
                println("Selected City: $selectedCity")
            }
        }


        btn.setOnClickListener {
            sendProfileIfValid()
        }

        // ako je pritisnuto back dugme
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje registracije")
                    .setMessage("Da li ste sigurni da želite da izađete? Vaš nalog će biti obrisan.")
                    .setPositiveButton("Da") { _, _ ->
                        val currentUserId = session.getUserId()

                        Log.d("REG_DEBUG", "Back na PersonalInfo. ID: $currentUserId")

                        if (!currentUserId.isNullOrEmpty()) {
                            RetrofitInstance.api.deleteUserById(currentUserId).enqueue(object : Callback<Void> {
                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                    Log.d("REG_DEBUG", "Brisanje uspešno: ${response.isSuccessful}")
                                    finishCleanup()
                                }
                                override fun onFailure(call: Call<Void>, t: Throwable) {
                                    Log.e("REG_DEBUG", "Greška pri brisanju: ${t.message}")
                                    finishCleanup()
                                }
                            })
                        } else {
                            requireActivity().finish()
                        }
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }

            private fun finishCleanup() {

//                requireActivity().stopService(Intent(requireActivity(), RegistrationGuardService::class.java))
                val userId = session.getUserId()

                if (userId != null) {
                    androidx.work.WorkManager.getInstance(requireContext()).cancelUniqueWork("registration_cleanup")
                }
                session.logout()
                requireActivity().finish()
            }
        })
    }

    private fun sendProfileIfValid() {

        val fullName = nameInput.text.toString().trim()
        val selectedUniversity = universityInput.text.toString()
        val selectedCity = cityInput.text.toString()
        val selectedFaculty = facultyInput.text.toString()
//        val selectedStudyYear = studyYearInput.text.toString()
//        val selectedStudyProgram = studyProgramInput.text.toString()


        if (fullName.isEmpty() ||
            selectedUniversity.isEmpty() ||
            selectedCity.isEmpty() ||
            selectedFaculty.isEmpty() ||
            selectedStudyProgramId == null ||
            selectedStudyYearId == null
        ) {
            errorText.visibility = View.VISIBLE
        } else {
            errorText.visibility = View.INVISIBLE

            // POST request to /api/auth/complete-profile
            // CompleteProfileDto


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
                city = selectedCity,
                studyProgramId = selectedStudyProgramId!!,
                studyYearId = selectedStudyYearId!!
                // todo add study program, and add study program to backend
            )

            RetrofitInstance.api.completeProfile(request)
                .enqueue(object : Callback<VerifyResponse> {

                    override fun onResponse(
                        call: Call<VerifyResponse>,
                        response: Response<VerifyResponse>
                    ) {
                        if (response.isSuccessful) {
                            Log.d("zare", response.body().toString())

                            val userId = response.body()?.message
//                            Toast.makeText(
//                                requireContext(),
//                                "Profile updated",
//                                Toast.LENGTH_SHORT
//                            ).show()
                            if (userId != null) {
                                SessionManager(requireContext()).saveUserId(userId)
                            }

                            findNavController().navigate(
                                R.id.action_personalInfo_to_genderImage
                                //,
//                                Bundle().apply {
//                                    putString("userId", userId)
//                                }
                            )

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


    // todo fetch studyYear after selecting studyProgram X
    // todo city? X
    // todo btn on click to submit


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

            Log.d("StudyProgram", "Selected: ${selectedStudyProgram.name}, ID: ${selectedStudyProgram.id}")

            fetchStudyYears(selectedStudyProgram.id)
            studyYearInput.isEnabled = true

            // reset
            selectedStudyYearId = null
            requireView()
                .findViewById<AutoCompleteTextView>(R.id.studyYearDropdown)
                .setText("", false)
        }
    }

    private fun fetchStudyYears(studyProgramId: String) {
        RetrofitInstance.api.getStudyYearsByProgram(studyProgramId)
            .enqueue(object : Callback<List<StudyYearDto>> {

                override fun onResponse(
                    call: Call<List<StudyYearDto>>,
                    response: Response<List<StudyYearDto>>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(requireContext(), "Failed to load study years", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val studyYears = response.body() ?: emptyList()
                    setupStudyYearDropdown(studyYears)
                }

                override fun onFailure(call: Call<List<StudyYearDto>>, t: Throwable) {
                    Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }


    private fun setupStudyYearDropdown(studyYears: List<StudyYearDto>) {

        val studyYearDropdown: AutoCompleteTextView =
            requireView().findViewById(R.id.studyYearDropdown)

        // Show codes
        val displayValues = studyYears.map { it.code }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            displayValues
        )

        studyYearDropdown.setAdapter(adapter)

        studyYearDropdown.setOnItemClickListener { _, _, position, _ ->
            val selected = studyYears[position]
            selectedStudyYearId = selected.id

            Log.d(
                "StudyYear",
                "Selected: ${selected.code}, ID: ${selected.id}, Year: ${selected.yearNumber}"
            )
        }
    }





}
