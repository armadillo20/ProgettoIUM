package com.example.iffitness.sfide

object ChallengesGlobal {
    val challengesList: MutableList<Challenge_class> = mutableListOf()

    fun addChallenge(challenge: Challenge_class) {
        challengesList.add(challenge)
    }

    fun getChallenges(): List<Challenge_class> {
        return challengesList
    }

}