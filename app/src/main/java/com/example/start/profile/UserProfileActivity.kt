package com.example.start.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.R
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.Resource
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.StudyProgramDto
import com.example.start.shared.data_classes.dtos.StudyYearDto
import com.example.start.shared.data_classes.dtos.UpdateUserProfileDto
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.profile.viewmodels.UserViewModel
import com.example.start.profile.viewmodels.UserViewModelFactory
import com.google.android.material.imageview.ShapeableImageView
import java.io.File
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class UserProfileActivity : AppCompatActivity() {

    private var isImageUpload = false
    private lateinit var viewModel: UserViewModel

    private lateinit var ivProfile: ShapeableImageView
    private lateinit var btnPickPhoto: ImageButton
    private lateinit var etFullName: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var rbFemale: RadioButton
    private lateinit var rbMale: RadioButton
    private lateinit var rbOther: RadioButton
    private lateinit var etUniversity: EditText
    private lateinit var actvCity: AutoCompleteTextView
    private lateinit var etFaculty: EditText
    private lateinit var actvStudyProgram: AutoCompleteTextView
    private lateinit var actvStudyLevel: AutoCompleteTextView
    private lateinit var btnUpdate: Button

    private var currentUserId: String? = null
    private var isUpdatingUI = false

    private var selectedProgramId: String? = null
    private var selectedYearId: String? = null
    private var pendingStudyYearId: String? = null
    private var programNameToId: Map<String, String> = emptyMap()
    private var yearLabelToId: Map<String, String> = emptyMap()

    private val serbianCities = arrayOf(
        "Beograd", "Novi Sad", "Niš", "Kragujevac", "Subotica",
        "Zrenjanin", "Pančevo", "Čačak", "Kruševac", "Leskovac"
    )

    private fun log(msg: String) = Log.d("USER_PROFILE", msg)
    private fun logE(msg: String, t: Throwable? = null) = Log.e("USER_PROFILE", msg, t)

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val selectedImageUri = result.data?.data ?: return@registerForActivityResult
            ivProfile.setImageURI(selectedImageUri)
            val userId = currentUserId ?: return@registerForActivityResult
            uploadImage(userId, selectedImageUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_profile)

        initViews()
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(this, UserViewModelFactory(repo))[UserViewModel::class.java]

//        setupViewModel()
        setupCityDropdown()
        setupObservers()
        setupListeners()

        viewModel.getMe()
    }

    private fun setupObservers() {
        viewModel.userProfile.observe(this) { res ->
            when (res) {
                is Resource.Loading -> setButtonLoading("Loading...")
                is Resource.Success -> {
                    setButtonIdle()
                    val user = res.data
                    currentUserId = user.id
                    displayUserProfile(user)

                    user.facultyId?.takeIf { it.isNotBlank() }?.let { viewModel.loadStudyPrograms(it) }
                    user.studyProgramId?.takeIf { it.isNotBlank() }?.let { viewModel.loadStudyYears(it) }
                }
                is Resource.Error -> {
                    setButtonIdle()
                    toast(res.message)
                }
            }
        }

        viewModel.programs.observe(this) { res ->
            when (res) {
                is Resource.Success -> bindPrograms(res.data)
                is Resource.Error -> toast(res.message)
                else -> {}
            }
        }

        viewModel.years.observe(this) { res ->
            when (res) {
                is Resource.Success -> bindYears(res.data)
                is Resource.Error -> toast(res.message)
                else -> {}
            }
        }

        viewModel.updateResult.observe(this) { res ->
            when (res) {
                is Resource.Loading -> setButtonLoading(getString(R.string.cuvanje))
                is Resource.Success -> {
                    setButtonIdle()
                    toast(res.data)
                    setResult(RESULT_OK)

                    if (!isImageUpload) {
                        finish()
                    }
                }
                is Resource.Error -> {
                    setButtonIdle()
                    toast(res.message)
                }
            }
        }
    }

    private fun initViews() {
        ivProfile = findViewById(R.id.ivProfile)
        btnPickPhoto = findViewById(R.id.btnPickPhoto)
        etFullName = findViewById(R.id.etFullName)
        rgGender = findViewById(R.id.rgGender)
        rbFemale = findViewById(R.id.rbFemale)
        rbMale = findViewById(R.id.rbMale)
        rbOther = findViewById(R.id.rbOther)
        etUniversity = findViewById(R.id.etUniversity)
        actvCity = findViewById(R.id.actvCity)
        etFaculty = findViewById(R.id.etFaculty)
        actvStudyProgram = findViewById(R.id.actvStudyProgram)
        actvStudyLevel = findViewById(R.id.actvStudyLevel)
        btnUpdate = findViewById(R.id.btnUpdate)
    }

    private fun setupViewModel() {
        val repository = UserRepository(RetrofitInstance.api)
        val factory = UserViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        viewModel.userProfile.observe(this) { res ->
            when (res) {
                is Resource.Loading -> setButtonLoading("Loading...")
                is Resource.Success -> {
                    setButtonIdle()
                    val user = res.data
                    currentUserId = user.id
                    displayUserProfile(user)

                    val facultyId = user.facultyId
                    if (!facultyId.isNullOrBlank()) viewModel.loadStudyPrograms(facultyId)

                    val programId = user.studyProgramId
                    if (!programId.isNullOrBlank()) viewModel.loadStudyYears(programId)
                }
                is Resource.Error -> {
                    setButtonIdle()
                    toast(res.message)
                }
            }
        }

        viewModel.programs.observe(this) { res ->
            when (res) {
                is Resource.Success -> bindPrograms(res.data)
                is Resource.Error -> toast(res.message)
                else -> {}
            }
        }

        viewModel.years.observe(this) { res ->
            when (res) {
                is Resource.Success -> bindYears(res.data)
                is Resource.Error -> toast(res.message)
                else -> {}
            }
        }

        viewModel.updateResult.observe(this) { res ->
            when (res) {
                is Resource.Loading -> setButtonLoading("Saving...")
                is Resource.Success -> {
                    setButtonIdle()
                    toast(res.data)
                    setResult(RESULT_OK)
                    if (!isImageUpload) {
                        finish()
                    }
                }
                is Resource.Error -> {
                    setButtonIdle()
                    toast(res.message)
                }
            }
        }
    }
    private fun validateAndUpload(userId: String, uri: Uri) {
        val contentResolver = contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val inputStream = contentResolver.openInputStream(uri)
        val bytes = inputStream?.use { it.readBytes() } ?: return

        val requestBody = okhttp3.RequestBody.create(
            mimeType.toMediaTypeOrNull(),
            bytes
        )

        val imagePart = okhttp3.MultipartBody.Part.createFormData("file", "profile.jpg", requestBody)

        setButtonLoading("Validacija...")

        RetrofitInstance.api.validateImage(imagePart).enqueue(object : retrofit2.Callback<com.example.start.ValidationResponse> {
            override fun onResponse(
                call: retrofit2.Call<com.example.start.ValidationResponse>,
                response: retrofit2.Response<com.example.start.ValidationResponse>
            ) {
                if (response.isSuccessful) {
                    val validationResult = response.body()
                    if (validationResult != null && validationResult.isValid) {
                        try {
                            val file = uriToTempFile(uri)
                            viewModel.uploadPicture(userId, file)
                            isImageUpload = true
                            setButtonIdle()
                        } catch (e: Exception) {
                            setButtonIdle()
                            toast("Greška pri pripremi fajla: ${e.message}")
                        }
                    } else {
                        setButtonIdle()
                        val reasons = validationResult?.rejectionReasons ?: emptyList()
                        when {
                            reasons.contains("IMAGE_BLURRY") -> toast("Slika je mutna!")
                            reasons.contains("NO_FACE_DETECTED") -> toast("Lice nije detektovano!")
                            reasons.contains("MULTIPLE_FACES_DETECTED") -> toast("Pronađeno više lica!")
                            reasons.contains("FACE_TOO_SMALL") -> toast("Lice je predaleko!")
                            else -> toast("Slika ne ispunjava uslove.")
                        }
                        viewModel.getMe()
                    }
                } else {
                    setButtonIdle()
                    toast("Serverska greška pri validaciji")
                }
            }

            override fun onFailure(call: retrofit2.Call<com.example.start.ValidationResponse>, t: Throwable) {
                setButtonIdle()
                toast("Mrežna greška pri validaciji")
            }
        })
    }
    private fun setupCityDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, serbianCities)
        actvCity.setAdapter(adapter)
        actvCity.threshold = 1
        actvCity.setOnClickListener { actvCity.showDropDown() }
    }

    private fun setupListeners() {
        btnPickPhoto.setOnClickListener { openImagePicker() }

        actvStudyProgram.setOnItemClickListener { _, _, _, _ ->
            if (isUpdatingUI) return@setOnItemClickListener

            val programName = actvStudyProgram.text.toString()
            selectedProgramId = programNameToId[programName]

            selectedYearId = null
            actvStudyLevel.setText("", false)
            yearLabelToId = emptyMap()

            selectedProgramId?.takeIf { it.isNotBlank() }?.let { pid ->
                viewModel.loadStudyYears(pid)
            }
        }

        actvStudyLevel.setOnItemClickListener { _, _, _, _ ->
            if (isUpdatingUI) return@setOnItemClickListener
            val label = actvStudyLevel.text.toString()
            selectedYearId = yearLabelToId[label]
        }

        btnUpdate.setOnClickListener {
            isImageUpload = false
            val (firstName, lastName) = splitName(etFullName.text?.toString())

            val gender = when (rgGender.checkedRadioButtonId) {
                R.id.rbMale -> Gender.Male
                R.id.rbFemale -> Gender.Female
                R.id.rbOther -> Gender.Other
                else -> null
            }

            val dto = UpdateUserProfileDto(
                firstName = firstName,
                lastName = lastName,
                gender = gender,
                city = actvCity.text?.toString()?.trim()?.takeIf { it.isNotBlank() },
                studyProgramId = selectedProgramId,
                studyYearId = selectedYearId
            )
            log("SAVE clicked -> dto= first=$firstName last=$lastName gender=$gender city=${dto.city} programId=${dto.studyProgramId} yearId=${dto.studyYearId}")
            viewModel.updateMyProfile(dto)
        }
    }

    private fun splitName(raw: String?): Pair<String?, String?> {
        val s = raw?.trim().orEmpty()
        if (s.isBlank()) return null to null

        val parts = s.split("\\s+".toRegex())
        val first = parts.firstOrNull()
        val last = if (parts.size >= 2) parts.drop(1).joinToString(" ") else null
        return first to last
    }

