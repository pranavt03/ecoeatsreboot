package com.example.ecoeatsreboot.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.ecoeatsreboot.RecipeAdapter
import com.example.ecoeatsreboot.databinding.FragmentSavedRecipesBinding
import com.example.ecoeatsreboot.models.Recipe
import com.example.ecoeatsreboot.viewmodels.MainViewModel

class SavedRecipesFragment : Fragment() {

    private var _binding: FragmentSavedRecipesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            onRecipeClick = { recipe ->
                navigateToRecipeDetail(recipe)
            },
            onSaveClick = { recipe ->
                showDeleteConfirmation(recipe)
            },
            onLongClick = { recipe ->
                showDeleteConfirmation(recipe)
            }
        )

        binding.rvSavedRecipes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recipeAdapter
        }
    }

    private fun setupObservers() {
        viewModel.savedRecipes.observe(viewLifecycleOwner) { recipes ->
            if (recipes.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvSavedRecipes.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvSavedRecipes.visibility = View.VISIBLE
                recipeAdapter.submitList(recipes)
            }
        }
    }

    private fun showDeleteConfirmation(recipe: Recipe) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Recipe")
            .setMessage("Are you sure you want to delete this recipe?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteRecipe(recipe)
                Toast.makeText(requireContext(), "Recipe deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToRecipeDetail(recipe: Recipe) {
        val action = SavedRecipesFragmentDirections.actionSavedRecipesFragmentToRecipeDetailFragment(recipe)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}