package com.example.moviematch.view

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.controller.RoomController
import com.google.firebase.firestore.ListenerRegistration

class RoomActivity : AppCompatActivity() {

    private val controller = RoomController()
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room)

        val code = intent.getStringExtra("ROOM_CODE")
        if (code == null) {
            finish()   // no code means nothing to show so close this screen
            return
        }

        val roomCodeText = findViewById<TextView>(R.id.roomCodeText)
        val memberCountText = findViewById<TextView>(R.id.memberCountText)
        val memberList = findViewById<ListView>(R.id.memberList)

        roomCodeText.text = "Room code: " + code

        // adapter connects list of data to the ListView
        val names = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        memberList.adapter = adapter

        // runs once and then again every time someone joins
        listener = controller.watchMembers(code) { members ->
            names.clear()
            for (member in members) {
                names.add(member.name)
            }
            adapter.notifyDataSetChanged()   // tells the ListView "the data changed, redraw"
            memberCountText.text = "Members: " + members.size
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        listener?.remove()   // stop listening when the screen closes
    }
}