package com.example.moviematch.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.model.PosterTask

class MatchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match)

        // show the matched movie sent by SwipeActivity
        var movieTitle : TextView = findViewById( R.id.movieTitle )
        movieTitle.text = intent.getStringExtra( EXTRA_TITLE ) ?: ""
        var movieGenres : TextView = findViewById( R.id.movieGenres )
        movieGenres.text = intent.getStringExtra( EXTRA_GENRES ) ?: ""
        var movieDescription : TextView = findViewById( R.id.movieDescription )
        movieDescription.text = intent.getStringExtra( EXTRA_DESCRIPTION ) ?: ""

        var poster : ImageView = findViewById( R.id.poster )
        var posterUrl : String? = intent.getStringExtra( EXTRA_POSTER )
        if( posterUrl != null ) {
            PosterTask( posterUrl ) { bitmap ->
                runOnUiThread {
                    if( bitmap != null && !isDestroyed )
                        poster.setImageBitmap( bitmap )
                }
            }.start( )
        }

        // go back to the existing home screen instead of stacking a new one
        var homeButton : Button = findViewById( R.id.homeButton )
        homeButton.setOnClickListener {
            var intent : Intent = Intent( this, HomeActivity::class.java )
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity( intent )
            finish( )
        }
    }

    companion object {
        const val EXTRA_TITLE : String = "title"
        const val EXTRA_GENRES : String = "genres"
        const val EXTRA_DESCRIPTION : String = "description"
        const val EXTRA_POSTER : String = "poster"
    }
}
