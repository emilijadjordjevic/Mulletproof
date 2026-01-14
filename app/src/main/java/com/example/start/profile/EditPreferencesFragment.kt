package com.example.start.profile

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.start.databinding.FragmentEditPreferencesBinding
import com.example.start.databinding.ViewPrefSectionBinding
import com.example.start.shared.data_classes.dtos.CategoryDto
import com.example.start.shared.data_classes.dtos.OptionDto
import com.google.android.material.chip.Chip
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import androidx.lifecycle.lifecycleScope
import android.widget.Toast
import com.example.start.R
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll

class EditPreferencesFragment : Fragment() {

    private var _binding: FragmentEditPreferencesBinding? = null
    private val binding get() = _binding!!

    private val repo by lazy { UserRepository(RetrofitInstance.api) }
    private val selectedOptionIds = linkedSetOf<Int>()
    private val originalOptionIds = linkedSetOf<Int>()
    private val allChips = mutableListOf<Pair<Int, Chip>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditPreferencesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnClose.setOnClickListener { closeScreen() }
        binding.btnCancel.setOnClickListener { closeScreen() }
        binding.btnSave.setOnClickListener { saveOptions() }

        loadScreen()
    }

    private fun loadScreen() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val meResp = repo.getMe()
                if (meResp.isSuccessful) {
                    val me = meResp.body()

                    binding.tvName.text =
                        listOfNotNull(me?.firstName, me?.lastName)
                            .joinToString(" ")
                            .ifBlank { "Korisnik" }

                    binding.tvUniFac.text =
                        listOfNotNull(me?.universityName, me?.facultyName).joinToString(" • ")
                    val fullUrl = RetrofitInstance.BASE_URL + me?.profileImageUrl
                    val raw = me?.profileImageUrl
                    Log.d("PrefsView", "BASE_URL='${RetrofitInstance.BASE_URL}'")
                    Log.d("PrefsView", "profileImageUrl(raw)='$raw'")
                    Log.d("PrefsView", "profileImageUrl(full)='$fullUrl'")
                    com.bumptech.glide.Glide.with(this@EditPreferencesFragment)
                        .load(RetrofitInstance.BASE_URL + me?.profileImageUrl)
                        .placeholder(R.drawable.user_image)
                        .error(R.drawable.user_image)
                        .into(binding.ivUserAvatar)
                }

                val myIdsResp = repo.getMyOptionIds()
                Log.d("Prefs", "ME/OPTIONS code=${myIdsResp.code()} body=${myIdsResp.body()}")
                Log.d("Prefs", "ME/OPTIONS err=${myIdsResp.errorBody()?.string()}")
                if (myIdsResp.isSuccessful) {
                    val ids = myIdsResp.body().orEmpty()
                    Log.d("Prefs", "ME/OPTIONS ids loaded = $ids")
                    originalOptionIds.clear()
                    originalOptionIds.addAll(ids)

                    selectedOptionIds.clear()
                    selectedOptionIds.addAll(ids)
                    Log.d("Prefs", "selectedOptionIds NOW = $selectedOptionIds")
                }

                val categories: List<CategoryDto> = repo.getAllCategories()

                val categoriesWithOptions = categories.map { cat ->
                    async {
                        val options = if (cat.options.isNullOrEmpty())
                            repo.getOptionsByCategory(cat.id)
                        else
                            cat.options

                        Log.d("Prefs", "CATEGORY ${cat.id} ${cat.name}")
                        options.forEach {
                            Log.d("Prefs", "→ option name=${it.name} id=${it.id}")
                        }

                        Pair(cat, options)
                    }
                }.awaitAll()

                renderCategories(categoriesWithOptions)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Greška: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun saveOptions() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val ids = selectedOptionIds.toList()
                binding.btnSave.isEnabled = false

                Log.d("Prefs", "SAVE sending ids=$ids")
                val resp = repo.replaceMyOptions(ids)
                if (resp.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        resp.body()?.message ?: "Sačuvano.",
                        Toast.LENGTH_SHORT
                    ).show()
                    originalOptionIds.clear()
                    originalOptionIds.addAll(ids)
                    requireActivity().finish()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Neuspešno: ${resp.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Greška: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSave.isEnabled = true
            }
        }
    }

    private fun renderCategories(
        categoriesWithOptions: List<Pair<CategoryDto, List<com.example.start.shared.data_classes.dtos.OptionDto>>>
    ) {
        binding.sectionsContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        allChips.clear()

        categoriesWithOptions.forEach { (category, options) ->
            val sectionBinding =
                ViewPrefSectionBinding.inflate(inflater, binding.sectionsContainer, false)

            sectionBinding.tvSectionTitle.text = category.name
            sectionBinding.chipGroup.removeAllViews()

            options.forEach { option ->
                val chip = Chip(requireContext()).apply {
                    text = option.name
                    isCheckable = true
                    isCheckedIconVisible = true
                    chipStrokeWidth = 2f
                    isChipIconVisible = false
                    isChecked = selectedOptionIds.contains(option.id)

                    chipBackgroundColor = resources.getColorStateList(R.color.pref_chip_bg, null)
                    setTextColor(resources.getColorStateList(R.color.pref_chip_text, null))
                    chipStrokeColor = resources.getColorStateList(R.color.pref_chip_stroke, null)
                    chipStrokeWidth = 2f
                    chipCornerRadius = 999f

                    isChecked = selectedOptionIds.contains(option.id)
                }

                allChips.add(option.id to chip)

                chip.setOnCheckedChangeListener(null)
                chip.isChecked = selectedOptionIds.contains(option.id)
                chip.setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedOptionIds.add(option.id)
                    else selectedOptionIds.remove(option.id)

                    Log.d("Prefs", "selectedOptionIds=$selectedOptionIds")
                }

                sectionBinding.chipGroup.addView(chip)
            }

            binding.sectionsContainer.addView(sectionBinding.root)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun closeScreen() {
        requireActivity().finish()
    }

    private fun cancelChanges() {
        selectedOptionIds.clear()
        selectedOptionIds.addAll(originalOptionIds)

        refreshAllChips()

        Toast.makeText(requireContext(), "Vraćeno na sačuvane preference.", Toast.LENGTH_SHORT).show()
    }

    private fun refreshAllChips() {
        allChips.forEach { (optionId, chip) ->
            val shouldBeChecked = selectedOptionIds.contains(optionId)
            if (chip.isChecked != shouldBeChecked) {
                chip.isChecked = shouldBeChecked
            }
        }
    }
}