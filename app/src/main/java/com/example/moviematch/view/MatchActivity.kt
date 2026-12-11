package com.example.moviematch.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.model.PosterTask

// final screen that shows the movie everyone matched on

class MatchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match)

        // pull the matched movie details sent over from SwipeActivity

        val movieTitle = findViewById<TextView>(R.id.movieTitle)
        val title = intent.getStringExtra(EXTRA_TITLE)
        if (title != null) {
            movieTitle.text = title
        }

        val movieGenres = findViewById<TextView>(R.id.movieGenres)
        val genres = intent.getStringExtra(EXTRA_GENRES)
        if (genres != null) {
            movieGenres.text = genres
        }

        val movieDescription = findViewById<TextView>(R.id.movieDescription)
        val description = intent.getStringExtra(EXTRA_DESCRIPTION)
        if (description != null) {
            movieDescription.text = description
        }

        // download the poster in the background, then update the UI on the main thread
        val poster = findViewById<ImageView>(R.id.poster)
        val posterUrl = intent.getStringExtra(EXTRA_POSTER)
        if (posterUrl != null) {
            PosterTask(posterUrl) { bitmap ->
                runOnUiThread {
                    // make sure the screen wasn't closed while the image was downloading
                    if (bitmap != null && !isDestroyed) {
                        poster.setImageBitmap(bitmap)
                    }
                }
            }.start()
        }

        // go back to the existing HomeActivity instead of stacking a new one on top
        val homeButton = findViewById<Button>(R.id.homeButton)
        homeButton.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

    }

    // shared intent keys so SwipeActivity and MatchActivity don't mistype
    companion object {
        const val EXTRA_TITLE : String = "title"
        const val EXTRA_GENRES : String = "genres"
        const val EXTRA_DESCRIPTION : String = "description"
        const val EXTRA_POSTER : String = "poster"
    }
}
