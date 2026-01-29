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
import com.example.start.shared.data_classes.dtos.ValidationResponse
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.auth.preferences.TipoviActivity
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.data_classes.responses.UploadImageResponse
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.example.start.shared.services.RegistrationGuardService
import com.example.start.shared.utils.LocaleManager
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
        LocaleManager.applySavedLocale(requireContext())

        val session = SessionManager(requireContext())
        userId = session.getUserId()

        if (!userId.isNullOrEmpty()) {
            (activity as? Register)?.scheduleRegistrationCleanup(userId!!)
        }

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
                    .setTitle(getString(R.string.napustanje_reg))
                    .setMessage(getString(R.string.da_li_ste_sigurni))
                    .setPositiveButton(getString(R.string.da)) { _, _ ->
                        val currentUserId = session.getUserId()

                        Log.d("REG_DEBUG", "Back na GenderAndImage. ID: $currentUserId")

                        if (!currentUserId.isNullOrEmpty()) {
                            RetrofitInstance.api.deleteUserById(currentUserId).enqueue(object : Callback<Void> {
                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                    Log.d("REG_DEBUG", "Korisnik obrisan pre izlaska.")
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
                    .setNegativeButton(getString(R.string.ne), null)
                    .show()
            }

            private fun finishCleanup() {

//              requireActivity().stopService(Intent(requireActivity(), RegistrationGuardService::class.java))
                val userId = session.getUserId()

                if (userId != null) {
                    androidx.work.WorkManager.getInstance(requireContext()).cancelUniqueWork("registration_cleanup")
                }
//                session.logout()
                requireActivity().finish()
            }
        })
    }

    private fun submitData() {
        if (userId == null) {
            toast("User ID missing")
            return
        }
        if (selectedGender == null) {
            toast(getString(R.string.izaberite_pol))
            return
        }
        if (selectedImageUri == null) {
            toast(getString(R.string.prilozite))
            return
        }

        registerBtn.isEnabled = false
        registerBtn.text = getString(R.string.provera_slike)

        validateAndUpload()
    }

    private fun validateAndUpload() {
        val imagePart = createImagePart(selectedImageUri!!, "file")

        RetrofitInstance.api.validateImage(imagePart).enqueue(object : Callback<ValidationResponse> {
            override fun onResponse(call: Call<ValidationResponse>, response: Response<ValidationResponse>) {
                if (response.isSuccessful) {
                    val validationResult = response.body()

                    if (validationResult != null && validationResult.isValid) {
                        registerBtn.text = getString(R.string.slanje)
                        uploadImageThenSetGender()
                    } else {
                        resetButton()

                        val reasons = validationResult?.rejectionReasons ?: emptyList()

                        when {
                            reasons.contains("IMAGE_BLURRY") -> toast("Slika je mutna!")
                            reasons.contains("NO_FACE_DETECTED") -> toast("Lice nije detektovano!")
                            reasons.contains("MULTIPLE_FACES_DETECTED") -> toast("Pronađeno više lica!")
                            reasons.contains("FACE_TOO_SMALL") -> toast("Lice je predaleko!")
                            else -> toast(getString(R.string.slika_ne_ispunjava_uslove))
                        }
                    }
                } else {
                    resetButton()
                    toast("ERROR")
                }
            }

            override fun onFailure(call: Call<ValidationResponse>, t: Throwable) {
                resetButton()
                toast(getString((R.string.greska_pri_validaciji)))
            }
        })
    }

    private fun uploadImageThenSetGender() {
        val imagePart = createImagePart(selectedImageUri!!, "image")

        RetrofitInstance.api.uploadProfileImage(userId!!, imagePart)
            .enqueue(object : Callback<UploadImageResponse> {
                override fun onResponse(call: Call<UploadImageResponse>, response: Response<UploadImageResponse>) {
                    if (response.isSuccessful) {
                        setGender()
                    } else {
                        resetButton()
                        toast(getString(R.string.upload_neuspesan))
                    }
                }

                override fun onFailure(call: Call<UploadImageResponse>, t: Throwable) {
                    resetButton()
                    toast(getString(R.string.upload_neuspesan))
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
//                        requireActivity().stopService(Intent(requireActivity(),
//                            RegistrationGuardService::class.java))

                        val session = SessionManager(requireContext())
                        session.setRegistrationFinished(true)

                        androidx.work.WorkManager.getInstance(requireContext())
                            .cancelUniqueWork("registration_cleanup")

                        startActivity(Intent(requireActivity(), TipoviActivity::class.java))
                        requireActivity().finish()
                    } else {
                        resetButton()
                        toast(getString(R.string.greska_pri_cuvanju_pola))
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                    resetButton()
                    toast(getString(R.string.report_network_error))
                }
            })
    }

    private fun createImagePart(uri: Uri, partName: String): MultipartBody.Part {
        val contentResolver = requireContext().contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }

        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())

        val extension = mimeType.substringAfter("/", "jpg")
        val fileName = "profile_pic.$extension"

        return MultipartBody.Part.createFormData(partName, fileName, requestBody)
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    private fun resetButton() {
        registerBtn.isEnabled = true
        registerBtn.text = getString(R.string.REG)
    }
}