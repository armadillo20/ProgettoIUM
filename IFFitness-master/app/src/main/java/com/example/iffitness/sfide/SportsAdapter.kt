package com.example.iffitness.sfide

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R

class SportsAdapter(
    private val sports: List<String>,
    private val challengesBySport: Map<String, List<Challenge_class>>,
    private val onChallengeHidden: (() -> Unit)? = null // callback opzionale
) : RecyclerView.Adapter<SportsAdapter.SportsViewHolder>() {

    class SportsViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sportName: TextView = view.findViewById(R.id.sportName)
        val challengesRecyclerView: RecyclerView = view.findViewById(R.id.challengesRecyclerView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.challenge_ordine_sport, parent, false)
        return SportsViewHolder(view)
    }

    override fun onBindViewHolder(holder: SportsViewHolder, position: Int) {
        val sport = sports[position]
        holder.sportName.text = sport

        val challenges = challengesBySport[sport] ?: emptyList()
        holder.challengesRecyclerView.layoutManager = LinearLayoutManager(holder.itemView.context)
        holder.challengesRecyclerView.adapter = ChallengeAdapter(challenges) {
            onChallengeHidden?.invoke() // propaga la callback
        }
    }

    override fun getItemCount(): Int = sports.size
}