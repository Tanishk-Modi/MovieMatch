package com.example.moviematch.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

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

    fun createRoom(room: Room, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(room.code).set(room)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }

    fun getRoom(code: String, onResult: (Room?) -> Unit) {
        db.collection("rooms").document(code).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val room = task.result.toObject(Room::class.java)
                    onResult(room)
                } else {
                    onResult(null)
                }
            }
    }

    fun getMemberCount(code: String, onResult: (Int) -> Unit) {
        db.collection("rooms").document(code).collection("members").get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(task.result.size())
                } else {
                    onResult(-1)
                }
            }
    }

    fun addMember(code: String, member: Member, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(code)
            .collection("members").document(member.userId).set(member)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }

    fun removeMember(code: String, userId: String) {
        db.collection("rooms").document(code)
            .collection("members").document(userId).delete()
    }

    fun listenToMembers(code: String, onChange: (List<Member>) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code).collection("members")
            .orderBy("joinedAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("Firestore", "Error listening to members", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val members = snapshot.toObjects(Member::class.java)
                    onChange(members)
                }
            }
    }


    // For swiping functionality

    fun listenToRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val room = snapshot.toObject(Room::class.java)
                    onChange(room)
                }
            }
    }

    fun startRoom(code: String, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(code).update("started", true)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }



}