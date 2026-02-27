package com.example.iffitness.publicProfile

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.social.PostAdapter
import com.example.iffitness.social.SinglePostFragment

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class PublicProfileMyActivities : Fragment() {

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


        // Get username from arguments (default to "admin" if not present)
        val username = arguments?.getString("username") ?: "admin"
        val userPosts = UserManager.getUser(username)?.postList ?: emptyList()

        // Crea l'adapter con i dati filtrati
        postAdapter = PostAdapter(userPosts.toMutableList(), { postClicked ->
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
        })

        recyclerView.adapter = postAdapter
        return view
    }

    // Se vuoi passare l'username come parametro al fragment
    private fun getTargetUsername(): String {
        return arguments?.getString("username") ?: "admin" // Default username
    }
}