package com.example.iffitness

import android.net.Uri
import androidx.core.net.toUri
import com.example.iffitness.social.notifications.Notification
import com.example.iffitness.social.notifications.Notification.Companion.notificationsSample
import com.example.iffitness.discipline.Activity
import com.example.iffitness.social.Post.Companion.postListAdmin
import com.example.iffitness.social.Post.Companion.postListMarioRossi
import com.example.iffitness.social.notifications.FriendRequest.Companion.sampleFriendRequests
import com.example.iffitness.discipline.Chart
import com.example.iffitness.social.Post
import com.example.iffitness.obbiettivi.Goal
import com.example.iffitness.sfide.Challenge_class
import com.example.iffitness.social.notifications.FriendRequest
import java.util.Calendar


class UserManager {
    data class User(
        var username: String = "",
        var email: String = "",
        var password: String = "",
        var nome: String = "",
        var genere: String = "",
        var nazione: String = "",
        var descrizione: String = "",
        var altezza: Float = 0f,
        var peso: Float = 0f,
        var eta: Int = 0,
        var dataNascita: String = "",
        var isPrivateProfile: Boolean = false,
        var favoriteActivities: List<String>? = emptyList(),
        var calorieGiornaliere: Int = 0,
        var userIcon: Uri? = Uri.EMPTY,
        var postList: MutableList<Post>? = mutableListOf(),
        var goals: MutableList<Goal>? = mutableListOf(),
        var activities: MutableList<Activity>? = mutableListOf(),
        var charts: MutableList<Chart>? = mutableListOf(),
        var sports: MutableList<String>? = mutableListOf(),
        var friendRequests: MutableList<FriendRequest>? = mutableListOf(),
        var friends: MutableList<String>? = mutableListOf(),
        var notifications: MutableList<Notification>? = mutableListOf(),
        var challenges: MutableList<Challenge_class>? = mutableListOf(),
        var hiddenChallenges: MutableList<String>? = mutableListOf()
    ){
        fun setPersonalData(genere: String, altezza: Float, peso: Float, dataNascita: String) {
            this.genere = genere
            this.dataNascita = dataNascita
            this.peso = peso
            this.altezza = altezza

            // Calcolo dell'età
            val parts = dataNascita.split("/")
            if (parts.size == 3) {
                val giorno = parts[0].toIntOrNull()
                val mese = parts[1].toIntOrNull()
                val anno = parts[2].toIntOrNull()

                if (giorno != null && mese != null && anno != null) {
                    val oggi = Calendar.getInstance()
                    val annoCorrente = oggi.get(Calendar.YEAR)
                    val meseCorrente = oggi.get(Calendar.MONTH) + 1
                    val giornoCorrente = oggi.get(Calendar.DAY_OF_MONTH)

                    var etaCalcolata = annoCorrente - anno
                    if (meseCorrente < mese || (meseCorrente == mese && giornoCorrente < giorno)) {
                        etaCalcolata--
                    }
                    this.eta = etaCalcolata
                }
            }
        }

        fun setAccountData(username: String, email: String, password: String) {
            this.username = username
            this.email = email
            this.password = password
        }

        fun updateFavoriteActivities(activities: List<String>) {
            this.favoriteActivities = activities
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is User) return false
            return username == other.username
        }

