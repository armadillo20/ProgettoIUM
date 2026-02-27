package com.example.iffitness.sfide

import android.os.Bundle
import android.app.AlertDialog
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.SportManager
import com.example.iffitness.social.notifications.Notification
import com.google.android.material.snackbar.Snackbar
import kotlin.text.get

class ChallengeDetailsFragment : Fragment() {

    private var parametroExtraTotale: Int = 0
    private var challengeIndex: Int = -1

    // Progress bar personale
    private fun updateProgressBar(view: View, challenge: Challenge_class) {
        val circularProgressBar = view.findViewById<ProgressBar>(R.id.circularProgressBar)
        val progressTextCenter = view.findViewById<TextView>(R.id.progressTextCenter)

        val currentUser = UserManager.currentUser
        val userProgress = if (currentUser != null) {
            challenge.progressiUtenti[currentUser.username] ?: 0
        } else 0

        val progressPercentage = if (parametroExtraTotale > 0) {
            (userProgress * 100) / parametroExtraTotale
        } else 0

        // Mostra il valore minore tra userProgress e parametroExtraTotale
        val progressShown = minOf(userProgress, parametroExtraTotale)
        progressTextCenter.text = String.format("%d / %d", progressShown, parametroExtraTotale)
        circularProgressBar.progress = progressPercentage
    }

