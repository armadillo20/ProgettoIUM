package com.example.iffitness.sfide

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class ChallengeAdapter(
    private val allChallenges: List<Challenge_class>,
    private val onChallengeHidden: (() -> Unit)? = null // callback opzionale
) : RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder>() {

    private val challenges: List<Challenge_class>
        get() {
            val currentUser = UserManager.currentUser
            val hidden = currentUser?.hiddenChallenges ?: emptyList()
            return allChallenges.filter { it.nome !in hidden }
        }

    class ChallengeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val challengeName: TextView = view.findViewById(R.id.challengeName)
        val challengeDays: TextView = view.findViewById(R.id.challengeDays)
        val deleteButton: ImageView = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChallengeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.challenges_item_challenge, parent, false)
        return ChallengeViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: ChallengeViewHolder, position: Int) {
        val challenge = challenges[position]
        holder.challengeName.text = challenge.nome
        holder.challengeDays.text = "Giorni rimanenti: ${challenge.giorniRimanenti()}"

        val currentUser = UserManager.currentUser
        val qualcunoHaCompletato = challenge.progressiUtenti.values.any { it >= challenge.parametroExtra }
        if (currentUser != null &&
            challenge.partecipanti.any { it.username == currentUser.username } &&
            qualcunoHaCompletato
        ) {
            holder.deleteButton.visibility = View.VISIBLE
        } else {
            holder.deleteButton.visibility = View.GONE
        }

        holder.deleteButton.setOnClickListener {
            if (currentUser != null) {
                if (currentUser.hiddenChallenges == null) currentUser.hiddenChallenges = mutableListOf()
                if (!currentUser.hiddenChallenges!!.contains(challenge.nome)) {
                    currentUser.hiddenChallenges!!.add(challenge.nome)
                }
                notifyDataSetChanged()
                onChallengeHidden?.invoke() // notifica la rimozione
            }
        }

        val globalIndex = ChallengesGlobal.getChallenges().indexOf(challenge)
        holder.itemView.setOnClickListener {
            val fragment = ChallengeDetailsFragment()
            val args = Bundle()
            args.putInt("challengeIndex", globalIndex)
            fragment.arguments = args

            (holder.itemView.context as? androidx.fragment.app.FragmentActivity)?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.fragment_container, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }
    }

    override fun getItemCount(): Int = challenges.size
}