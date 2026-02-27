package com.example.iffitness.social.notifications

import android.net.Uri
import androidx.core.net.toUri

class FriendRequest (
    val username: String,
    var usericon: Uri?,
){
    fun getUserName(): String {
        return username
    }

    fun getUserIcon(): Uri? {
        return usericon
    }

    companion object{
        val sampleFriendRequests = mutableListOf(
            FriendRequest(
                username = "MarioRossi62",
                usericon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri()
            ),
            FriendRequest(
                username = "AnnaVerdi",
                usericon = "android.resource://com.example.iffitness/drawable/ic_account".toUri()
            ),
            FriendRequest(
                username = "GiuliaNeri",
                usericon = "android.resource://com.example.iffitness/drawable/ic_account".toUri()
            ),
            FriendRequest(
                username = "LucaBianchi",
                usericon = "android.resource://com.example.iffitness/drawable/ic_account".toUri()
            ),
        )
    }
}