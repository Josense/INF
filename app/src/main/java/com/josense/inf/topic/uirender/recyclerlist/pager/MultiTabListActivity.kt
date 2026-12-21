package com.josense.inf.topic.uirender.recyclerlist.pager

import android.os.Bundle
import androidx.core.view.children
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayoutMediator
import com.josense.inf.databinding.LayoutActivityMultiTabListBinding
import timber.log.Timber

class MultiTabListActivity : FragmentActivity() {

    private lateinit var binding: LayoutActivityMultiTabListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LayoutActivityMultiTabListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.viewPager.apply {
            adapter = MultiTabAdapter(this@MultiTabListActivity)
            Timber.d(children.toList().toString())
//            (getChildAt(0) as? RecyclerView)?.apply {
//                layoutManager?.isItemPrefetchEnabled = false
//                setItemViewCacheSize(0)
//            }
        }
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = "Tab ${(position + 1)}"

        }.attach()
        binding.viewPager.setCurrentItem(1, true)
    }
}