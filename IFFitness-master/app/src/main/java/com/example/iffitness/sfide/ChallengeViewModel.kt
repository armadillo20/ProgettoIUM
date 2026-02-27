package com.example.iffitness.sfide

import androidx.lifecycle.ViewModel

class ChallengeViewModel : ViewModel() {
    var progressiAccumulati: MutableMap<Int, Int> = mutableMapOf()
}