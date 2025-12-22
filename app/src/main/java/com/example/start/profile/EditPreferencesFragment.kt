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
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll

class EditPreferencesFragment : Fragment() {

    private var _binding: FragmentEditPreferencesBinding? = null
    private val binding get() = _binding!!

    private val repo by lazy { UserRepository(RetrofitInstance.api) }
    private val selectedOptionIds = linkedSetOf<Int>()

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

//        showFakeData()
        binding.btnClose.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.btnCancel.setOnClickListener { parentFragmentManager.popBackStack() }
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
                }

                val myIdsResp = repo.getMyOptionIds()
                if (myIdsResp.isSuccessful) {
                    selectedOptionIds.clear()
                    selectedOptionIds.addAll(myIdsResp.body().orEmpty())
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
                Toast.makeText(requireContext(), "Sending: $ids", Toast.LENGTH_SHORT).show()
                Log.d("Prefs", "SAVE sending ids=$ids")
                val resp = repo.replaceMyOptions(ids)
                if (resp.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        resp.body()?.message ?: "Sačuvano.",
                        Toast.LENGTH_SHORT
                    ).show()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Neuspešno: ${resp.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Greška: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderCategories(categoriesWithOptions: List<Pair<CategoryDto, List<com.example.start.shared.data_classes.dtos.OptionDto>>>) {
        binding.sectionsContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())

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

                    setOnClickListener {
//                        Log.d("Prefs", "CLICK optionId=${option.id} BEFORE isChecked=$isChecked")
//
//                        isChecked = !isChecked
//
//                        Log.d("Prefs", "CLICK optionId=${option.id} AFTER isChecked=$isChecked")
//
//                        if (isChecked) selectedOptionIds.add(option.id)
//                        else selectedOptionIds.remove(option.id)
//
                        if (isChecked) selectedOptionIds.add(option.id)
                        else selectedOptionIds.remove(option.id)

                        Log.d("Prefs", "selectedOptionIds=$selectedOptionIds")
                    }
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
}