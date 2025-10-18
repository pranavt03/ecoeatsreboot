package com.example.ecoeatsreboot.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.ecoeatsreboot.R
import com.example.ecoeatsreboot.FragmentRecipeDetailBinding
import com.example.ecoeatsreboot.viewmodels.MainViewModel

class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private val args: RecipeDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupClickListeners()
    }

    private fun setupUI() {
        val recipe = args.recipe

        binding.tvRecipeTitle.text = recipe.title

        // Load image
        if (!recipe.imageUrl.isNullOrBlank()) {
            Glide.with(requireContext())
                .load(recipe.imageUrl)
                .placeholder(R.drawable.ic_recipe_placeholder)
                .error(R.drawable.ic_recipe_placeholder)
                .into(binding.ivRecipeImage)
        }

        // Recipe info
        binding.tvPrepTime.text = "Prep: ${recipe.prepTime ?: "N/A"}"
        binding.tvCookTime.text = "Cook: ${recipe.cookTime ?: "N/A"}"
        binding.tvServings.text = "Servings: ${recipe.servings ?: "N/A"}"

        // Ingredients
        val ingredientsText = recipe.ingredients.joinToString("\n") { "• $it" }
        binding.tvIngredients.text = ingredientsText

        // Instructions
        val instructionsText = recipe.instructions.mapIndexed { index, instruction ->
            "${index + 1}. $instruction"
        }.joinToString("\n\n")
        binding.tvInstructions.text = instructionsText

        // Save button state
        updateSaveButton(recipe.isSaved)
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSave.setOnClickListener {
            val recipe = args.recipe
            if (recipe.isSaved) {
                viewModel.unsaveRecipe(recipe)
                updateSaveButton(false)
                Toast.makeText(requireContext(), "Recipe unsaved", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.saveRecipe(recipe)
                updateSaveButton(true)
                Toast.makeText(requireContext(), "Recipe saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateSaveButton(isSaved: Boolean) {
        if (isSaved) {
            binding.btnSave.text = "Unsave Recipe"
            binding.btnSave.setIconResource(R.drawable.ic_bookmark_filled)
        } else {
            binding.btnSave.text = "Save Recipe"
            binding.btnSave.setIconResource(R.drawable.ic_bookmark_outline)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}