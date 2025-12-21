package com.example.start

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.start.databinding.FragmentEditPreferencesBinding
import com.example.start.databinding.ViewPrefSectionBinding
import com.google.android.material.chip.Chip

class EditPreferencesFragment : Fragment() {

    private var _binding: FragmentEditPreferencesBinding? = null
    private val binding get() = _binding!!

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

        showFakeData()
    }

    private fun showFakeData() {
        binding.sectionsContainer.removeAllViews()

        val fakeCategories = listOf(
            CategoryDto(
                id = 1,
                name = "Akademska interesovanja",
                options = listOf(
                    OptionDto(1, "Matematika", ""),
                    OptionDto(2, "Informatika", ""),
                    OptionDto(3, "Fizika", "")
                )
            ),
            CategoryDto(
                id = 2,
                name = "Slobodno vreme",
                options = listOf(
                    OptionDto(4, "Sport", ""),
                    OptionDto(5, "Putovanja", ""),
                    OptionDto(6, "Muzika", "")
                )
            )
        )

        val inflater = LayoutInflater.from(requireContext())

        fakeCategories.forEach { category ->
            val sectionBinding =
                ViewPrefSectionBinding.inflate(inflater, binding.sectionsContainer, false)

            sectionBinding.tvSectionTitle.text = category.name

            category.options.forEach { option ->
                val chip = Chip(requireContext()).apply {
                    text = option.name
                    isCheckable = true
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