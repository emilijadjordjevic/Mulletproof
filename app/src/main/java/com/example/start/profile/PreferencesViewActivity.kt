package com.example.start.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.start.databinding.ActivityPreferencesViewBinding
import com.example.start.databinding.ViewPrefSectionBinding
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.CategoryDto
import com.google.android.material.chip.Chip
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import com.example.start.R

class PreferencesViewActivity : AppCompatActivity() {

    private val editPrefsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            setResult(RESULT_OK)
            loadViewMode()
        }
    }
    private lateinit var binding: ActivityPreferencesViewBinding
    private val repo by lazy { UserRepository(RetrofitInstance.api) }

    private val selectedOptionIds = linkedSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreferencesViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
1

        binding.headerBlock.btnClose.setOnClickListener { finish() }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, EditPreferencesActivity::class.java)
            editPrefsLauncher.launch(intent)
        }

        loadViewMode()
    }

    override fun onResume() {
        super.onResume()
        loadViewMode()
    }

    private fun loadViewMode() {
        lifecycleScope.launch {
            try {
                val meResp = repo.getMe()
                if (meResp.isSuccessful) {
                    val me = meResp.body()

                    binding.tvName.text =
                        listOfNotNull(me?.firstName, me?.lastName).joinToString(" ").ifBlank { "Korisnik" }

                    binding.tvUniFac.text =
                        listOfNotNull(me?.universityName, me?.facultyName).joinToString("  ")


                    val imageUrl = me?.profileImageUrl?.let {
                        "http://192.168.1.7:5050$it" // ana IP
                    }

                    Glide.with(this@PreferencesViewActivity)
                        .load(imageUrl)
                        .error(R.drawable.user_image)
                        .placeholder(R.drawable.user_image)
                        .circleCrop()
                        .into(binding.ivUserAvatar)

                    Glide.with(this@PreferencesViewActivity)
                        .load(imageUrl)
                        .error(R.drawable.account_pic)
                        .placeholder(R.drawable.account_pic)
                        .circleCrop()
                        .into(binding.headerBlock.profileImage)

                }

                val myIdsResp = repo.getMyOptionIds()
                if (myIdsResp.isSuccessful) {
                    val ids = myIdsResp.body().orEmpty()
                    selectedOptionIds.clear()
                    selectedOptionIds.addAll(ids)
                    Log.d("PrefsView", "Selected ids=$selectedOptionIds")
                }

                val categories: List<CategoryDto> = repo.getAllCategories()

                val categoriesWithOptions = categories.map { cat ->
                    async {
                        val options = if (cat.options.isNullOrEmpty())
                            repo.getOptionsByCategory(cat.id)
                        else cat.options
                        cat to options
                    }
                }.awaitAll()

                renderViewMode(categoriesWithOptions)

            } catch (e: Exception) {
                Log.e("PrefsView", "Greska: ", e)
                Toast.makeText(this@PreferencesViewActivity, "Greška: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderViewMode(
        categoriesWithOptions: List<Pair<CategoryDto, List<com.example.start.shared.data_classes.dtos.OptionDto>>>
    ) {
        binding.sectionsContainer.removeAllViews()
        val inflater = layoutInflater

        categoriesWithOptions.forEach { (category, options) ->
            val chosen = options.filter { selectedOptionIds.contains(it.id) }
            if (chosen.isEmpty()) return@forEach

            val sectionBinding = ViewPrefSectionBinding.inflate(inflater, binding.sectionsContainer, false)
            sectionBinding.tvSectionTitle.text = category.name
            sectionBinding.chipGroup.removeAllViews()

            chosen.forEach { option ->
                val chip = Chip(this).apply {
                    text = option.name

                    isCheckable = false
                    isClickable = false
                    isFocusable = false

                    chipBackgroundColor = resources.getColorStateList(R.color.pref_chip_view_bg, null)
                    setTextColor(resources.getColorStateList(R.color.pref_chip_text, null))
                    chipStrokeColor = resources.getColorStateList(R.color.pref_chip_stroke, null)
                    chipStrokeWidth = 2f
                    chipCornerRadius = 999f
                }
                sectionBinding.chipGroup.addView(chip)
            }

            binding.sectionsContainer.addView(sectionBinding.root)
        }
    }
}