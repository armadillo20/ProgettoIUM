package com.example.iffitness.social

import android.net.Uri
import java.io.Serializable
import java.io.ObjectOutputStream
import java.io.ObjectInputStream
import java.io.IOException
import com.example.iffitness.discipline.Activity
import com.example.iffitness.social.Comment.Companion.comments1
import com.example.iffitness.social.Comment.Companion.comments2
import com.example.iffitness.social.Comment.Companion.comments3
import androidx.core.net.toUri

class Post(
    @Transient private var userIcon: Uri?, // Aggiunto @Transient
    private var userName: String,
    private var title: String,
    private var activity: Activity? = null,
    private var daysAgo: Int,
    private var description: String,
    @Transient private var images: ArrayList<Uri> = ArrayList(), // Aggiunto @Transient
    private var numLikes: Int,
    private var isLiked: Boolean = false,
    private var comments: MutableList<Comment> = mutableListOf(),
    private var startPoint: String? = null,
    private var endPoint: String? = null
):Serializable {

    // Campi per salvare le stringhe durante la serializzazione
    private var userIconString: String? = null
    private var imageStrings: ArrayList<String> = ArrayList()

    // Metodi di serializzazione custom
    @Throws(IOException::class)
    private fun writeObject(out: ObjectOutputStream) {
        // Converti Uri in String prima di serializzare
        userIconString = userIcon?.toString()
        imageStrings = ArrayList(images.map { it.toString() })

        out.defaultWriteObject()
    }

    @Throws(IOException::class, ClassNotFoundException::class)
    private fun readObject(inp: ObjectInputStream) {
        inp.defaultReadObject()

        // Riconverti String in Uri dopo la deserializzazione
        userIcon = userIconString?.let { Uri.parse(it) }
        images = ArrayList(imageStrings.mapNotNull {
            try { Uri.parse(it) } catch (e: Exception) { null }
        })
    }

    //IMMAGINI
    fun getImages(): List<Uri> {
        return images
    }
    fun getFirstImg(): String {
        return images.firstOrNull()?.toString() ?: ""
    }

    fun getUserIcon(): Uri? {
        return userIcon
    }

    fun setUserIcon(userIcon: Uri) {
        this.userIcon = userIcon
    }

    //NOME UTENTE
    fun getUserName(): String {
        return userName
    }

    fun setUserName(userName: String) {
        this.userName = userName
    }

    //TITOLO
    fun getTitle(): String {
        return title
    }

    fun setTitle(title: String) {
        this.title = title
    }

    //DATA CARICAMENTO
    fun getDaysAgo(): Int {
        return daysAgo
    }

    fun setDaysAgo(daysAgo: Int) {
        this.daysAgo = daysAgo
    }

    //DESCRIZIONE
    fun getDescription(): String {
        return description
    }

    fun setDescription(description: String) {
        this.description = description
    }

    //LIKES
    fun getNumlikes(): Int {
        return numLikes
    }

    fun setNumlikes(n: Int) {
        this.numLikes = n
    }

    fun isLiked(): Boolean {
        return isLiked
    }

    fun setLiked(liked: Boolean) {
        isLiked = liked
    }

    fun getComments(): MutableList<Comment> {
        return comments
    }

    fun getActivity(): Activity? {
        return activity
    }
    fun getStartPoint(): String? {
        return startPoint
    }
    fun getEndPoint(): String? {
        return endPoint
    }
    fun setStartPoint(startPoint: String) {
        this.startPoint = startPoint
    }
    fun setEndPoint(endPoint: String) {
        this.endPoint = endPoint
    }

    companion object{
        // Example image URIs
        val exampleImages1 = arrayListOf(
            "android.resource://com.example.iffitness/drawable/img_il_mac_corsa".toUri(),
            "android.resource://com.example.iffitness/drawable/img_immagine_corsa_strana".toUri()
        )
        val exampleImages2 = arrayListOf(
            "android.resource://com.example.iffitness/drawable/img_jogging_strano_topolino".toUri(),
        )
        val exampleImages3 = arrayListOf(
            "android.resource://com.example.iffitness/drawable/img_jogging_fango".toUri(),
            "android.resource://com.example.iffitness/drawable/img_jogging_uncle_chen".toUri(),
            "android.resource://com.example.iffitness/drawable/sample_image6".toUri()
        )

        // Crea una lista di esempio di oggetti Post
        val postListAdmin = mutableListOf(
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_trollface".toUri(),
                userName = "admin",
                title = "Ciao",
                activity = Activity(
                    "Jogging mattutino",
                    "Corsa",
                    "Jogging",
                    mapOf("km" to 5f, "calorie" to 300f),
                    "01/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                daysAgo = 2,
                description = "ciaoooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooo",
                images = exampleImages1,
                numLikes = 1000,
                comments = comments1,
                startPoint = "Via pisello",
                endPoint = "Via carota"
            ),
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_trollface".toUri(),
                userName = "admin",
                title = "Banana Banana banana",
                activity = Activity(
                    "Jogging mattutino",
                    "Corsa",
                    "Jogging",
                    mapOf("km" to 5f, "calorie" to 300f),
                    "01/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                images = exampleImages2,
                daysAgo = 10,
                description = "ciaoooooo",
                numLikes = 1000,
                comments = comments2
            ),
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_trollface".toUri(),
                userName = "admin",
                title = "Banana Banana banana",
                activity = Activity(
                    "Jogging mattutino",
                    "Corsa",
                    "Jogging",
                    mapOf("km" to 5f, "calorie" to 300f),
                    "01/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                daysAgo = 10,
                description = "ciaoooooofhdasujfdasojfaddioajfoiadsjfdaiosjfdoasifjdasoijfdsjfodasijoadsjdoasifjds",
                images = exampleImages3,
                numLikes = 1000,
                comments = comments3
            )
        )
        val postListMarioRossi = mutableListOf(
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(),
                userName = "MarioRossi62",
                title = "Titolo del Post 2",
                activity =  Activity(
                    "Partita di calcio",
                    "Calcio",
                    "Partita",
                    mapOf("goal" to 4f, "assist" to 2f),
                    "02/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                daysAgo = 10,
                description = "ciaoooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooo",
                images = exampleImages1,
                numLikes = 1000,
                comments = comments1
            ),
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(),
                userName = "MarioRossi62",
                title = "Titolo del Post 2",
                activity = Activity(
                    "Jogging mattutino",
                    "Corsa",
                    "Jogging",
                    mapOf("km" to 5f, "calorie" to 300f),
                    "01/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                daysAgo = 10,
                description = "ciaoooooo",
                images = exampleImages2,
                numLikes = 1000,
                comments = comments2
            ),
            Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(),
                userName = "MarioRossi62",
                title = "Titolo del Post 2",
                activity =  Activity(
                    "Partita di calcio",
                    "Calcio",
                    "Partita",
                    mapOf("goal" to 4f, "assist" to 2f),
                    "02/10/2023",
                    startLocationName = "startLocationName",
                    endLocationName = "endLocationName"
                ),
                daysAgo = 10,
                images = exampleImages3,
                description = "ciaoooooofhdasujfdasojfaddioajfoiadsjfdaiosjfdoasifjdasoijfdsjfodasijoadsjdoasifjds",
                numLikes = 1000,
                comments = comments3
            )
        )
    }
}