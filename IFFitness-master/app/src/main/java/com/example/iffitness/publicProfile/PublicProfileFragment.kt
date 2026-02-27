package com.example.iffitness.publicProfile

import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.viewpager2.widget.ViewPager2
import com.example.iffitness.R
import com.example.iffitness.UserManager

class PublicProfileFragment : Fragment() {

    private var utente1: UserManager.User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val username = arguments?.getString("username") ?: "admin"
        utente1 = UserManager.getUser(username)
    }

    private lateinit var viewPager: ViewPager2
    private lateinit var btnAttivita: Button
    private lateinit var btnInfo: Button
    private lateinit var usernameTextView: TextView
    private lateinit var nomeTextView: TextView
    private lateinit var paeseTextView: TextView
    private lateinit var numAmiciTextView: TextView
    private lateinit var numAttivitaTextView: TextView
    private lateinit var descrizioneProfiloTextView: TextView
    private lateinit var userIconImageView: ImageView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.public_profile_fragment_profile, container, false)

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
        descrizioneProfiloTextView = view.findViewById(R.id.profileDescription)
        userIconImageView = view.findViewById(R.id.userIconPublicProfile)



        val userIconUri = utente1?.userIcon
        userIconImageView.setImageURI(null)
        userIconImageView.setImageURI(userIconUri)

        usernameTextView.text = "${utente1?.username ?: 0}"
        nomeTextView.text = "${utente1?.nome ?: "Nome\nsconosciuto"}"
        paeseTextView.text = "${utente1?.nazione ?: "Nazionalita' non specificata'"}"
        numAmiciTextView.text = "${utente1?.friends?.size ?: 0} amici"
        numAttivitaTextView.text = "${utente1?.postList?.size ?: 0} post"
        descrizioneProfiloTextView.text = "${utente1?.descrizione ?: "Nessuna descrizione disponibile"}"

        viewPager.adapter = PublicProfilePagerAdapter(this)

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

        // In PublicProfileFragment.kt, inside onViewCreated:
        val addFriendButton = view.findViewById<ImageButton>(R.id.aggiungi_amico)
        val currentUser = UserManager.currentUser
        val targetUser = utente1

        // Controlla se l'utente corrente è già amico, ha già inviato una richiesta o è se stesso
        val alreadyFriend = targetUser?.friends?.contains(currentUser?.username) == true
        val alreadyRequested = targetUser?.friendRequests?.any { it.username == currentUser?.username } == true
        val isSelf = currentUser?.username == targetUser?.username

        if (alreadyFriend || alreadyRequested || isSelf) {
            addFriendButton.visibility = View.GONE
        } else {
            addFriendButton.visibility = View.VISIBLE

            // Event listener per il pulsante "Aggiungi Amico"
            addFriendButton.setOnClickListener {
                if (currentUser != null && targetUser != null) {
                    val request = com.example.iffitness.social.notifications.FriendRequest(
                        username = currentUser.username,
                        usericon = currentUser.userIcon,
                    )
                    if (targetUser.friendRequests == null) {
                        targetUser.friendRequests = mutableListOf()
                    }
                    targetUser.friendRequests?.add(request)
                    android.widget.Toast.makeText(requireContext(), "Richiesta d'amicizia inviata!", android.widget.Toast.LENGTH_SHORT).show()
                    addFriendButton.visibility = View.GONE // Hide after sending
                }
            }
        }

    }
}