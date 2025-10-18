package com.example.ecoeatsreboot.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.ecoeatsreboot.R
import com.example.ecoeatsreboot.adapters.IngredientGridAdapter
import com.example.ecoeatsreboot.databinding.FragmentHomeBinding
import com.example.ecoeatsreboot.utils.Constants
import com.example.ecoeatsreboot.viewmodels.MainViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var ingredientAdapter: IngredientGridAdapter

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            navigateToScanner()
        } else {
            Toast.makeText(requireContext(), "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        ingredientAdapter = IngredientGridAdapter { ingredient ->
            viewModel.addIngredient(ingredient)
        }

        binding.rvIngredients.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = ingredientAdapter
        }

        ingredientAdapter.submitList(Constants.COMMON_INGREDIENTS)
    }

    private fun setupObservers() {
        viewModel.selectedIngredients.observe(viewLifecycleOwner) { ingredients ->
            updateSelectedIngredientsChips(ingredients)
            binding.btnGenerateRecipes.isEnabled = ingredients.isNotEmpty()
        }

        viewModel.dietaryRestrictions.observe(viewLifecycleOwner) { restrictions ->
            binding.tvRestrictions.text = if (restrictions.isEmpty()) {
                "No dietary restrictions set"
            } else {
                "Restrictions: ${restrictions.joinToString(", ")}"
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnScanIngredient.setOnClickListener {
            checkCameraPermissionAndNavigate()
        }

        binding.btnGenerateRecipes.setOnClickListener {
            viewModel.generateRecipes()
            findNavController().navigate(R.id.action_homeFragment_to_recipesFragment)
        }

        binding.btnSetRestrictions.setOnClickListener {
            showDietaryRestrictionsDialog()
        }

        binding.btnClearIngredients.setOnClickListener {
            viewModel.clearIngredients()
        }
    }

    private fun checkCameraPermissionAndNavigate() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                navigateToScanner()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun navigateToScanner() {
        findNavController().navigate(R.id.action_homeFragment_to_scannerFragment)
    }

    private fun updateSelectedIngredientsChips(ingredients: List<String>) {
        binding.chipGroupSelected.removeAllViews()

        ingredients.forEach { ingredient ->
            val chip = Chip(requireContext()).apply {
                text = ingredient
                isCloseIconVisible = true
                setOnCloseIconClickListener {
                    viewModel.removeIngredient(ingredient)
                }
            }
            binding.chipGroupSelected.addView(chip)
        }

        binding.tvSelectedCount.text = "Selected: ${ingredients.size}"
    }

    private fun showDietaryRestrictionsDialog() {
        val restrictions = Constants.DIETARY_RESTRICTIONS
        val currentRestrictions = viewModel.dietaryRestrictions.value ?: emptyList()
        val checkedItems = BooleanArray(restrictions.size) { i ->
            restrictions[i] in currentRestrictions
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Dietary Restrictions")
            .setMultiChoiceItems(
                restrictions.toTypedArray(),
                checkedItems
            ) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Apply") { _, _ ->
                val selected = restrictions.filterIndexed { index, _ ->
                    checkedItems[index]
                }
                viewModel.updateDietaryRestrictions(selected)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}