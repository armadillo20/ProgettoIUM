package com.example.iffitness.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.iffitness.R
import com.example.iffitness.UserManager

class FavoriteActivitiesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.login_fragment_favorite_activities, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val selectedActivities = mutableListOf<String>()
        val btnCancel = view.findViewById<Button>(R.id.btnAnnulla)
        val btnConfirm = view.findViewById<Button>(R.id.btnConferma)
        val tvSkip = view.findViewById<TextView>(R.id.tvBackToLogin)

        val activityButtons = listOf(
            view.findViewById<ImageView>(R.id.camminata) to "Camminata",
            view.findViewById<ImageView>(R.id.corsa) to "Corsa",
            view.findViewById<ImageView>(R.id.ciclismo) to "Ciclismo",
            view.findViewById<ImageView>(R.id.calcio) to "Calcio",
            view.findViewById<ImageView>(R.id.pallacanestro) to "Pallacanestro",
            view.findViewById<ImageView>(R.id.pallavolo) to "Pallavolo",
            view.findViewById<ImageView>(R.id.tennis) to "Tennis",
            view.findViewById<ImageView>(R.id.nuoto) to "Nuoto",
            view.findViewById<ImageView>(R.id.pesi) to "Pesi"
        )

        activityButtons.forEach { (button, activity) ->
            button.setOnClickListener {
                if (selectedActivities.contains(activity)) {
                    selectedActivities.remove(activity)
                    button.setBackgroundResource(R.drawable.bg_disciplina_non_selezionata)
                } else {
                    selectedActivities.add(activity)
                    button.setBackgroundResource(R.drawable.bg_disciplina_selezionata)
                }
            }
        }

        btnConfirm.setOnClickListener {
            if(selectedActivities.isEmpty()) {
                Toast.makeText(requireContext(), "Seleziona almeno un'attività!",
                    Toast.LENGTH_SHORT).show()
            }
            else{
                (requireActivity() as RegisterActivity).user
                    ?.updateFavoriteActivities(selectedActivities)
                (requireActivity() as RegisterActivity).user
                    ?.let { it1 -> UserManager.addUser(it1) }
                Toast.makeText(requireContext(), "Registrazione completata!",
                    Toast.LENGTH_SHORT).show()
                (requireActivity() as RegisterActivity).navigateToLogin()
            }
        }

        btnCancel.setOnClickListener {
            (requireActivity() as RegisterActivity)
                .replaceFragment(PersonalDataFragment())
        }

        tvSkip.setOnClickListener {
            (requireActivity() as RegisterActivity).user
                ?.let { it1 -> UserManager.addUser(it1) }
            Toast.makeText(requireContext(), "Registrazione completata senza attività preferite!",
                Toast.LENGTH_SHORT).show()
            (requireActivity() as RegisterActivity).navigateToLogin()
        }
    }
}