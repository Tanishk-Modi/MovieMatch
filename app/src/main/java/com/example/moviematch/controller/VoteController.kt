package com.example.moviematch.controller

import com.example.moviematch.model.Member
import com.example.moviematch.model.Movie
import com.example.moviematch.model.MovieAPI
import com.example.moviematch.model.RoomRepository
import com.example.moviematch.model.Vote
import com.example.moviematch.model.VoteRepository
import com.google.firebase.firestore.ListenerRegistration

class VoteController {

    private val roomRepo : RoomRepository = RoomRepository( )
    private val voteRepo : VoteRepository = VoteRepository( )
    private var api : MovieAPI? = null

    private var members : List<Member> = ArrayList<Member>( )
    private var votes : List<Vote> = ArrayList<Vote>( )
    private var memberListener : ListenerRegistration? = null
    private var voteListener : ListenerRegistration? = null
    private var matched : Boolean = false

    // everyone in a room asks for page 1, so they all get the same list in the same order
    fun loadMovies( onDone : ( ArrayList<Movie>? ) -> Unit ) {
        var task : MovieAPI = MovieAPI( 1, onDone )
        api = task
        task.start( )
    }

    fun getPosterUrl( movie : Movie ) : String? {
        return api?.getPosterUrl( movie.posterPath )
    }

    fun vote( code : String, movie : Movie, liked : Boolean ) {
        var userId : String = roomRepo.getUserId( ) ?: return
        voteRepo.addVote( code, Vote( userId, movie.id, liked ) )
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
        memberListener?.remove( )
        voteListener?.remove( )
    }

    private fun checkMatch( movies : ArrayList<Movie>, onMatch : ( Movie ) -> Unit ) {
        if( matched || members.size < 2 )
            return

        var match : Movie? = findMatch( movies )
        if( match != null ) {
            matched = true
            onMatch( match )
        }
    }

    private fun findMatch( movies : ArrayList<Movie> ) : Movie? {
        var memberIds : HashSet<String> = HashSet<String>( )
        for( member in members )
            memberIds.add( member.userId )

        for( movie in movies ) {
            var likedBy : HashSet<String> = HashSet<String>( )
            for( vote in votes ) {
                if( vote.movieId == movie.id && vote.liked && memberIds.contains( vote.userId ) )
                    likedBy.add( vote.userId )
            }
            if( likedBy.size >= memberIds.size )
                return movie
        }
        return null
    }
}
