package com.example.iffitness.social.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R

class NotificationAdapter(private val notifications: MutableList<Notification>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userIcon: ImageView = view.findViewById(R.id.userIcon)
        val username: TextView = view.findViewById(R.id.username)
        val notificationTime: TextView = view.findViewById(R.id.notificationTime)
        val notificationMessage: TextView = view.findViewById(R.id.notification_message)
        val deleteButton: ImageView = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.social_item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]

        //user icon
        val userIconUri = notification.usericon
        holder.userIcon.setImageURI(null)
        holder.userIcon.setImageURI(userIconUri)

        holder.username.text = notification.username
        holder.notificationTime.text = "${notification.timestamp} min fa"
        holder.notificationMessage.text = notification.type

        // Delete notification on "x" click
        holder.deleteButton.setOnClickListener {
            notifications.removeAt(holder.bindingAdapterPosition)
            notifyItemRemoved(holder.bindingAdapterPosition)
        }

        // Open public profile on image or name click
        val openProfile = View.OnClickListener {
            val fragment = com.example.iffitness.publicProfile.PublicProfileFragment()
            val args = android.os.Bundle()
            args.putString("username", notification.username)
            fragment.arguments = args

            // Find the activity and replace the fragment
            val activity = holder.itemView.context as? androidx.fragment.app.FragmentActivity
            activity?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.fragment_container, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }
        holder.userIcon.setOnClickListener(openProfile)
        holder.username.setOnClickListener(openProfile)
    }

    override fun getItemCount() = notifications.size
}