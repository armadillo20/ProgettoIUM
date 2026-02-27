// File: app/src/main/java/com/example/iffitness/riepilogo_settimanale/WeeklySummaryFragment.kt
package com.example.iffitness.sfide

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
import com.example.iffitness.discipline.Chart

class WeeklySummaryFragment : Fragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.weeklySummaryRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Ottieni goals e charts dell'utente
        val currentUser = UserManager.currentUser
        val goalsBySport = currentUser?.goals?.groupBy { it.sport } ?: emptyMap()
        val disciplineCharts = currentUser?.charts ?: emptyList()

        // Trova tutti gli sport con almeno un goal o almeno un chart
        val sportsWithGoals = goalsBySport.filter { it.value.isNotEmpty() }.keys
        val sportsWithCharts = disciplineCharts.map { it.sport }.toSet()
        val sports = (sportsWithGoals + sportsWithCharts).toSet().toList()

        // Passa solo questi sport all'adapter
        val adapter = WeeklySummaryAdapter(sports, goalsBySport, disciplineCharts)
        recyclerView.adapter = adapter
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.weekly_summary_fragment, container, false)
    }
}