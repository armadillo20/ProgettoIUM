package com.example.iffitness.discipline

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.SportManager

class SportsAdapter(
    private val context: Context,
    private var sports: List<String>,
    private var activitiesBySport: Map<String, List<Activity>>,
    private var graphicsBySport: Map<String, List<Chart>>,
) : RecyclerView.Adapter<SportsAdapter.SportViewHolder>() {

    class SportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sportTitle: TextView = view.findViewById(R.id.sportTitle)
        val activitiesNumber: TextView = view.findViewById(R.id.activitiesNumber)
        val chartsNumber: TextView = view.findViewById(R.id.chartsNumber)
        val sportIcon: ImageView = view.findViewById(R.id.sportIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.discipline_item_sport, parent, false)
        return SportViewHolder(view)
    }

    override fun onBindViewHolder(holder: SportViewHolder, position: Int) {
        val sport = sports[position]
        val activities = activitiesBySport[sport] ?: emptyList()
        val graphs = graphicsBySport[sport] ?: emptyList()

        holder.sportTitle.text = sport
        holder.activitiesNumber.text = "Attività registrate: ${activities.size}"
        holder.chartsNumber.text = "Grafici creati: ${graphs.size}"

        val sportIconResId = SportManager.sports[sport]?.imageIconResId ?: R.drawable.ic_attivita
        holder.sportIcon.setImageResource(sportIconResId)


        holder.itemView.setOnClickListener {
            val fragment = SportDetailsFragment.newInstance(sport, activities, graphs)
            val activity = context as? AppCompatActivity
            activity?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.fragment_container, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }
    }

    override fun getItemCount(): Int = sports.size

    fun updateData(
        newSports: List<String>,
    ) {
        sports = newSports
        notifyDataSetChanged()
    }
}