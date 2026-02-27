package com.example.iffitness.social

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.profile.ProfileFragment
import com.example.iffitness.publicProfile.PublicProfileFragment

class CommentsAdapter(
    private val activity: AppCompatActivity,
    private val commenti: List<Comment>,
    private val onProfileClick: () -> Unit
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nomeUtente: TextView = itemView.findViewById(R.id.nomeUtente)
        val testoCommento: TextView = itemView.findViewById(R.id.testoCommento)
        val immagineUtente: ImageView = itemView.findViewById(R.id.immagineUtente)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.social_item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val commento = commenti[position]
        holder.nomeUtente.text = commento.getNomeUtente()
        holder.testoCommento.text = commento.getTesto()
        val iconUri = commento.getUserIcon()
        holder.immagineUtente.setImageURI(null)
        holder.immagineUtente.setImageURI(iconUri)

        val openProfile: (View) -> Unit = {
            onProfileClick() // Dismiss the bottom sheet

            val currentUser = UserManager.currentUser
            if (currentUser != null && commento.getNomeUtente() == currentUser.username) {
                // Open personal profile (no bundle needed)
                val fragment = ProfileFragment()
                activity.supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            } else {
                // Open public profile and pass username in bundle
                val fragment = PublicProfileFragment()
                val args = Bundle()
                args.putString("username", commento.getNomeUtente())
                fragment.arguments = args
                activity.supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }
        holder.nomeUtente.setOnClickListener(openProfile)
        holder.immagineUtente.setOnClickListener(openProfile)
    }

    override fun getItemCount() = commenti.size
}