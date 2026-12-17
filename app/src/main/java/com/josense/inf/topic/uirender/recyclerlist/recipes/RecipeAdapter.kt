package com.josense.inf.topic.uirender.recyclerlist.recipes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.error
import com.josense.inf.R

internal class RecipeAdapter(private val onClick: (Recipe) -> Unit) :
    ListAdapter<Recipe, RecipeAdapter.RecipeHolder>(RecipeDiff) {

    init {
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return RecipeHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    class RecipeHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image = view.findViewById<ImageView>(R.id.recipe_image)
        private val name = view.findViewById<TextView>(R.id.recipe_name)
        private val category = view.findViewById<TextView>(R.id.recipe_category)
        private val rating = view.findViewById<TextView>(R.id.recipe_rating)
        private val duration = view.findViewById<TextView>(R.id.recipe_duration)
        private val servings = view.findViewById<TextView>(R.id.recipe_servings)
        private val calories = view.findViewById<TextView>(R.id.recipe_calories)

        fun bind(recipe: Recipe, onClick: (Recipe) -> Unit) {
            val context = itemView.context
            image.load(recipe.image) { error(R.drawable.inf_empty) }
            name.text = recipe.name
            val difficulty = when (recipe.difficulty) {
                "Easy" -> context.getString(R.string.recipe_easy)
                "Medium" -> context.getString(R.string.recipe_medium)
                "Hard" -> context.getString(R.string.recipe_hard)
                else -> recipe.difficulty
            }
            category.text = context.getString(R.string.recipe_category, recipe.cuisine, difficulty)
            rating.text = context.getString(R.string.recipe_rating, recipe.rating, recipe.reviewCount)
            val minutes = recipe.prepTimeMinutes + recipe.cookTimeMinutes
            duration.text = context.getString(R.string.recipe_duration, minutes)
            servings.text = context.getString(R.string.recipe_servings, recipe.servings)
            calories.text = context.getString(R.string.recipe_calories, recipe.caloriesPerServing)
            itemView.setOnClickListener { onClick(recipe) }
        }
    }

    private object RecipeDiff : DiffUtil.ItemCallback<Recipe>() {
        override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem == newItem
    }
}
