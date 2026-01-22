package com.example.start.auth.register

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
import okhttp3.MediaType.Companion.toMediaTypeOrNull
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

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje registracije")
                    .setMessage("Da li ste sigurni da želite da izađete? Vaš napredak neće biti sačuvan.")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish()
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

        registerBtn.isEnabled = false
        registerBtn.text = "Provera slike..."

        validateAndUpload()
    }

    private fun validateAndUpload() {
        // Pozivamo C# backend (port 5050) sa ključem "file" jer on to očekuje
        val imagePart = createImagePart(selectedImageUri!!, "file")

        RetrofitInstance.api.validateImage(imagePart).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                if (response.isSuccessful) {
                    registerBtn.text = "Slanje..."
                    uploadImageThenSetGender()
                } else {
                    val errorBody = response.errorBody()?.string() ?: ""
                    Log.e("VALIDATION_ERROR", "Status: ${response.code()}, Body: $errorBody")

                    resetButton()

                    // Proveravamo poruke koje tvoj Python fajl šalje (IMAGE_BLURRY, NO_FACE_DETECTED...)
                    when {
                        errorBody.contains("IMAGE_BLURRY") -> toast("Slika je mutna!")
                        errorBody.contains("NO_FACE_DETECTED") -> toast("Lice nije detektovano!")
                        errorBody.contains("MULTIPLE_FACES_DETECTED") -> toast("Pronađeno više lica!")
                        else -> toast("Slika nije prošla proveru (Greška ${response.code()})")
                    }
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                resetButton()
                toast("Mrežna greška pri validaciji")
            }
        })
    }

    private fun uploadImageThenSetGender() {
        // Za pravi upload koristimo ključ "image"
        val imagePart = createImagePart(selectedImageUri!!, "image")

        RetrofitInstance.api.uploadProfileImage(userId!!, imagePart)
            .enqueue(object : Callback<UploadImageResponse> {
                override fun onResponse(call: Call<UploadImageResponse>, response: Response<UploadImageResponse>) {
                    if (response.isSuccessful) {
                        setGender()
                    } else {
                        resetButton()
                        toast("Upload neuspešan")
                    }
                }

                override fun onFailure(call: Call<UploadImageResponse>, t: Throwable) {
                    resetButton()
                    toast("Greška pri uploadu")
                }
            })
    }

    private fun setGender() {
        val genderValue = when (selectedGender!!.lowercase()) {
            "female" -> Gender.Female
            "male" -> Gender.Male
            "other" -> Gender.Other
            else -> {
                resetButton()
                return
            }
        }

        RetrofitInstance.api.setGender(userId!!, GenderRequest(genderValue))
            .enqueue(object : Callback<VerifyResponse> {
                override fun onResponse(call: Call<VerifyResponse>, response: Response<VerifyResponse>) {
                    if (response.isSuccessful) {
                        startActivity(Intent(requireActivity(), TipoviActivity::class.java))
                        requireActivity().finish()
                    } else {
                        resetButton()
                        toast("Greška pri čuvanju pola")
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                    resetButton()
                    toast("Mrežna greška")
                }
            })
    }

    // KLJUČNA ISPRAVKA: Dodat filename i ispravan medija tip
    private fun createImagePart(uri: Uri, partName: String): MultipartBody.Part {
        val contentResolver = requireContext().contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }

        // Koristimo toMediaTypeOrNull za bolju kompatibilnost
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())

        // FastAPI/Python zahteva da Multipart deo ima ime fajla da bi ga prepoznao kao fajl
        val extension = mimeType.substringAfter("/", "jpg")
        val fileName = "profile_pic.$extension"

        return MultipartBody.Part.createFormData(partName, fileName, requestBody)
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    private fun resetButton() {
        registerBtn.isEnabled = true
        registerBtn.text = "REGISTRACIJA"
    }
}