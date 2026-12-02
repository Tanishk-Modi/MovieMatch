package com.example.moviematch.view

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R

class SwipeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_swipe)

        val code = intent.getStringExtra("ROOM_CODE")
        val swipeRoomText = findViewById<TextView>(R.id.swipeRoomText)
        swipeRoomText.text = "Swiping in room " + code + " (movies coming soon)"
    }
}
