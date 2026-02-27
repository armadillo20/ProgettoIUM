package com.example.iffitness.social.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import kotlin.invoke

class FriendRequestAdapter(
    private val friendRequests: MutableList<FriendRequest>,
    private val onListChanged: (() -> Unit)? = null
):
    RecyclerView.Adapter<FriendRequestAdapter.FriendRequestViewHolder>() {
    class FriendRequestViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userIconImgView: ImageView = itemView.findViewById(R.id.userIconFriendRequest)
        val userNameTextView: TextView = itemView.findViewById(R.id.userNameFriendRequest)
        val acceptButton: TextView = itemView.findViewById(R.id.acceptButtonFriendRequest)
        val deleteButton: ImageView = itemView.findViewById(R.id.deleteButtonFriendRequest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendRequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.social_item_friend_request, parent, false)
        return FriendRequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: FriendRequestViewHolder, position: Int) {
        val friendRequest = friendRequests[position]

        // Set user icon
        val userIconUri = friendRequest.getUserIcon()
        holder.userIconImgView.setImageURI(null)
        holder.userIconImgView.setImageURI(userIconUri)

        // Set user name
        holder.userNameTextView.text = friendRequest.getUserName()

        // Open public profile on image or name click
        val openProfile = View.OnClickListener {
            val fragment = com.example.iffitness.publicProfile.PublicProfileFragment()
            val args = android.os.Bundle()
            args.putString("username", friendRequest.getUserName())
            fragment.arguments = args

            // Find the activity and replace the fragment
            val activity = holder.itemView.context as? androidx.fragment.app.FragmentActivity
            activity?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.fragment_container, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }
        holder.userIconImgView.setOnClickListener(openProfile)
        holder.userNameTextView.setOnClickListener(openProfile)

        // Accept button
        holder.acceptButton.setOnClickListener {
            val currentUser = UserManager.currentUser
            val senderUser = UserManager.getUser(friendRequest.getUserName())
            if (currentUser != null && senderUser != null) {
                // Use existing lists, or initialize only if null
                val currentFriends = currentUser.friends ?: mutableListOf<String>().also { currentUser.friends = it }
                val senderFriends = senderUser.friends ?: mutableListOf<String>().also { senderUser.friends = it }

                if (!currentFriends.contains(senderUser.username)) {
                    currentFriends.add(senderUser.username)
                }
                if (!senderFriends.contains(currentUser.username)) {
                    senderFriends.add(currentUser.username)
                }
                // Remove the friend request from current user's list
                friendRequests.removeAt(holder.bindingAdapterPosition)
                notifyItemRemoved(holder.bindingAdapterPosition)
                onListChanged?.invoke()
            }
        }


        // Delete notification on "x" click
        holder.deleteButton.setOnClickListener {
            friendRequests.removeAt(holder.bindingAdapterPosition)
            notifyItemRemoved(holder.bindingAdapterPosition)
            onListChanged?.invoke() // Notify fragment to update button visibility
        }

    }

    override fun getItemCount() = friendRequests.size

}