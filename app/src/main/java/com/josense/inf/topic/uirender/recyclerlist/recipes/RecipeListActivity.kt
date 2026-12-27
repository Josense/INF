package com.josense.inf.topic.uirender.recyclerlist.recipes

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toolbar
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_DRAGGING
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_SETTLING
import com.josense.inf.R
import com.josense.inf.ui.exposure.trackExposuresOnEvents
import kotlinx.coroutines.launch

class RecipeListActivity : ComponentActivity() {
    private val viewModel by viewModels<RecipeListViewModel>()
    private var detailsDialog: AlertDialog? = null

    val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            val state = when (newState) {
                SCROLL_STATE_IDLE -> "IDLE"
                SCROLL_STATE_DRAGGING -> "DRAGGING"
                SCROLL_STATE_SETTLING -> "SETTLING"
                else -> "UNKNOWN"
            }
            Log.d("Scroll", "newState: $state")
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        setContentView(R.layout.layout_activity_recipe_list)

        findViewById<Toolbar>(R.id.recipe_toolbar).setNavigationOnClickListener { finish() }
        val count = findViewById<TextView>(R.id.recipe_count)
        val list = findViewById<RecyclerView>(R.id.recipe_list)
        val adapter = RecipeAdapter(::showRecipe)
        list.adapter = adapter
        list.trackExposuresOnEvents(
            owner = this,
            threshold = 0.5f,
            itemKey = { position -> adapter.currentList.getOrNull(position)?.id },
        ) { id, position, ratio ->
            Log.d("RecipeExposure", "id=$id position=$position visible=${ratio * 100}%")
        }

        list.addOnScrollListener(scrollListener)

        val loading = findViewById<View>(R.id.recipe_loading)
        val message = findViewById<TextView>(R.id.recipe_message)
        val retry = findViewById<Button>(R.id.recipe_retry)
        retry.setOnClickListener { viewModel.loadRecipes() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    val recipes = (state as? RecipeListState.Loaded)?.recipes.orEmpty()
                    val showMessage = state !is RecipeListState.Loading && recipes.isEmpty()
                    loading.isVisible = state is RecipeListState.Loading
                    message.isVisible = showMessage
                    retry.isVisible = showMessage
                    message.setText(
                        if (state is RecipeListState.Error) R.string.recipe_error else R.string.recipe_empty
                    )
                    count.isVisible = recipes.isNotEmpty()
                    count.text = getString(R.string.recipe_count, recipes.size)
                    adapter.submitList(recipes)
                }
            }
        }
    }

    private fun showRecipe(recipe: Recipe) {
        val steps = recipe.instructions.mapIndexed { index, step -> "${index + 1}. $step" }
        val details = getString(
            R.string.recipe_details,
            recipe.ingredients.joinToString(" · "),
            steps.joinToString("\n\n"),
        )
        detailsDialog = AlertDialog.Builder(this)
            .setTitle(recipe.name)
            .setMessage(details)
            .setPositiveButton(android.R.string.ok, null)
            .setOnDismissListener { detailsDialog = null }
            .show()
    }

    override fun onDestroy() {
        detailsDialog?.dismiss()
        findViewById<RecyclerView>(R.id.recipe_list).removeOnScrollListener(scrollListener)
        super.onDestroy()
    }
}
