package com.example.iffitness.sfide
import android.util.Log
import com.example.iffitness.R
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.UserManager
import com.example.iffitness.social.notifications.Notification
import kotlin.collections.get

class UserAdapter(
    private val users: MutableList<UserManager.User>,
    private val partecipanti: List<UserManager.User>,
    private val onUserAdded: (UserManager.User) -> Unit,
    private val challenge: Challenge_class
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.username)
        val userImage: ImageView = view.findViewById(R.id.userImage)
        val addIcon: ImageView = view.findViewById(R.id.addIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.challenges_item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.username.text = user.username
        holder.addIcon.visibility = View.VISIBLE

        // Gestione icona utente
        holder.userImage.setImageURI(null)
        holder.userImage.setImageURI(user.userIcon)
        if (user.userIcon == null) {
            holder.userImage.setImageResource(R.drawable.ic_sfide)
        }

        holder.itemView.setOnClickListener {
            onUserAdded(user)

            if (position >= 0 && position < users.size) {
                users.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, users.size)
            }
        }
    }

    override fun getItemCount(): Int = users.size
}