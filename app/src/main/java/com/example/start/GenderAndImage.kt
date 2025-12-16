package com.example.start

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment


import android.view.View
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.button.MaterialButton

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import okhttp3.RequestBody
import okhttp3.MultipartBody
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody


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
                profileImage.setImageURI(uri) // preview
            }
        }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = arguments?.getString("userId")

        uploadBtn = view.findViewById(R.id.btnUploadImage)

        genderRadioGroup = view.findViewById(R.id.genderRadioGroup)
        profileImage = view.findViewById(R.id.profileImage)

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
            // todo + validacija slike
            pickImageLauncher.launch("image/*")
        }

        registerBtn = view.findViewById(R.id.register)

        registerBtn.setOnClickListener {
            // todo if gender set and image uploaded
            submitData()

//            val homeIntent = Intent(requireActivity(), Home::class.java)
//            startActivity(homeIntent)
//            requireActivity().finish() // to close this activity (so you cannot go back once you finish registration)
        }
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
                        // todo imageUrl?
                        setGender()
                    } else {
                        toast("Image upload failed: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<UploadImageResponse>, t: Throwable) {
                    toast("Network error: ${t.message}")
                }
            })
    }

    private fun setGender() {

        val genderValue = when (selectedGender!!.lowercase()) {
            "female" -> 2
            "male" -> 1
            "other" -> 3
            else -> {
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
                    toast("Gender update failed: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                toast("Network error: ${t.message}")
            }
        })
    }



    private fun createImagePart(uri: Uri): MultipartBody.Part {

        // Get MIME type of the file (png, jpeg, etc.)
        val mimeType = requireContext().contentResolver.getType(uri) ?: "image/png"

        // Read bytes safely
        val bytes = requireContext()
            .contentResolver
            .openInputStream(uri)!!
            .use { it.readBytes() }

        // Create RequestBody with correct type
        val requestBody = bytes.toRequestBody(contentType = mimeType.toMediaType())

        // Create multipart part with name "image"
        return MultipartBody.Part.createFormData(
            "image",           // <-- must match backend
            "profile.${mimeType.substringAfter("/")}", // profile.png or profile.jpeg
            requestBody
        )
    }



    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }



}