        override fun hashCode(): Int {
            return username.hashCode()
        }
    }

    companion object {
        private val users: MutableList<User> = mutableListOf(
            // Kotlin
            User(
                username = "admin",
                email = "admin@example.com",
                password = "1234",
                postList = postListAdmin,
                nome = "Macho man",
                genere = "Donna",
                nazione = "Italia",
                descrizione = "Ciao a tutti! Il mio nome è Admin, e mi piace tanto mangiare la pizza kebab",
                altezza = 120f,
                peso = 76f,
                eta = 20,
                isPrivateProfile = false,
                favoriteActivities = listOf("Camminata", "Corsa", "Ciclismo"),
                calorieGiornaliere = 2700,
                userIcon = "android.resource://com.example.iffitness/drawable/img_trollface".toUri(),
                goals = mutableListOf(
                    Goal("Corsa mattutina", 5f, "Corsa", "Jogging", "km"),
                    Goal("Allenamento in bici", 20f, "Ciclismo", "Bici su strada", "km"),
                    Goal("Nuoto serale", 10f, "Nuoto", "Stile libero", "vasche")
                ),
                activities = mutableListOf(
                    Activity(
                        "Jogging mattutino",
                        "Corsa",
                        "Jogging",
                        mapOf("km" to 5f, "calorie" to 300f),
                        "01/10/2023",
                        startLocationName = "startLocationName",
                        endLocationName = "endLocationName"
                    ),
                    Activity(
                        "Partita di calcio",
                        "Calcio",
                        "Partita",
                        mapOf("goal" to 4f, "assist" to 2f),
                        "02/10/2023",
                        startLocationName = "startLocationName",
                        endLocationName = "endLocationName"
                    )
                ),
                charts = mutableListOf(
                    Chart("Progressi corsa", "Corsa", "Jogging", "km", "line"),
                    Chart("Statistiche calcio", "Calcio", "Partita", "goal", "bar")
                ),
                sports = mutableListOf("Corsa", "Calcio", "Ciclismo"),
                friendRequests = sampleFriendRequests,
                notifications = null
            ),
            User(
                username = "MarioRossi62",
                email = "MarioRossi62@example.com",
                password = "1234",
                postList = postListMarioRossi,
                nome = "Mario",
                genere = "Donna",
                nazione = "Romania",
                descrizione = "Ciao a tutti! Il mio nome è Mario, di cognome faccio Rossi e bla bla bla e ancora bla",
                altezza = 160f,
                peso = 150f,
                eta = 70,
                isPrivateProfile = false,
                favoriteActivities = listOf("Calcio", "Pallacanestro", "Pallavolo"),
                calorieGiornaliere = 8500,
                userIcon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(),
                goals = mutableListOf(
                    Goal("Corsa mattutina", 5f, "Corsa", "Corsa", "km"),
                    Goal("Allenamento in bici", 20f, "Ciclismo", "Bici", "km"),
                    Goal("Nuoto serale", 10f, "Nuoto", "Nuoto", "laps")
                ),
                activities = mutableListOf(
                    Activity(
                        "Jogging mattutino",
                        "Corsa",
                        "Jogging",
                        mapOf("km" to 5f, "calorie" to 300f),
                        "01/10/2023",
                        startLocationName = "startLocationName",
                        endLocationName = "endLocationName"
                    ),
                    Activity(
                        "Partita di calcio",
                        "Calcio",
                        "Partita",
                        mapOf("goal" to 4f, "assist" to 2f),
                        "02/10/2023",
                        startLocationName = "startLocationName",
                        endLocationName = "endLocationName"
                    )
                ),
                charts = mutableListOf(
                    Chart("Progressi corsa", "Corsa", "Jogging", "km", "line"),
                    Chart("Statistiche calcio", "Calcio", "Partita", "goal", "bar")
                ),
                sports = mutableListOf("Corsa", "Calcio", "Ciclismo"),
                friendRequests = sampleFriendRequests,
                notifications = notificationsSample
            ),
            User("LucaBianchi", "luca.bianchi@example.com", "password2"),
            User("AnnaVerdi", "anna.verdi@example.com", "password3"),
            User("GiuliaNeri", "giulia.neri@example.com", "password4")
        )

        var currentUser: User? = null

        fun addUser(user: User): Boolean {
            if (users.any { it.username == user.username }) {
                return false // Utente già esistente
            }
            users.add(user)
            return true
        }

        fun authenticate(username: String, password: String): Boolean {
            val user = users.find { it.username == username && it.password == password }
            if (user != null) {
                currentUser = user
                return true
            }
            return false // Autenticazione fallita
        }

        fun getUser(username: String): User? {
            return users.find { it.username == username }
        }

        fun getUsers(): List<User> {
            return users
        }

        fun getGoalsForSport(sport: String): List<Goal> {
            return currentUser?.goals?.filter { it.sport == sport } ?: emptyList()
        }
    }
}