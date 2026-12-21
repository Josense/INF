package com.josense.inf.topic.uirender.recyclerlist.pager

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MultiTabAdapter(activity: FragmentActivity): FragmentStateAdapter(activity) {
    override fun createFragment(position: Int): Fragment {
        return (if (position == 0) ListFragment() else NormalFragment()).apply {
            arguments = Bundle().apply {
                putInt("tab", position + 1);
            }
        }
    }

    override fun getItemCount(): Int = 10
}