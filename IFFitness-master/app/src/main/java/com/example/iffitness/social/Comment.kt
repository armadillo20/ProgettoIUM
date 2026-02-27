package com.example.iffitness.social

import android.net.Uri
import androidx.core.net.toUri

class Comment(
    private var nomeUtente: String,
    private var testo: String,
    private var userIcon: Uri? // user icon as String
) {
    fun getNomeUtente(): String = nomeUtente
    fun getTesto(): String = testo
    fun getUserIcon(): Uri? = userIcon
    fun setUserIcon(icon: Uri) { userIcon = icon }

    companion object{
        // Example comments with random user icons from drawable resources
        val comments1 = mutableListOf(
            Comment("MarioRossi62", "Great post!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri()),
            Comment("Bob", "I agree!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri() ),
            Comment("Charlie", "Nice picture!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri())
        )
        val comments2 = mutableListOf(
            Comment("Dylan", "Wow!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri()),
            Comment("Eve", "Interesting!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri()),
            Comment("Frank", "Love this!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri())
        )
        val comments3 = mutableListOf(
            Comment("Gina", "Amazing!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri()),
            Comment("Henry", "So cool!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri()),
            Comment("Ivy", "Awesome post!", "android.resource://com.example.iffitness/drawable/img_trollface".toUri())
        )
    }
}