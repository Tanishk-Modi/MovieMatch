package com.example.moviematch.model

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class VoteRepository {

    private val db : FirebaseFirestore = FirebaseFirestore.getInstance( )

    // one document per member per movie, so voting again just overwrites
    fun addVote( code : String, vote : Vote ) {
        db.collection( "rooms" ).document( code )
            .collection( "votes" ).document( vote.userId + "_" + vote.movieId ).set( vote )
    }

    fun listenToVotes( code : String, onChange : ( List<Vote> ) -> Unit ) : ListenerRegistration {
        return db.collection( "rooms" ).document( code ).collection( "votes" )
            .addSnapshotListener { snapshot, error ->
                if( error != null ) {
                    android.util.Log.e( "Firestore", "Error listening to votes", error )
                    return@addSnapshotListener
                }
                if( snapshot != null )
                    onChange( snapshot.toObjects( Vote::class.java ) )
            }
    }
}
