package com.example.iffitness.profile.friends

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class FriendPageFragment : Fragment() {
    private lateinit var adapter: FriendsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.profile_fragment_friend_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val friends = UserManager.currentUser?.friends ?: mutableListOf()
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewFriends)
        val emptyText = view.findViewById<TextView>(R.id.emptyFriendsText)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = FriendsAdapter(friends.toMutableList()) { friendToRemove ->
            UserManager.currentUser?.friends?.remove(friendToRemove)
            val updatedFriends = UserManager.currentUser?.friends ?: mutableListOf()
            adapter.updateFriends(updatedFriends)
            emptyText.visibility = if (updatedFriends.isEmpty()) View.VISIBLE else View.GONE
        }
        recyclerView.adapter = adapter

        emptyText.visibility = if (friends.isEmpty()) View.VISIBLE else View.GONE
    }
}