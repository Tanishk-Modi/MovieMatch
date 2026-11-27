package com.example.moviematch.view

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.controller.RoomController

class HomeActivity : AppCompatActivity() {

    private val controller = RoomController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val statusText = findViewById<TextView>(R.id.statusText)
        val createButton = findViewById<Button>(R.id.createButton)
        val joinButton = findViewById<Button>(R.id.joinButton)

        // not clickable until we sign in
        createButton.isEnabled = false
        joinButton.isEnabled = false

        // if callback is successful, we are ready
        controller.start { success ->
            if (success) {
                statusText.text = "Ready!"
                createButton.isEnabled = true
                joinButton.isEnabled = true
            } else {
                statusText.text = "Couldn't connect. Check your internet."
            }
        }

        createButton.setOnClickListener {
            statusText.text = "Creating room..."
            controller.createRoom { code ->
                if (code != null) {
                    statusText.text = "Room created: " + code
                } else {
                    statusText.text = "Couldn't create room. Try again."
                }
            }
        }

        joinButton.setOnClickListener {
            //code
        }

    }
}