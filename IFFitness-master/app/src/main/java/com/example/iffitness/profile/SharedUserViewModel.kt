package com.example.iffitness.profile

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.iffitness.UserManager
//consente di condividere l'utente tra i fragment della profile
class SharedUserViewModel : ViewModel() {
    val utente = MutableLiveData<UserManager.User?>()
}