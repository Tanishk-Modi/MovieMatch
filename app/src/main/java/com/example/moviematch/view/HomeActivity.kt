package com.example.moviematch.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.controller.RoomController
import com.google.android.gms.ads.MobileAds

//For API test//////////////////////////////////
import com.example.moviematch.model.MovieAPI
import android.util.Log
////////////////////////////////////////////////

class HomeActivity : AppCompatActivity() {

    private val controller = RoomController()
    private lateinit var statusText: TextView
    private var ready = false

    private fun openRoom(code: String) {
        val intent = Intent(this, RoomActivity::class.java)
        // send room code data
        intent.putExtra("ROOM_CODE", code)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // start up the ads SDK early so the lobby banner is ready to load
        MobileAds.initialize(this) { }

        //For API test//////////////////////////////////
        // Filter Logcat using the tag MovieTest to see the results.
//        var task = MovieAPI(1) { movies ->
//
//            if (movies != null){
//
//                Log.d("MovieTest", "Movies retrieved: " + movies.size)
//
//                for (movie in movies){
//                    Log.d("MovieTest", "ID: " + movie.id)
//                    Log.d("MovieTest", "Title: " + movie.title)
//                    Log.d("MovieTest", "Overview: " + movie.overview)
//                    Log.d("MovieTest", "Genres: " + movie.genres)
//                    Log.d("MovieTest", "Poster: " + movie.posterPath)
//                    Log.d("MovieTest", "Release Date: " + movie.releaseDate)
//                    Log.d("MovieTest", "Rating: " + movie.voteAverage)
//                }
//            }
//            else{
//                Log.w("MovieTest", "Failed to retrieve movies")
//            }
//        }
//
//        task.start()
        ////////////////////////////////////////////////


        statusText = findViewById(R.id.statusText)
        val createButton = findViewById<Button>(R.id.createButton)
        val joinButton = findViewById<Button>(R.id.joinButton)
        val sizeText = findViewById<TextView>(R.id.sizeText)
        val sizeSeekBar = findViewById<SeekBar>(R.id.sizeSeekBar)
        val codeInput = findViewById<EditText>(R.id.codeInput)

        // not clickable until we sign in
        createButton.isEnabled = false
        joinButton.isEnabled = false

        // listener runs whenever user drags slider
        // 1st of two GUI components requirement (SeekBar)
        sizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                sizeText.text = "Room size: " + (progress + 2)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { }
            override fun onStopTrackingTouch(seekBar: SeekBar?) { }
        })

        // if callback is successful, we are ready
        controller.start { success ->
            if (success) {
                ready = true
                statusText.text = "Ready!"
                createButton.isEnabled = true
                joinButton.isEnabled = true
            } else {
                statusText.text = "Couldn't connect. Check your internet."
            }
        }

        val preferences = com.example.moviematch.model.Preferences(this)

        // click listeners for the buttons we have
        createButton.setOnClickListener {
            val maxMembers = sizeSeekBar.progress + 2
            val userName = preferences.getUserName()
            statusText.text = "Creating room..."
            controller.createRoom(maxMembers, userName) { code ->
                if (code != null) {
                    openRoom(code)
                } else {
                    statusText.text = "Couldn't create room. Try again."
                }
            }
        }

        joinButton.setOnClickListener {
            statusText.text = "Joining..."
            val userName = preferences.getUserName()
            controller.joinRoom(codeInput.text.toString(), userName) { success, message ->
                if (success) {
                    openRoom(message)   // on success, message holds the room code
                } else {
                    statusText.text = message
                }
            }
        }

        val settingsButton = findViewById<Button>(R.id.settingsButton)
        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

    }

    // coming back from a room: clear the old text
    override fun onResume() {
        super.onResume()
        if (ready) {
            statusText.text = "Ready!"
        }
    }
}