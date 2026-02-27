package com.example.iffitness.discipline

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager
import kotlin.text.contains

class SportsFragment : Fragment(){

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.discipline_fragment_sports, container, false)

        val recyclerViewSports = view.findViewById<RecyclerView>(R.id.recyclerViewSports)
        val addSportButton = view.findViewById<View>(R.id.AddSport)

        val currentUser = UserManager.currentUser
        val activitiesBySport = currentUser?.activities?.groupBy { it.sport } ?: emptyMap()
        val graphicsBySport = currentUser?.charts?.groupBy { it.sport } ?: emptyMap()

        val sports = currentUser?.sports?.toMutableList() ?: mutableListOf()

        val adapter = SportsAdapter(requireContext(), sports.toMutableList(),
            activitiesBySport.toMutableMap(), graphicsBySport.toMutableMap())
        recyclerViewSports.adapter = adapter
        recyclerViewSports.layoutManager = LinearLayoutManager(requireContext())

        addSportButton.setOnClickListener {
            val allSports = SportManager.sports.keys.toList() // Ottieni la lista delle chiavi della mappa sports
            val missingSports = allSports.filter { it !in sports } // Filtra gli sport non presenti

            if (missingSports.isNotEmpty()) {
                val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
                builder.setTitle("Scegli uno sport da aggiungere")
                builder.setItems(missingSports.toTypedArray()) { _, which ->
                    val selectedSport = missingSports[which]
                    currentUser?.sports?.add(selectedSport) // Aggiungi lo sport alla lista dell'utente
                    sports.add(selectedSport) // Aggiungi lo sport alla lista
                    adapter.updateData(sports) // Aggiorna l'adapter
                }
                builder.setNegativeButton("Annulla", null)
                builder.show()
            } else {
                // Mostra un messaggio se non ci sono sport da aggiungere
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setMessage("Tutti gli sport sono già presenti.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }

        return view
    }
}