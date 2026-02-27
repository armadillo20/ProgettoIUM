package com.example.iffitness.profile

import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.profile.friends.FriendPageFragment
import com.example.iffitness.login.LoginActivity
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import kotlin.text.replace
import android.net.Uri
import android.widget.FrameLayout
import kotlin.text.set

class ProfileFragment : Fragment() {

    private var utente1 = UserManager.Companion.currentUser

    private lateinit var viewPager: ViewPager2
    private lateinit var btnAttivita: Button
    private lateinit var btnInfo: Button
    private lateinit var usernameTextView: TextView
    private lateinit var nomeTextView: TextView
    private lateinit var paeseTextView: TextView
    private lateinit var numAmiciTextView: TextView
    private lateinit var numAttivitaTextView: TextView
    private lateinit var desctizioneProfiloTextView: TextView
    private lateinit var userIconImageView: ImageView
    private lateinit var logoutButton: ImageView
    private lateinit var pfpContainer: FrameLayout

    // Use OpenDocument to get a persistable URI
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            requireContext().contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            userIconImageView.setImageURI(it)
            utente1?.userIcon = it

            val username = utente1?.username
            val newIcon = it

            // Update posts, comments, notifications, friend requests as before...
            utente1?.postList?.forEach { post ->
                if (post.getUserName() == username) {
                    post.setUserIcon(newIcon)
                }
                post.getComments().forEach { comment ->
                    if (comment.getNomeUtente() == username) {
                        comment.setUserIcon(newIcon)
                    }
                }
            }
            utente1?.notifications?.forEach { notification ->
                if (notification.username == username) {
                    val idx = utente1?.notifications?.indexOf(notification)
                    if (idx != null && idx >= 0) {
                        utente1?.notifications?.set(idx, notification.copy(usericon = newIcon))
                    }
                }
            }
            utente1?.friendRequests?.forEach { request ->
                if (request.username == username) {
                    request.usericon = newIcon
                }
            }
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.profile_fragment_profile, container, false)

    }

    private fun underlineText(text: String): CharSequence {
        return SpannableString(text).apply {
            setSpan(UnderlineSpan(), 0, text.length, 0)
        }
    }

    private fun updateButtonStyles(activeIndex: Int) {
        if (activeIndex == 0) {
            btnAttivita.text = underlineText("I MIEI POST")
            btnInfo.text = "INFO PERSONALI"
        } else {
            btnAttivita.text = "I MIEI POST"
            btnInfo.text = underlineText("INFO PERSONALI")
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewPager = view.findViewById(R.id.viewPager)
        btnAttivita = view.findViewById(R.id.activityBtn)
        btnInfo = view.findViewById(R.id.infoBtn)
        usernameTextView = view.findViewById(R.id.tv_username)
        nomeTextView = view.findViewById(R.id.tv_nome)
        paeseTextView = view.findViewById(R.id.tv_nazione)
        numAmiciTextView = view.findViewById(R.id.tv_n_amici)
        numAttivitaTextView = view.findViewById(R.id.tv_n_attivita)
        desctizioneProfiloTextView = view.findViewById(R.id.profileDescription)
        userIconImageView = view.findViewById(R.id.userIconProfile)

        val userIconUri = utente1?.userIcon
        userIconImageView.setImageURI(null)
        userIconImageView.setImageURI(userIconUri)

        usernameTextView.text = "${utente1?.username ?: 0}"
        nomeTextView.text = "${utente1?.nome ?: "Nome\nsconosciuto"}"
        paeseTextView.text = "${utente1?.nazione ?: 0}"
        numAmiciTextView.text = "${utente1?.friends?.size ?: 0} amici"
        numAttivitaTextView.text = "${utente1?.postList?.size ?: 0} post"
        desctizioneProfiloTextView.text = "${utente1?.descrizione ?: "Nessuna descrizione disponibile"}"

        viewPager.adapter = ProfilePagerAdapter(this)

        // 3️⃣ Stile iniziale
        updateButtonStyles(0)

        // 4️⃣ Listener click
        btnAttivita.setOnClickListener {
            viewPager.currentItem = 0
            updateButtonStyles(0)
        }

        btnInfo.setOnClickListener {
            viewPager.currentItem = 1
            updateButtonStyles(1)
        }

        // 5️⃣ Swipe handler
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateButtonStyles(position)
            }
        })

        numAmiciTextView.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, FriendPageFragment())
                .addToBackStack(null)
                .commit()
        }

        logoutButton = view.findViewById<ImageView>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            // Clear the current user
            UserManager.currentUser = null

            // Redirect to LoginActivity and clear the back stack
            val intent = Intent(requireContext(), com.example.iffitness.login.LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        pfpContainer = view.findViewById<FrameLayout>(R.id.PfpContainerProfile)
        pfpContainer.setOnClickListener {
            pickImageLauncher.launch(arrayOf("image/*"))
        }
    }





}