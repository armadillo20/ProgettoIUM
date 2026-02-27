package com.example.iffitness.sfide

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class RankingAdapter(private val ranking: List<Pair<UserManager.User, Int>>) :
    RecyclerView.Adapter<RankingAdapter.RankingViewHolder>() {

    class RankingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.username)
        val extraParameter: TextView = view.findViewById(R.id.extraParameter)
        val positionNumber: TextView = view.findViewById(R.id.positionNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.challenge_ranking_item, parent, false)
        return RankingViewHolder(view)
    }

    override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
        val (user, extraParameter) = ranking[position]
        holder.username.text = user.username
        holder.extraParameter.text = extraParameter.toString()

        // Imposta il numero di posizione
        holder.positionNumber.text = (position + 1).toString()

        // Gestisci i colori e le dimensioni per i primi tre
        when (position) {
            0 -> { // Primo classificato
                holder.positionNumber.setTextColor(android.graphics.Color.parseColor("#FFD700")) // Oro
                holder.positionNumber.textSize = 24f
            }
            1 -> { // Secondo classificato
                holder.positionNumber.setTextColor(android.graphics.Color.parseColor("#C0C0C0")) // Argento
                holder.positionNumber.textSize = 22f
            }
            2 -> { // Terzo classificato
                holder.positionNumber.setTextColor(android.graphics.Color.parseColor("#CD7F32")) // Bronzo
                holder.positionNumber.textSize = 20f
            }
            else -> { // Altri classificati
                holder.positionNumber.setTextColor(android.graphics.Color.parseColor("#000000")) // Nero
                holder.positionNumber.textSize = 18f
            }
        }
    }

    override fun getItemCount(): Int = ranking.size
}