package com.example.iffitness

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.iffitness.discipline.SportsFragment
import com.example.iffitness.obbiettivi.GoalsFragment
import com.example.iffitness.sfide.ChallengesFragment
import com.example.iffitness.social.HomeSocialFragment
import com.example.iffitness.profile.ProfileFragment
import com.example.iffitness.sfide.WeeklySummaryFragment
import com.example.iffitness.social.notifications.NotificationsFragment

class MainActivity : AppCompatActivity() {
    private var currentSelectedView: View? = null
    private var previousSelectedView: View? = null

    private fun highlightNavbar() {
        previousSelectedView?.background = null // Rimuove il bordo dal precedente elemento selezionato

        currentSelectedView?.background =  ContextCompat.getDrawable(this, R.drawable.bg_navbar_selected_view)
    }

    private fun replaceFragment(fragment: Fragment, selectedView: View) {
        previousSelectedView = currentSelectedView
        currentSelectedView = selectedView

        highlightNavbar()

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null) // Permette di tornare indietro premendo il tasto "Back"
            .commit()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity_main)

        val notifiche = findViewById<View>(R.id.notifiche)
        val profilo = findViewById<View>(R.id.profilo)

        val home = findViewById<View>(R.id.home)
        val discipline = findViewById<View>(R.id.discipline)
        val obbiettivi = findViewById<View>(R.id.obbiettivi)
        val riepilogo = findViewById<View>(R.id.riepilogo)
        val sfide = findViewById<View>(R.id.sfide)

        replaceFragment(HomeSocialFragment(), home)
        
        notifiche.setOnClickListener {
            replaceFragment(NotificationsFragment(), notifiche)
        }

        profilo.setOnClickListener {
            replaceFragment(ProfileFragment(), profilo)
        }

        home.setOnClickListener {
            replaceFragment(HomeSocialFragment(), home)
        }

        discipline.setOnClickListener {
            replaceFragment(SportsFragment(), discipline)
        }

        obbiettivi.setOnClickListener {
            replaceFragment(GoalsFragment(), obbiettivi)
        }

        riepilogo.setOnClickListener {
            replaceFragment(WeeklySummaryFragment(), riepilogo)
        }

        sfide.setOnClickListener {
            replaceFragment(ChallengesFragment(), sfide)
        }
    }
}
