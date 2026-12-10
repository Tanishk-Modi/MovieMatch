package com.example.moviematch.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.controller.RoomController
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.firebase.firestore.ListenerRegistration
import androidx.activity.OnBackPressedCallback

// Lobby screen where players wait for host to start and can see all members
class RoomActivity : AppCompatActivity() {

    private val controller = RoomController()
    private var memberListener: ListenerRegistration? = null
    private var roomListener: ListenerRegistration? = null
    private var adView: AdView? = null

    private var roomCode = ""
    private var isHost = false
    private var memberCount = 0
    private var swipeOpened = false   // makes sure we only open Swipe once

    private lateinit var startButton: Button
    private lateinit var waitingText: TextView

    // decides what the bottom of the screen shows depending on host or not
    private fun updateButtons() {
        if (isHost) {
            startButton.visibility = View.VISIBLE
            waitingText.visibility = View.GONE
            startButton.isEnabled = (memberCount >= 2)   // need at least 2 people
        } else {
            startButton.visibility = View.GONE
            waitingText.visibility = View.VISIBLE
        }
    }

    // switch screen from lobby to SwipeActivity
    private fun openSwipe() {
        if (swipeOpened) {
            return
        }
        swipeOpened = true

        val intent = Intent(this, SwipeActivity::class.java)
        intent.putExtra("ROOM_CODE", roomCode)
        startActivity(intent)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room)

        // make sure room code exists
        val code = intent.getStringExtra("ROOM_CODE")
        if (code == null) {
            finish()
            return
        }
        roomCode = code

        val roomCodeText = findViewById<TextView>(R.id.roomCodeText)
        val memberCountText = findViewById<TextView>(R.id.memberCountText)
        val memberList = findViewById<ListView>(R.id.memberList)
        startButton = findViewById(R.id.startButton)
        waitingText = findViewById(R.id.waitingText)

        roomCodeText.text = "Room code: " + roomCode

        // banner ad at the bottom of the lobby
        adView = findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView?.loadAd(adRequest)

        // add member list names to ListView
        val names = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        memberList.adapter = adapter

        // continuously update members as they join or leave
        memberListener = controller.watchMembers(roomCode) { members ->
            names.clear()
            for (member in members) {
                names.add(member.name)
            }
            adapter.notifyDataSetChanged()
            memberCount = members.size
            memberCountText.text = "Members: " + memberCount
            updateButtons()
        }

        // keeps watching the room, who the host is, and whether it has started
        roomListener = controller.watchRoom(roomCode) { room ->
            if (room != null) {
                isHost = (room.hostId == controller.getUserId())
                updateButtons()

                if (room.started) {
                    openSwipe()
                }
            }
        }

        startButton.setOnClickListener {
            startButton.isEnabled = false   // stops double taps
            controller.startRoom(roomCode) { success ->
                if (!success) {
                    Toast.makeText(this, "Couldn't start. Try again.", Toast.LENGTH_SHORT).show()
                    startButton.isEnabled = true
                }
            }
        }

        // open android share so people can text the code
        val shareButton = findViewById<Button>(R.id.shareButton)
        shareButton.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Join my MovieMatch room!")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Join my MovieMatch room to pick a movie together! Room code: $roomCode"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share room code via"))
        }

        val leaveButton = findViewById<Button>(R.id.leaveButton)
        leaveButton.setOnClickListener {
            controller.leaveRoom(roomCode)
            finish()
        }
        // make sure pressing the phone's back button also removes us from the room
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                controller.leaveRoom(roomCode)
                finish()
            }
        })

    }

    override fun onPause() {
        adView?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView?.resume()
    }

    // clean up ad and firebase listeners
    override fun onDestroy() {
        adView?.destroy()
        super.onDestroy()
        memberListener?.remove()
        roomListener?.remove()
    }
}