package com.example.iffitness.social

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class  SearchFragment : Fragment(R.layout.social_fragment_user_search) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UserSearchAdapter
    private var users = UserManager.getUsers().take(6).toMutableList()

    companion object {
        fun newInstance(query: String): SearchFragment {
            val fragment = SearchFragment()
            val args = Bundle()
            args.putString("query", query)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Randomizzazione ordine utenti di base mostrati
        users.shuffle()

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Quando un utente viene cliccato, sostituisci il fragment corrente con il PublicProfileFragment,
        // passo all'adapter questa lambda function
        adapter = UserSearchAdapter(users) { user ->
            val fragment = com.example.iffitness.publicProfile.PublicProfileFragment()
            val args = Bundle()
            args.putString("username", user.username)
            fragment.arguments = args
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter

        val initialQuery = arguments?.getString("query") ?: ""
        filterUsers(initialQuery)
    }
    fun updateQuery(query: String) {
        filterUsers(query)
    }

    private fun filterUsers(query: String) {
        val filtered = if (query.isEmpty()) users
        else users.filter { it.username.contains(query, ignoreCase = true) }
        adapter.updateList(filtered)
    }
}