package com.example.iffitness.publicProfile

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.iffitness.profile.ProfileMyActivities
import com.example.iffitness.profile.ProfilePersonalInfo

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"


class PublicProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private val args = fragment.arguments
    override fun getItemCount() = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> PublicProfileMyActivities().apply { arguments = args }
            else -> PublicProfilePersonalInfo().apply { arguments = args }
        }
    }
}