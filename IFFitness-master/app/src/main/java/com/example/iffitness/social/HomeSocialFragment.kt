package com.example.iffitness.social

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager


class HomeSocialFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private lateinit var searchBar: EditText
    private lateinit var searchBarContainer: LinearLayout
    private var searchFragment: SearchFragment? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.social_fragment_home, container, false)

        // Inizializziamo la barra di ricerca
        searchBar = view.findViewById(R.id.searchBar)
        searchBarContainer = view.findViewById(R.id.searchBarContainerHomeSocial)
        searchBarContainer.visibility = View.VISIBLE  // Assicuriamoci che la barra di ricerca sia visibile

        // Inizializziamo il RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewHomeSocial)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())  // Configura il LayoutManager

        // Ottieni la lista di post da tutti gli utenti, escluso l'utente corrente
        val currentUser = UserManager.currentUser
        val allPosts = UserManager.getUsers()
            .filter { it != currentUser }
            .mapNotNull { it.postList }
            .flatten()

        // Crea l'adapter con i dati (la lista di post)
        postAdapter = PostAdapter(allPosts.toMutableList(), { postClicked ->
            // Sostituisci il fragment con il fragment dei dettagli
            val detailFragment = SinglePostFragment.newInstance(postClicked)
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_right,   // quando entri: il dettaglio entra da destra
                    R.anim.slide_out_left,   // quando esci: la lista va a sinistra (in background)
                    R.anim.slide_in_left,    // quando torni indietro: la lista rientra da sinistra
                    R.anim.slide_out_right   // quando torni indietro: il dettaglio slida via a destra ✅
                )
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit()
        })

        // Imposta l'adapter nel RecyclerView
        recyclerView.adapter = postAdapter

        // Inizializza il fragment per la ricerca
        val searchFragmentContainer = view.findViewById<View>(R.id.searchFragmentContainer)
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                if (query.isNotEmpty()) {
                    recyclerView.visibility = View.GONE
                    searchFragmentContainer.visibility = View.VISIBLE
                    if (searchFragment == null) {
                        searchFragment = SearchFragment.newInstance(query)
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.searchFragmentContainer, searchFragment!!)
                            .commit()
                    } else {
                        searchFragment?.updateQuery(query)
                    }
                } else {
                    recyclerView.visibility = View.VISIBLE
                    searchFragmentContainer.visibility = View.GONE
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return view
    }
}
