package com.example.moviematch.model

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class RoomRepository {

    // firebase authentication stuff

    private val auth = FirebaseAuth.getInstance()

    fun getUserId() : String? {
        val user = auth.currentUser
        if (user == null) {
            return null
        }
        return user.uid
    }

    fun signInAnonymously(onSignInResult: (Boolean) -> Unit) {
        // already signed in, no need to do it again
        if (auth.currentUser != null) {
            onSignInResult(true)
            return
        }
        // sign in anonymously so we get a unique user id
        auth.signInAnonymously().addOnCompleteListener { task ->
            onSignInResult(task.isSuccessful)
        }
    }

    // firebase database stuff

    private val db = FirebaseFirestore.getInstance()

    // check if a room with this code is already in the db
    fun roomExists(code: String, onResult: (Boolean) -> Unit) {
        // rooms/HELLO for example
        db.collection("rooms").document(code).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(task.result.exists())
                } else {
                    onResult(false)
                }
            }
    }

    // save new room document to database
    fun createRoom(room: Room, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(room.code).set(room)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }

    // grab room from db and convert it into a Room obj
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

    // count how many people are in the room right now
    fun getMemberCount(code: String, onResult: (Int) -> Unit) {
        // rooms/HELLO/members for example
        db.collection("rooms").document(code).collection("members").get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(task.result.size())
                } else {
                    onResult(-1)
                }
            }
    }

    // add a member under the room's members subcollection
    fun addMember(code: String, member: Member, onDone: (Boolean) -> Unit) {
        // rooms/HELLO/members/user123 for example
        db.collection("rooms").document(code)
            .collection("members").document(member.userId).set(member)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }

    // delete member doc from firebase when they leave the room
    fun removeMember(code: String, userId: String) {
        db.collection("rooms").document(code)
            .collection("members").document(userId).delete()
    }

    // listen for changes to members
    // oldest to newest
    fun listenToMembers(code: String, onChange: (List<Member>) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code).collection("members")
            .orderBy("joinedAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Error listening to members", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val members = snapshot.toObjects(Member::class.java)
                    onChange(members)
                }
            }
    }

    // For swiping functionality

    // listen for changes to started field
    fun listenToRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val room = snapshot.toObject(Room::class.java)
                    onChange(room)
                }
            }
    }

    // updates started field to true so everyone moves to swiping screen
    fun startRoom(code: String, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(code).update("started", true)
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }
}