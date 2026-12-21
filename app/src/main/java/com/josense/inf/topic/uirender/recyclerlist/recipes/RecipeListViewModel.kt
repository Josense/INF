package com.josense.inf.topic.uirender.recyclerlist.recipes

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import timber.log.Timber

@Keep
internal data class Recipe(
    val id: Int,
    val name: String,
    val image: String,
    val cuisine: String,
    val difficulty: String,
    val rating: Double,
    val reviewCount: Int,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
)

@Keep
internal data class RecipeResponse(val recipes: List<Recipe>)

internal interface RecipeApi {
    @GET("recipes?limit=50")
    suspend fun getRecipes(): RecipeResponse
}

internal val recipeApi by lazy {
    Retrofit.Builder()
        .baseUrl("https://dummyjson.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RecipeApi::class.java)
}

internal sealed interface RecipeListState {
    data object Loading : RecipeListState
    data object Error : RecipeListState
    data class Loaded(val recipes: List<Recipe>) : RecipeListState
}

internal class RecipeListViewModel : ViewModel() {
    private val _state = MutableStateFlow<RecipeListState>(RecipeListState.Loading)
    val state = _state.asStateFlow()

    init {
        loadRecipes()
    }

    fun loadRecipes() {
        _state.value = RecipeListState.Loading
        viewModelScope.launch {
            _state.value = try {
                RecipeListState.Loaded(recipeApi.getRecipes().recipes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.w(e, "Failed to load recipes")
                RecipeListState.Error
            }
        }
    }
}
