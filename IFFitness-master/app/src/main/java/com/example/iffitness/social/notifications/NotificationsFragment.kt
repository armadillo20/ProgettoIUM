package com.example.iffitness.social.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager

class NotificationsFragment : Fragment() {
    private lateinit var notificationAdapter: NotificationAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var recyclerView2: RecyclerView
    private lateinit var showMoreBtn: TextView
    private lateinit var friendRequestSection: View
    private var expanded = false

    fun refreshNotifications() {
        notificationAdapter.notifyDataSetChanged()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.social_fragment_notifications, container, false)

        val notifications = UserManager.currentUser?.notifications ?: mutableListOf()

        // Main notifications
        recyclerView = view.findViewById(R.id.notificationsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)
        notificationAdapter = NotificationAdapter(notifications)
        recyclerView.adapter = notificationAdapter

        // Friend requests section
        friendRequestSection = view.findViewById(R.id.friendRequestSection)
        showMoreBtn = view.findViewById(R.id.showMoreFriendsButton)
        recyclerView2 = view.findViewById(R.id.friendNotificationsRecyclerView)
        recyclerView2.layoutManager = LinearLayoutManager(context)
        recyclerView2.isNestedScrollingEnabled = false

        val friendRequests = UserManager.currentUser?.friendRequests ?: mutableListOf()

        recyclerView2.adapter = FriendRequestAdapter(friendRequests) {
            recyclerView2.post {
                updateFriendRequestSection(friendRequests)
                updateMostraTuttoVisibility()
                updateSectionHeight()
            }
        }

        //setup di base
        recyclerView2.post {
            updateFriendRequestSection(friendRequests)
            updateMostraTuttoVisibility()
            updateSectionHeight()
        }
        showMoreBtn.setOnClickListener {
            expanded = !expanded

            updateSectionHeight()
            recyclerView2.requestLayout()
            recyclerView2.post { updateMostraTuttoVisibility() }
        }

        return view
    }

    //aggiorno visibilità sezione richieste di amicizia
    private fun updateFriendRequestSection(friendRequests: MutableList<*>) {
        if (friendRequests.isEmpty()) {
            friendRequestSection.visibility = View.GONE
        } else {
            friendRequestSection.visibility = View.VISIBLE
            updateMostraTuttoVisibility()
        }
    }

    //aggiorno altezza sezione e testo del pulsante
    private fun updateSectionHeight(){
        if (expanded) {
            recyclerView2.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            showMoreBtn.text = "Mostra meno"
        } else{
            if(recyclerView2.computeVerticalScrollRange()>345){
                recyclerView2.layoutParams.height = 345
            }else{
                recyclerView2.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            }
            showMoreBtn.text = "Mostra tutto"
        }
    }

    //aggiorno visibilità del pulsante "Mostra tutto" in base all'altezza del contenuto
    private fun updateMostraTuttoVisibility() {
        val collapsedHeight = 345

        recyclerView2.post {
            val contentHeight = recyclerView2.computeVerticalScrollRange()
            val needsExpand = contentHeight > collapsedHeight

            if (needsExpand) {
                showMoreBtn.visibility = View.VISIBLE
            } else {
                showMoreBtn.visibility = View.GONE
                expanded = false
            }
            recyclerView2.requestLayout()
        }
    }
}