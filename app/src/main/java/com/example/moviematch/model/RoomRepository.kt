package com.example.moviematch.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RoomRepository {

    // Authentication stuff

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

    // Database stuff

    private val db = FirebaseFirestore.getInstance()

    fun roomExists(code: String, onResult: (Boolean) -> Unit) {
        db.collection("rooms").document(code).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val document = task.result
                    onResult(document.exists())
                } else {
                    onResult(false)
                }
            }
    }

    fun createRoom(room: Models.Room, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(room.code).set(room)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }












}