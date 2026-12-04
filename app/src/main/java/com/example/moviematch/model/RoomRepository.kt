package com.example.moviematch.model

import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot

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

    fun signInAnonymously(onDone: (Boolean) -> Unit) {
        if (auth.currentUser != null) {
            onDone(true)
            return
        }
        auth.signInAnonymously().addOnCompleteListener(object : OnCompleteListener<AuthResult> {
            override fun onComplete(task: Task<AuthResult>) {
                onDone(task.isSuccessful)
            }
        })
    }

    // firebase database stuff

    private val db = FirebaseFirestore.getInstance()

    fun roomExists(code: String, onResult: (Boolean) -> Unit) {
        db.collection("rooms").document(code).get()
            .addOnCompleteListener(object : OnCompleteListener<DocumentSnapshot> {
                override fun onComplete(task: Task<DocumentSnapshot>) {
                    if (task.isSuccessful) {
                        val document = task.result
                        onResult(document.exists())
                    } else {
                        onResult(false)
                    }
                }
            })
    }

    // save new room document to database
    fun createRoom(room: Room, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(room.code).set(room)
            .addOnCompleteListener(object : OnCompleteListener<Void> {
                override fun onComplete(task: Task<Void>) {
                    onDone(task.isSuccessful)
                }
            })
    }

    // converts into Room object
    fun getRoom(code: String, onResult: (Room?) -> Unit) {
        db.collection("rooms").document(code).get()
            .addOnCompleteListener(object : OnCompleteListener<DocumentSnapshot> {
                override fun onComplete(task: Task<DocumentSnapshot>) {
                    if (task.isSuccessful) {
                        val room = task.result.toObject(Room::class.java)
                        onResult(room)
                    } else {
                        onResult(null)
                    }
                }
            })
    }

    fun getMemberCount(code: String, onResult: (Int) -> Unit) {
        db.collection("rooms").document(code).collection("members").get()
            .addOnCompleteListener(object : OnCompleteListener<QuerySnapshot> {
                override fun onComplete(task: Task<QuerySnapshot>) {
                    if (task.isSuccessful) {
                        onResult(task.result.size())
                    } else {
                        onResult(-1)
                    }
                }
            })
    }

    fun addMember(code: String, member: Member, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(code)
            .collection("members").document(member.userId).set(member)
            .addOnCompleteListener(object : OnCompleteListener<Void> {
                override fun onComplete(task: Task<Void>) {
                    onDone(task.isSuccessful)
                }
            })
    }

    fun removeMember(code: String, userId: String) {
        db.collection("rooms").document(code)
            .collection("members").document(userId).delete()
    }

    // listen for changes to members
    fun listenToMembers(code: String, onChange: (List<Member>) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code).collection("members")
            .orderBy("joinedAt")
            .addSnapshotListener(object : EventListener<QuerySnapshot> {
                override fun onEvent(snapshot: QuerySnapshot?, error: FirebaseFirestoreException?) {
                    if (error != null) {
                        android.util.Log.e("Firestore", "Error listening to members", error)
                        return
                    }
                    if (snapshot != null) {
                        val members = snapshot.toObjects(Member::class.java)
                        onChange(members)
                    }
                }
            })
    }


    // For swiping functionality

    // listen for changes to started field
    fun listenToRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return db.collection("rooms").document(code)
            .addSnapshotListener(object : EventListener<DocumentSnapshot> {
                override fun onEvent(snapshot: DocumentSnapshot?, error: FirebaseFirestoreException?) {
                    if (snapshot != null) {
                        val room = snapshot.toObject(Room::class.java)
                        onChange(room)
                    }
                }
            })
    }

    // updates started field to true
    fun startRoom(code: String, onDone: (Boolean) -> Unit) {
        db.collection("rooms").document(code).update("started", true)
            .addOnCompleteListener(object : OnCompleteListener<Void> {
                override fun onComplete(task: Task<Void>) {
                    onDone(task.isSuccessful)
                }
            })
    }

}