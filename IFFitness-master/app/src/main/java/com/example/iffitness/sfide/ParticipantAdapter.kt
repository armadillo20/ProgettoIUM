package com.example.iffitness.sfide

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import kotlin.collections.get

class ParticipantAdapter(private val participants: List<UserManager.User>) :
    RecyclerView.Adapter<ParticipantAdapter.ParticipantViewHolder>() {

    class ParticipantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profilePic: ImageView = view.findViewById(R.id.profilePic)
        val username: TextView = view.findViewById(R.id.username)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParticipantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.challenges_item_partecipant, parent, false)
        return ParticipantViewHolder(view)
    }


    override fun onBindViewHolder(holder: ParticipantViewHolder, position: Int) {
        val participant = participants[position]

        // Set the profile image using URI, fallback to default if null
        holder.profilePic.setImageURI(null)
        holder.profilePic.setImageURI(participant.userIcon)
        if (participant.userIcon == null) {
            holder.profilePic.setImageResource(R.drawable.ic_sfide)
        }

        holder.username.text = participant.username
    }

    override fun getItemCount(): Int = participants.size
}