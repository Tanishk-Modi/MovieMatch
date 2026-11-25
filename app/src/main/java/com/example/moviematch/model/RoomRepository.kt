package com.example.moviematch.model

import com.google.firebase.auth.FirebaseAuth

class RoomRepository {

    private val auth = FirebaseAuth.getInstance()

    fun getUserId() : String? {
        val user = auth.currentUser
        if (user == null) {
            return null
        }
        return user.uid
    }

    fun signInAnonymously(onDone: (Boolean) -> Unit) {
        if (auth.currentUser != null) {
            onDone(true)
            return
        }
        auth.signInAnonymously().addOnCompleteListener { task ->
            onDone(task.isSuccessful)
        }
    }
}