//    private fun displayUserProfile(user: UserProfileDto) {
//        isUpdatingUI = true
//
//        val fullName = "${user.firstName ?: ""} ${user.lastName ?: ""}".trim()
//        etFullName.setText(if (fullName.isNotEmpty()) fullName else "Not set")
//
//        when (user.gender) {
//            Gender.Male -> rbMale.isChecked = true
//            Gender.Female -> rbFemale.isChecked = true
//            Gender.Other -> rbOther.isChecked = true
//            null -> rgGender.clearCheck()
//        }
//
//        etUniversity.setText(user.universityName ?: "Not set")
//        etFaculty.setText(user.facultyName ?: "Not set")
//        actvCity.setText(user.city ?: "", false)
//
//        actvStudyProgram.setText(user.studyProgramName ?: "", false)
//        actvStudyLevel.setText(user.studyYearCode ?: "", false)
//
//        selectedProgramId = user.studyProgramId
//        selectedYearId = user.studyYearId
//
//        val url = RetrofitInstance.BASE_URL + user.profileImageUrl
//        if (!url.isNullOrBlank()) {
//            ivProfile.load(url) {
//                placeholder(android.R.drawable.sym_def_app_icon)
//                error(android.R.drawable.sym_def_app_icon)
//            }
//        } else {
//            ivProfile.setImageResource(android.R.drawable.sym_def_app_icon)
//        }
//
//        isUpdatingUI = false
//    }

    private fun displayUserProfile(user: UserProfileDto) {
        isUpdatingUI = true

        val cleanBaseUrl = RetrofitInstance.BASE_URL.let {
            if (it.endsWith("/api/")) it.substring(0, it.length - 4) else it
        }

        val url = user.profileImageUrl?.let { cleanBaseUrl + it }

        ivProfile.load(url) {

            crossfade(true)
            crossfade(150)


            placeholder(android.R.color.transparent)


            error(R.drawable.account_pic)


            diskCachePolicy(coil.request.CachePolicy.ENABLED)
            memoryCachePolicy(coil.request.CachePolicy.ENABLED)
        }

        val firstName = user.firstName.orEmpty()
        val lastName = user.lastName.orEmpty()
        val fullName = "$firstName $lastName".trim()
        etFullName.setText(fullName.ifBlank { "Not set" })

        val gender = user.gender
        if (gender == null) {
            rgGender.clearCheck()
        } else {
            when (gender) {
                Gender.Male -> rbMale.isChecked = true
                Gender.Female -> rbFemale.isChecked = true
                Gender.Other -> rbOther.isChecked = true
            }
        }

        etUniversity.setText(user.universityName ?: "Not set")
        etFaculty.setText(user.facultyName ?: "Not set")
        actvCity.setText(user.city ?: "", false)

        actvStudyProgram.setText(user.studyProgramName ?: "", false)
        actvStudyLevel.setText(user.studyYearCode ?: "", false)

        selectedProgramId = user.studyProgramId
        selectedYearId = user.studyYearId

        isUpdatingUI = false
    }

    private fun bindPrograms(list: List<StudyProgramDto>) {
        programNameToId = list.associate { it.name to it.id }
        val adapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, list.map { it.name })
        actvStudyProgram.setAdapter(adapter)
        actvStudyProgram.threshold = 1
        actvStudyProgram.setOnClickListener { actvStudyProgram.showDropDown() }
    }

    private fun bindYears(list: List<StudyYearDto>) {
        val labelById = list.associate { y ->
            y.id to "${y.code} - Year ${y.yearNumber} (${y.level})"
        }
        val labels = labelById.values.toList()
        yearLabelToId = labelById.entries.associate { it.value to it.key }

        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, labels)
        actvStudyLevel.setAdapter(adapter)
        actvStudyLevel.threshold = 1
        actvStudyLevel.setOnClickListener { actvStudyLevel.showDropDown() }

        pendingStudyYearId?.let { yearId ->
            val label = labelById[yearId]
            if (label != null) {
                isUpdatingUI = true
                actvStudyLevel.setText(label, false)
                selectedYearId = yearId
                isUpdatingUI = false
            }
            pendingStudyYearId = null
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun uploadImage(userId: String, uri: Uri) {
        validateAndUpload(userId, uri)
    }

    private fun uriToTempFile(uri: Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open image")
        val tempFile = File(cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        inputStream.use { input -> tempFile.outputStream().use { output -> input.copyTo(output) } }
        return tempFile
    }

    private fun setButtonLoading(text: String) {
        btnUpdate.isEnabled = false
        btnUpdate.text = text
    }

    private fun setButtonIdle() {
        btnUpdate.isEnabled = true
        btnUpdate.text = getString(R.string.sacuvaj)
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}