package com.example.ecoeatsreboot.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecoeatsreboot.databinding.ItemIngredientGridBinding
class IngredientGridAdapter(
    private val onIngredientClick: (String) -> Unit
) : ListAdapter<String, IngredientGridAdapter.IngredientViewHolder>(IngredientDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredientViewHolder {
        val binding = ItemIngredientGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IngredientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: IngredientViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class IngredientViewHolder(
        private val binding: ItemIngredientGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(ingredient: String) {
            binding.tvIngredient.text = ingredient
            binding.root.setOnClickListener {
                onIngredientClick(ingredient)
            }
        }
    }

    class IngredientDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String) = oldItem == newItem
        override fun areContentsTheSame(oldItem: String, newItem: String) = oldItem == newItem
    }
}