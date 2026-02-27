package com.example.iffitness.profile.friends

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import android.net.Uri
import androidx.core.net.toUri

class FriendsAdapter(
    private var friends: MutableList<String>,
    private val onRemoveFriend: (String) -> Unit
) : RecyclerView.Adapter<FriendsAdapter.FriendViewHolder>() {

    class FriendViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profileImage: ImageView = itemView.findViewById(R.id.friendProfileImage)
        val nameText: TextView = itemView.findViewById(R.id.friendName)
        val removeBtn: TextView = itemView.findViewById(R.id.btnRemoveFriend)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.profile_item_friend, parent, false)
        return FriendViewHolder(view)
    }

    override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
        val friend = friends[position]
        holder.nameText.text = friend

        // Get the user by username
        val user = UserManager.getUser(friend)
        val context = holder.profileImage.context

        //Set the profile image
        val userIconUri = user?.userIcon
        holder.profileImage.setImageURI(null)
        holder.profileImage.setImageURI(userIconUri)

        // Open public profile on image or name click
        val openProfile = View.OnClickListener {
            val fragment = com.example.iffitness.publicProfile.PublicProfileFragment()
            val args = android.os.Bundle()
            args.putString("username", friend)
            fragment.arguments = args

            // Find the activity and replace the fragment
            val activity = holder.itemView.context as? androidx.fragment.app.FragmentActivity
            activity?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.fragment_container, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }
        holder.profileImage.setOnClickListener(openProfile)
        holder.nameText.setOnClickListener(openProfile)

        holder.removeBtn.setOnClickListener {
            onRemoveFriend(friend)
        }
    }

    fun updateFriends(newFriends: MutableList<String>) {
        friends = newFriends
        notifyDataSetChanged()
    }

    override fun getItemCount() = friends.size
}