    private fun updateRanking(challenge: Challenge_class) {
        val rankingRecyclerView: RecyclerView = requireView().findViewById(R.id.rankingRecyclerView)
        val ranking = challenge.partecipanti.map { user ->
            val progress = challenge.progressiUtenti[user.username] ?: 0
            user to minOf(progress, challenge.parametroExtra) // Limita al massimo
        }.sortedByDescending { it.second }
        rankingRecyclerView.adapter = RankingAdapter(ranking)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        challengeIndex = arguments?.getInt("challengeIndex") ?: -1
        val challenge = ChallengesGlobal.getChallenges()[challengeIndex]

        if (challengeIndex != -1) {
            parametroExtraTotale = challenge.parametroExtra

            view.findViewById<TextView>(R.id.textViewChallengeName).text = "${challenge.nome}"
            view.findViewById<TextView>(R.id.textViewChallengeDate).text =
                "Data inizio sfida: ${challenge.dataOdierna}"
            view.findViewById<TextView>(R.id.textViewChallengeDateEnd).text =
                "Data fine sfida: ${challenge.dataSelezionata}"
            view.findViewById<TextView>(R.id.textViewChallengeSport).text =
                "Sport: ${challenge.sport}"
            view.findViewById<TextView>(R.id.textViewChallengeActivity).text =
                "Attività: ${challenge.attivita}"

            val challengeExtraTextView = view.findViewById<TextView>(R.id.textViewChallengeExtra)
            val imageViewChallenge = view.findViewById<ImageView>(R.id.imageViewChallenge)

            val sportDetails = SportManager.sports[challenge.sport]
            if (sportDetails != null) {
                val firstActivity = sportDetails.activities.firstOrNull()
                val firstMetric = sportDetails.metrics[firstActivity]?.firstOrNull()
                val metrica = challenge.metrica

                // Calcola il residuo per l'utente corrente
                val currentUser = UserManager.currentUser
                val userProgress = if (currentUser != null) {
                    challenge.progressiUtenti[currentUser.username] ?: 0
                } else 0
                val residuo = maxOf(0, parametroExtraTotale - userProgress)

                challengeExtraTextView.text = if (firstMetric != null) {
                    "Obiettivo rimanente: $residuo $metrica"
                } else {
                    "Obiettivo specifico: $residuo"
                }
                imageViewChallenge.setImageResource(sportDetails.imageResId)
            } else {
                challengeExtraTextView.text = "Dettagli non disponibili per questo sport."
                imageViewChallenge.setImageDrawable(null)
            }

            val participantsTextView = view.findViewById<TextView>(R.id.textViewChallengeParticipants)
            fun updateParticipantsCount() {
                val participantsCount = challenge.partecipanti.size
                participantsTextView.text = "Partecipanti: $participantsCount"
            }
            updateParticipantsCount()

            val participants = challenge.partecipanti
            val recyclerView: RecyclerView = view.findViewById(R.id.participantsRecyclerView)
            recyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
            recyclerView.adapter = ParticipantAdapter(participants)

            val addPartecipanteLayout = view.findViewById<LinearLayout>(R.id.addPartecipanteLayout)
            addPartecipanteLayout.setOnClickListener {
                val currentUser = UserManager.currentUser
                val friends = currentUser?.friends ?: emptyList()
                val users: MutableList<UserManager.User> = friends.mapNotNull { username ->
                    val user = UserManager.getUser(username)
                    if (
                        user != null &&
                        challenge.partecipanti.none { it.username == user.username } &&
                        user.username != currentUser?.username
                    ) user else null
                }.toMutableList()
                Log.d("ChallengeDebug", "Users available for adding: ${users}")

                if (users.isEmpty()) {
                    Snackbar.make(view, "Hai già aggiunto tutti gli amici disponibili!", Snackbar.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.challenges_dialog_user_list, null)
                val userList = dialogView.findViewById<RecyclerView>(R.id.userList)

                userList.layoutManager = LinearLayoutManager(requireContext())
                userList.adapter = UserAdapter(users, emptyList(), { user ->
                    if (challenge.partecipanti == null) {
                        challenge.partecipanti = mutableListOf()
                    }
                    challenge.partecipanti.add(user)
                    // Aggiungi la challenge anche all'utente
                    if (user.challenges == null) user.challenges = mutableListOf()
                    if (!user.challenges!!.contains(challenge)) {
                        user.challenges!!.add(challenge)
                    }
                    // Notifica
                    val currentUser = UserManager.currentUser
                    if (currentUser != null && user.username != currentUser.username) {
                        if (user.notifications == null) user.notifications = mutableListOf()
                        user.notifications?.add(
                            0,
                            Notification(
                                username = currentUser.username,
                                usericon = currentUser.userIcon,
                                timestamp = 0,
                                type = "Sei stato aggiunto alla sfida: ${challenge.nome}"
                            )
                        )
                    }
                    recyclerView.adapter?.notifyDataSetChanged()
                    updateParticipantsCount()
                    updateRanking(challenge)
                    Snackbar.make(view, "${user.username} aggiunto alla sfida!", Snackbar.LENGTH_SHORT).show()
                }, challenge)

                AlertDialog.Builder(requireContext())
                    .setTitle("Aggiungi Partecipanti")
                    .setView(dialogView)
                    .setNegativeButton("Chiudi", null)
                    .show()
            }

            updateProgressBar(view, challenge)

            val rankingRecyclerView: RecyclerView = view.findViewById(R.id.rankingRecyclerView)
            rankingRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            updateRanking(challenge)

            // --- GESTIONE VISIBILITÀ BOTTONE E MESSAGGIO ---
            val btnRegisterActivity = view.findViewById<Button>(R.id.btnRegisterActivity)
            val challengeCompletedText = view.findViewById<TextView>(R.id.challengeCompletedText)
            val winner = challenge.progressiUtenti.values.any { it >= parametroExtraTotale }
            if (winner) {
                btnRegisterActivity.visibility = View.GONE
                challengeCompletedText.visibility = View.VISIBLE
                challengeCompletedText.text = "La sfida è stata completata!\nSotto potete vedere la classifica"
            } else {
                btnRegisterActivity.visibility = View.VISIBLE
                challengeCompletedText.visibility = View.GONE
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.challenges_fragment_challenge_details, container, false)
        val btnRegisterActivity = view.findViewById<Button>(R.id.btnRegisterActivity)

        btnRegisterActivity.setOnClickListener {
            val input = EditText(requireContext())
            input.hint = "Inserisci i progressi"

            AlertDialog.Builder(requireContext())
                .setTitle("Registra attività")
                .setView(input)
                .setPositiveButton("Conferma") { _, _ ->
                    val inputText = input.text.toString()
                    if (inputText.isEmpty() || !inputText.matches(Regex("\\d+"))) {
                        Snackbar.make(view, "Inserisci un valore numerico valido!", Snackbar.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val progressi = inputText.toInt()
                    challengeIndex = arguments?.getInt("challengeIndex") ?: -1
                    val challenge = ChallengesGlobal.getChallenges()[challengeIndex]

                    val currentUser = UserManager.currentUser
                    var userProgress = 0
                    if (currentUser != null) {
                        val username = currentUser.username
                        val nuoviProgressi = (challenge.progressiUtenti[username] ?: 0) + progressi
                        challenge.progressiUtenti[username] = nuoviProgressi
                        userProgress = nuoviProgressi
                    }

                    val challengeExtraTextView = view.findViewById<TextView>(R.id.textViewChallengeExtra)
                    val sportDetails = SportManager.sports[challenge.sport]
                    if (sportDetails != null) {
                        val firstActivity = sportDetails.activities.firstOrNull()
                        val firstMetric = sportDetails.metrics[firstActivity]?.firstOrNull()
                        val residuo = maxOf(0, parametroExtraTotale - userProgress)
                        challengeExtraTextView.text = if (firstMetric != null) {
                            "Obiettivo: $residuo ${challenge.metrica}"
                        } else {
                            "Obiettivo specifico: $residuo"
                        }
                    }

                    updateProgressBar(view, challenge)
                    updateRanking(challenge)

                    // Aggiorna visibilità bottone e messaggio dopo la registrazione
                    val btnRegisterActivity = view.findViewById<Button>(R.id.btnRegisterActivity)
                    val challengeCompletedText = view.findViewById<TextView>(R.id.challengeCompletedText)
                    val winner = challenge.progressiUtenti.values.any { it >= parametroExtraTotale }
                    if (winner) {
                        btnRegisterActivity.visibility = View.GONE
                        challengeCompletedText.visibility = View.VISIBLE
                        challengeCompletedText.text = "La sfida è stata completata!\nSotto potete vedere la classifica"
                    } else {
                        btnRegisterActivity.visibility = View.VISIBLE
                        challengeCompletedText.visibility = View.GONE
                    }

                    if (userProgress >= parametroExtraTotale) {
                        Snackbar.make(view, "Hai completato la sfida! Ottimo lavoro!", Snackbar.LENGTH_LONG).show()
                    } else {
                        Snackbar.make(view, "Hai registrato $progressi progressi. Continua così!", Snackbar.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Annulla", null)
                .show()
        }

        return view
    }
}