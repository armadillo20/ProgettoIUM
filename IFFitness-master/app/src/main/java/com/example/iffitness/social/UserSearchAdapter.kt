package com.example.iffitness.social

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class UserSearchAdapter(
    private var users: List<UserManager.User>,
    private val onUserClick: (UserManager.User) -> Unit) :
    RecyclerView.Adapter<UserSearchAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val username: TextView = itemView.findViewById(R.id.username)
        val userImage: ImageView = itemView.findViewById(R.id.userImageSearchItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.social_item_user_search, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.username.text = user.username

        val userIconUri = user.userIcon
        holder.userImage.setImageURI(null)
        holder.userImage.setImageURI(userIconUri)

        holder.itemView.setOnClickListener { onUserClick(user) }
    }

    override fun getItemCount() = users.size

    fun updateList(newUsers: List<UserManager.User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}