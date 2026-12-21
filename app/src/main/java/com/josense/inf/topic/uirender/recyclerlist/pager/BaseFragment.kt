package com.josense.inf.topic.uirender.recyclerlist.pager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import timber.log.Timber

open class BaseFragment: Fragment() {
    private val name: String by lazy {
        "Tab ${arguments?.getInt("tab")} ${this::class.simpleName}"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("$name onCreate")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = super.onCreateView(inflater, container, savedInstanceState)
        Timber.d("$name onCreateView")
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Timber.d("$name onViewCreated")
    }

    override fun onStart() {
        super.onStart()
        Timber.d("$name onStart")
    }

    override fun onResume() {
        super.onResume()
        Timber.d("$name onResume")
    }

    override fun onStop() {
        super.onStop()
        Timber.d("$name onStop")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Timber.d("$name onDestroyView")
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("$name onDestroy")
    }
}