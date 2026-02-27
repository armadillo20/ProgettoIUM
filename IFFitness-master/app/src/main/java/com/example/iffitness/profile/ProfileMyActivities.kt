package com.example.iffitness.profile

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.social.Comment
import com.example.iffitness.social.Post
import com.example.iffitness.social.PostAdapter
import com.example.iffitness.social.SinglePostFragment

class ProfileMyActivities : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: PostAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.social_fragment_home, container, false)

        // Inizializziamo il RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewHomeSocial)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Username dell'utente corrente
        val username = UserManager.currentUser?.username ?: "admin"

        // Get posts of the logged-in user
        val userPosts = UserManager.getUser(username)?.postList ?: emptyList()

        // Crea l'adapter con i dati filtrati
        postAdapter = PostAdapter(
            userPosts.toMutableList(),
            { postClicked ->
                val detailFragment = SinglePostFragment.newInstance(postClicked)
                requireActivity().supportFragmentManager.beginTransaction()
                    .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null)
                    .commit()
            },
            isPersonalProfile = true
        )

        recyclerView.adapter = postAdapter
        return view
    }
}