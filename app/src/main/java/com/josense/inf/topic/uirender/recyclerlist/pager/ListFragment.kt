package com.josense.inf.topic.uirender.recyclerlist.pager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.josense.inf.databinding.LayoutFragmentListBinding
import com.josense.inf.topic.uirender.recyclerlist.recipes.RecipeAdapter
import com.josense.inf.topic.uirender.recyclerlist.recipes.recipeApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

class ListFragment: BaseFragment() {
    private var binding: LayoutFragmentListBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LayoutFragmentListBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mAdapter = RecipeAdapter({})
        binding?.root?.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(requireContext())

        }
        viewLifecycleOwner.lifecycleScope.launch {
            delay(300L.milliseconds)
            val response = recipeApi.getRecipes().recipes
            mAdapter.submitList(response)
            Timber.d("after recipe loaded, size:${response.size}")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
