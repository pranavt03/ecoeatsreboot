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
import com.example.ecoeatsreboot.R
import com.example.ecoeatsreboot.adapters.RecipeAdapter
import com.example.ecoeatsreboot.databinding.FragmentRecipesBinding
import com.example.ecoeatsreboot.models.Recipe
import com.example.ecoeatsreboot.utils.Resource
import com.example.ecoeatsreboot.viewmodels.MainViewModel

class RecipesFragment : Fragment() {

    private var _binding: FragmentRecipesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            onRecipeClick = { recipe ->
                navigateToRecipeDetail(recipe)
            },
            onSaveClick = { recipe ->
                if (recipe.isSaved) {
                    viewModel.unsaveRecipe(recipe)
                    Toast.makeText(requireContext(), "Recipe unsaved", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.saveRecipe(recipe)
                    Toast.makeText(requireContext(), "Recipe saved", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvRecipes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recipeAdapter
        }
    }

    private fun setupObservers() {
        viewModel.recipes.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvRecipes.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    if (result.data.isNullOrEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvRecipes.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvRecipes.visibility = View.VISIBLE
                        recipeAdapter.submitList(result.data)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = result.message ?: "Error loading recipes"
                    Toast.makeText(
                        requireContext(),
                        result.message ?: "Error loading recipes",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBackToHome.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun navigateToRecipeDetail(recipe: Recipe) {
        val action = RecipesFragmentDirections.actionRecipesFragmentToRecipeDetailFragment(recipe)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}