package com.example.iffitness.social.notifications

import android.net.Uri
import androidx.core.net.toUri

data class Notification(

    val username: String,
    var usericon: Uri?,
    val timestamp: Long, //minuti
    val type: String, //like, commento, follow, post, sfida
){
    companion object{
        // Example notifications with random user icons from drawable resources
        val notificationsSample =  mutableListOf(
            Notification("MarioRossi62", "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(), 2, "Ha messo like a un tuo post"),
            Notification("bob", "android.resource://com.example.iffitness/drawable/ic_account".toUri(), 5, "Ha messo like a un tuo post"),
            Notification("carol", "android.resource://com.example.iffitness/drawable/ic_account".toUri(), 10, "Ha messo like a un tuo post"),
            Notification("dave", "android.resource://com.example.iffitness/drawable/ic_account".toUri(), 15, "Ha commentato il tuo post: Grande zio"),
            Notification("eve", "android.resource://com.example.iffitness/drawable/ic_account".toUri(), 20, "Ha commentato il tuo post: Forza Juventus!"),
        )
    }
}