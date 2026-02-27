package com.example.iffitness.obbiettivi

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R

class SportsAdapter(
    private val context: Context,
    private var goalsBySport: MutableMap<String, List<Goal>>,
    private var sports: MutableList<String>
) : RecyclerView.Adapter<SportsAdapter.SportViewHolder>() {

    class SportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.sportTitle)
        val recyclerViewGoals: RecyclerView = view.findViewById(R.id.recyclerViewGoals)
    }

    private val adapters: MutableMap<String, GoalsAdapter> = mutableMapOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.goals_item_sport_goals, parent, false)
        return SportViewHolder(view)
    }

    override fun onBindViewHolder(holder: SportViewHolder, position: Int) {
        val sport = sports[position]
        val goals = goalsBySport[sport] ?: emptyList()

        holder.title.text = sport

        // Configura il RecyclerView interno
        val adapter = adapters[sport] ?: GoalsAdapter(context, goals.toMutableList()).also {
            adapters[sport] = it
        }
        holder.recyclerViewGoals.adapter = adapter
        holder.recyclerViewGoals.layoutManager = LinearLayoutManager(context)

        // Aggiorna i dati dell'adapter
        adapter.updateData(goals.toMutableList())
    }

    override fun getItemCount(): Int = sports.size

    fun updateData(newGoalsBySport: MutableMap<String, List<Goal>>, newSports: MutableList<String>) {
        goalsBySport = newGoalsBySport
        sports = newSports
        notifyDataSetChanged()
    }
}