package com.example.iffitness.social

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import android.view.WindowManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.iffitness.social.notifications.Notification

// Add these imports:

class CommentsFragment(
    private val commenti: MutableList<Comment>,
    private val onCommentsChanged: (() -> Unit)? = null
) : BottomSheetDialogFragment() {
    private lateinit var adapter: CommentsAdapter

    companion object {
        fun newInstance(
            postOwnerUsername: String,
            commenti: MutableList<Comment>,
            onCommentsChanged: (() -> Unit)? = null
        ): CommentsFragment {
            val fragment = CommentsFragment(commenti, onCommentsChanged)
            val args = Bundle()
            args.putString("postOwnerUsername", postOwnerUsername)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.social_fragment_comments, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.commentsRecyclerView)
        adapter = CommentsAdapter(
            activity = requireActivity() as AppCompatActivity,
            commenti = commenti,
            onProfileClick = { dismiss() }
        )
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        val editText = view.findViewById<EditText>(R.id.editTextComment)
        val buttonSend = view.findViewById<Button>(R.id.buttonSendComment)

        buttonSend.setOnClickListener {
            val text = editText.text.toString().trim()
            if (text.isNotEmpty()) {
                val currentUser = UserManager.currentUser
                val currentUsername = currentUser?.username ?: "Anonimo"
                val userIcon = currentUser?.userIcon
                val newComment = Comment(currentUsername, text, userIcon)
                commenti.add(newComment)
                adapter.notifyItemInserted(commenti.size - 1)
                recyclerView.scrollToPosition(commenti.size - 1)
                editText.text.clear()
                onCommentsChanged?.invoke()

                // --- Notification logic ---
                val postOwnerUsername = arguments?.getString("postOwnerUsername")
                val owner = UserManager.getUser(postOwnerUsername.toString())
                if (owner != null) {
                    if (owner.notifications == null) {
                        owner.notifications = mutableListOf()
                    }
                    owner.notifications?.add(
                        0, // Add to the start of the list
                        Notification(
                            username = currentUsername,
                            usericon = userIcon,
                            timestamp = 1, // Placeholder for timestamp
                            type = "Ha commentato un tuo post: $text",
                        )
                    )
                    // Notify NotificationsFragment to refresh if it's visible
                    val fragmentManager = requireActivity().supportFragmentManager
                    val notificationsFragment =
                        fragmentManager.fragments.find { it is com.example.iffitness.social.notifications.NotificationsFragment }
                    if (notificationsFragment is com.example.iffitness.social.notifications.NotificationsFragment) {
                        notificationsFragment.refreshNotifications()
                    }
                }
            }
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }
}