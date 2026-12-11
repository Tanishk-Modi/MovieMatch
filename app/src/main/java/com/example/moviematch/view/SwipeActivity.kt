package com.example.moviematch.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.controller.VoteController
import com.example.moviematch.model.Movie
import com.example.moviematch.model.PosterTask
import com.example.moviematch.model.Preferences

// main swiping screen where everyone votes on movies until a match is found
class SwipeActivity : AppCompatActivity() {

    private var page: Int = 1

    private val controller : VoteController = VoteController( )

    private var code : String = ""
    private var movies : ArrayList<Movie> = ArrayList<Movie>( )
    private var index : Int = 0
    private var matchOpened : Boolean = false // only open once

    private lateinit var preferences : Preferences
    private lateinit var progressText : TextView
    private lateinit var poster : ImageView
    private lateinit var movieTitle : TextView
    private lateinit var movieGenres : TextView
    private lateinit var movieDetails : TextView
    private lateinit var movieDescription : TextView
    private lateinit var movieCard : View
    private lateinit var voteButtons : View
    private lateinit var waitingText : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_swipe)

        val roomCode = intent.getStringExtra("ROOM_CODE")
        if (roomCode != null) {
            code = roomCode
        }

        // keep our place in the movie list if the screen rotates
        if (savedInstanceState != null) {
            index = savedInstanceState.getInt(KEY_INDEX, 0)
        }
        preferences = Preferences(this)

        progressText = findViewById( R.id.progressText )
        poster = findViewById( R.id.poster )
        movieTitle = findViewById( R.id.movieTitle )
        movieGenres = findViewById( R.id.movieGenres )
        movieDetails = findViewById( R.id.movieDetails )
        movieDescription = findViewById( R.id.movieDescription )
        movieCard = findViewById( R.id.movieCard )
        voteButtons = findViewById( R.id.voteButtons )
        waitingText = findViewById( R.id.waitingText )

        var likeButton : Button = findViewById( R.id.likeButton )
        likeButton.setOnClickListener { vote( true ) }
        var dislikeButton : Button = findViewById( R.id.dislikeButton )
        dislikeButton.setOnClickListener { vote( false ) }

        // fetch the first page of movies from the API
        showMessage( "Loading movies..." )
        controller.loadMovies(page) { list ->
            runOnUiThread {
                if( !isDestroyed )
                    onMoviesLoaded( list )
            }
        }
    }

    // save current index before screen rotation destroys the activity
    override fun onSaveInstanceState( outState : Bundle ) {
        super.onSaveInstanceState( outState )
        outState.putInt( KEY_INDEX, index )
    }

    override fun onDestroy( ) {
        super.onDestroy( )
        controller.stopWatching( )
    }

    fun onMoviesLoaded( list: ArrayList<Movie>? ) {
        if (list == null || list.isEmpty()) {
            showMessage("Couldn't load movies. Check your internet.")
            return
        }
        movies = list

        // start listening for a match from anyone in the room
        controller.watchForMatch(code, movies) { movie ->
            runOnUiThread { openMatch(movie) }
        }
        updateView()
    }

    // hides the card and shows a message in the middle of the screen
    fun showMessage( message : String ) {
        movieCard.visibility = View.GONE
        voteButtons.visibility = View.GONE
        progressText.visibility = View.GONE
        waitingText.visibility = View.VISIBLE
        waitingText.text = message
    }

    // show the current movie, or the waiting message when we run out
    fun updateView( ) {
        if( index >= movies.size ) {
//            showMessage( "You voted on every movie.\nWaiting for others..." )
//            return
            page++
            showMessage("Loading more movies...")

            // If a user finishes the first page of 20 movies, give them the next page of 20
            controller.loadMovies(page){ list ->
                runOnUiThread{
                    if (!isDestroyed && !matchOpened){
                        if (list != null && list.isNotEmpty()){
                            movies.addAll(list)
                            updateView()
                        }
                        else{
                            showMessage("Couldn't load more movies.")
                        }
                    }
                }
            }
            return

        }

        movieCard.visibility = View.VISIBLE
        voteButtons.visibility = View.VISIBLE
        progressText.visibility = View.VISIBLE
        waitingText.visibility = View.GONE

        var movie : Movie = movies[index]
        progressText.text = "Room " + code + "  ·  " + ( index + 1 ) + " / " + movies.size
        movieTitle.text = movie.title

        // what shows on the card depends on the toggles in Settings
        movieGenres.text = movie.genres.joinToString( ", " )
        movieGenres.visibility = if( preferences.getShowGenres( ) ) View.VISIBLE else View.GONE
        movieDescription.text = movie.overview
        movieDescription.visibility = if( preferences.getShowDescriptions( ) ) View.VISIBLE else View.GONE

        val details = ArrayList<String>()
        if (preferences.getShowReleaseDates() && movie.releaseDate.isNotEmpty()) {
            details.add(movie.releaseDate)
        }
        if (preferences.getShowRatings()) {
            details.add("★ " + String.format("%.1f", movie.voteAverage))
        }
        movieDetails.text = details.joinToString( "  ·  " )
        movieDetails.visibility = if( details.isEmpty( ) ) View.GONE else View.VISIBLE

        loadPoster( movie )
    }

    // downloads the poster on a background thread
    fun loadPoster( movie: Movie ) {
        poster.setImageResource(R.drawable.poster_placeholder)
        val url = controller.getPosterUrl(movie)
        if ( url == null ) {
            return
        }

        val forIndex = index
        PosterTask( url ) { bitmap ->
            runOnUiThread {
                // ignore the image if the user already swiped past this movie
                if ( bitmap != null && forIndex == index && !isDestroyed ) {
                    poster.setImageBitmap( bitmap )
                }
            }
        }.start()
    }

    // send vote to firebase and move to the next movie
    fun vote( liked : Boolean ) {
        if( index >= movies.size )
            return

        controller.vote( code, movies[index], liked )
        index++
        updateView( )
    }

    // jump to MatchActivity and pass along the winning movie's details
    fun openMatch( movie : Movie ) {
        if( matchOpened || isDestroyed )
            return
        matchOpened = true

        var intent : Intent = Intent( this, MatchActivity::class.java )
        intent.putExtra( MatchActivity.EXTRA_TITLE, movie.title )
        intent.putExtra( MatchActivity.EXTRA_GENRES, movie.genres.joinToString( ", " ) )
        intent.putExtra( MatchActivity.EXTRA_DESCRIPTION, movie.overview )
        intent.putExtra( MatchActivity.EXTRA_POSTER, controller.getPosterUrl( movie ) )
        startActivity( intent )
        finish( )
    }

    companion object {
        private const val KEY_INDEX : String = "index"
    }
}
