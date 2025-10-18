package com.example.ecoeatsreboot.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ecoeatsreboot.R
import com.example.ecoeatsreboot.databinding.ItemRecipeBinding
import com.example.ecoeatsreboot.models.Recipe
class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit,
    private val onSaveClick: (Recipe) -> Unit,
    private val onLongClick: ((Recipe) -> Unit)? = null
) : ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder>(RecipeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            binding.tvRecipeTitle.text = recipe.title
            binding.tvIngredientCount.text = "${recipe.ingredients.size} ingredients"
            binding.tvTime.text = "${recipe.prepTime ?: "N/A"} • ${recipe.cookTime ?: "N/A"}"

            // Load image
            if (!recipe.imageUrl.isNullOrBlank()) {
                Glide.with(binding.root.context)
                    .load(recipe.imageUrl)
                    .placeholder(R.drawable.ic_recipe_placeholder)
                    .error(R.drawable.ic_recipe_placeholder)
                    .into(binding.ivRecipeImage)
            } else {
                binding.ivRecipeImage.setImageResource(R.drawable.ic_recipe_placeholder)
            }

            // Save button
            if (recipe.isSaved) {
                binding.btnSave.setImageResource(R.drawable.ic_bookmark_filled)
            } else {
                binding.btnSave.setImageResource(R.drawable.ic_bookmark_outline)
            }

            binding.root.setOnClickListener {
                onRecipeClick(recipe)
            }

            binding.btnSave.setOnClickListener {
                onSaveClick(recipe)
            }

            binding.root.setOnLongClickListener {
                onLongClick?.invoke(recipe)
                true
            }
        }
    }

    class RecipeDiffCallback : DiffUtil.ItemCallback<Recipe>() {
        override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem == newItem
    }
}