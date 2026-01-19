package com.example.start.auth.register

import android.app.LocaleManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.start.shared.data_classes.dtos.GenderRequest
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.auth.preferences.TipoviActivity
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.data_classes.responses.UploadImageResponse
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.google.android.material.button.MaterialButton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GenderAndImage : Fragment(R.layout.fragment_gender_image) {

    private lateinit var uploadBtn: MaterialButton

    private lateinit var registerBtn: MaterialButton
    private lateinit var genderRadioGroup: RadioGroup
    private lateinit var profileImage: ImageView

    private var userId: String? = null
    private var selectedGender: String? = null
    private var selectedImageUri: Uri? = null

    // Image picker
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                com.bumptech.glide.Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .into(profileImage)
            }
        }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        com.example.start.shared.utils.LocaleManager.applySavedLocale(requireContext())
        userId = SessionManager(requireContext()).getUserId()

        uploadBtn = view.findViewById(R.id.btnUploadImage)

        genderRadioGroup = view.findViewById(R.id.genderRadioGroup)

        genderRadioGroup.check(R.id.radioFemale)
        selectedGender = "female"

        profileImage = view.findViewById(R.id.profileImage)

        val logo = view.findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(requireContext(), R.anim.puls)
        logo.startAnimation(pulseLogo)

        // Gender selection
        genderRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedGender = when (checkedId) {
                R.id.radioFemale -> "female"
                R.id.radioMale -> "male"
                R.id.radioOther -> "other"
                else -> null
            }
        }

        uploadBtn.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        registerBtn = view.findViewById(R.id.register)

        registerBtn.setOnClickListener {
            submitData()
        }

        // ako je pritisnuto back dugme
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje registracije")
                    .setMessage("Da li ste sigurni da želite da izađete? Vaš napredak neće biti sačuvan.")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish() // Isključuje aplikaciju
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })
    }

    private fun submitData() {
        if (userId == null) {
            toast("User ID missing")
            return
        }

        if (selectedGender == null) {
            toast("Please select gender")
            return
        }

        if (selectedImageUri == null) {
            toast("Please upload image")
            return
        }
//setGender()
        registerBtn.isEnabled = false
        registerBtn.text = "Slanje..."
        uploadImageThenSetGender()
    }

    private fun uploadImageThenSetGender() {
        val imagePart = createImagePart(selectedImageUri!!)

        RetrofitInstance.api.uploadProfileImage(userId!!, imagePart)
            .enqueue(object : Callback<UploadImageResponse> {
                override fun onResponse(call: Call<UploadImageResponse>, response: Response<UploadImageResponse>) {
                    Log.d("imageZ", response.body().toString())
                    Log.e("imageZ", response.errorBody()?.string() ?: "no error body")

                    if (response.isSuccessful) {
                        setGender()
                    } else {
                        resetButton()
                        toast("Image upload failed: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<UploadImageResponse>, t: Throwable) {
                    resetButton()
                    toast("Network error: ${t.message}")
                }
            })
    }

    private fun setGender() {
        // todo
        val genderValue = when (selectedGender!!.lowercase()) {
            "female" -> Gender.Female
            "male" -> Gender.Male
            "other" -> Gender.Other
            else -> {
                resetButton()
                toast("Invalid gender selection")
                return
            }
        }

        RetrofitInstance.api.setGender(
            userId!!,
            GenderRequest(genderValue)
        ).enqueue(object : Callback<VerifyResponse> {
            override fun onResponse(call: Call<VerifyResponse>, response: Response<VerifyResponse>) {
                if (response.isSuccessful) {
                    val activityIntent = Intent(requireActivity(), TipoviActivity::class.java)
                    startActivity(activityIntent)
                    requireActivity().finish()
                } else {
                    resetButton()
                    toast("Gender update failed: ${response.code()}")
                    Log.d("genderr", response.toString())
                }
            }

            override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                resetButton()
                toast("Network error: ${t.message}")
            }
        })
    }


    private fun createImagePart(uri: Uri): MultipartBody.Part {

        val mimeType = requireContext().contentResolver.getType(uri) ?: "image/png"

        val bytes = requireContext()
            .contentResolver
            .openInputStream(uri)!!
            .use { it.readBytes() }

        val requestBody = bytes.toRequestBody(contentType = mimeType.toMediaType())

        return MultipartBody.Part.createFormData(
            "image",
            "profile.${mimeType.substringAfter("/")}",
            requestBody
        )
    }


    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    private fun resetButton() {
        registerBtn.isEnabled = true
        registerBtn.text = "REGISTRACIJA"
    }
}

