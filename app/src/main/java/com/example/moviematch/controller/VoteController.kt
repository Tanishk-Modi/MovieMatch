package com.example.moviematch.controller

import com.example.moviematch.model.Member
import com.example.moviematch.model.Movie
import com.example.moviematch.model.MovieAPI
import com.example.moviematch.model.RoomRepository
import com.example.moviematch.model.Vote
import com.example.moviematch.model.VoteRepository
import com.google.firebase.firestore.ListenerRegistration

// main logic class for swiping screens and matching

class VoteController {

    private val roomRepo : RoomRepository = RoomRepository( )
    private val voteRepo : VoteRepository = VoteRepository( )
    private var api : MovieAPI? = null

    private var members : List<Member> = ArrayList<Member>( )
    private var votes : List<Vote> = ArrayList<Vote>( )
    private var memberListener : ListenerRegistration? = null
    private var voteListener : ListenerRegistration? = null
    private var matched : Boolean = false //  only one match

    // everyone in a room asks for page 1, so we all get the same movies in the same order
    fun loadMovies(page: Int, onDone : ( ArrayList<Movie>? ) -> Unit ) {
        var task : MovieAPI = MovieAPI( page, onDone )
        api = task
        task.start( )
    }

    fun getPosterUrl( movie : Movie ) : String? {
        if (api != null) {
            return api!!.getPosterUrl(movie.posterPath)
        }
        return null
    }

    // save user like or dislike to firebase
    fun vote(code: String, movie: Movie, liked: Boolean) {
        val userId = roomRepo.getUserId()
        if (userId == null) {
            return
        }
        voteRepo.addVote(code, Vote(userId, movie.id, liked))
    }

    // watches the room's members and votes, and calls onMatch once
    // with the first movie that every member liked
    fun watchForMatch( code : String, movies : ArrayList<Movie>, onMatch : ( Movie ) -> Unit ) {
        memberListener = roomRepo.listenToMembers( code ) { list ->
            members = list
            checkMatch( movies, onMatch )
        }
        voteListener = voteRepo.listenToVotes( code ) { list ->
            votes = list
            checkMatch( movies, onMatch )
        }
    }

    fun stopWatching( ) {
        if (memberListener != null) {
            memberListener?.remove()
        }
        if (voteListener != null) {
            voteListener?.remove()
        }
    }

    private fun checkMatch( movies : ArrayList<Movie>, onMatch : ( Movie ) -> Unit ) {
        // don't match twice
        if( matched || members.size < 2 )
            return

        var match : Movie? = findMatch( movies )
        if( match != null ) {
            matched = true
            onMatch( match )
        }
    }

    // returns the first movie that every current member liked or null if none yet
    private fun findMatch( movies : ArrayList<Movie> ) : Movie? {
        var memberIds : HashSet<String> = HashSet<String>( )
        for( member in members )
            memberIds.add( member.userId )

        for( movie in movies ) {
            var likedBy : HashSet<String> = HashSet<String>( )
            for( vote in votes ) {
                // only count likes from people still in the room
                if( vote.movieId == movie.id && vote.liked && memberIds.contains( vote.userId ) )
                    likedBy.add( vote.userId )
            }
            // matched when every member liked this movie
            if( likedBy.size >= memberIds.size )
                return movie
        }
        return null
    }
}
