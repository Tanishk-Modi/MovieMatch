package com.example.moviematch.controller

import com.example.moviematch.model.Models
import com.example.moviematch.model.RoomRepository
import kotlin.random.Random

class RoomController {

    private val repo : RoomRepository = RoomRepository()

    fun start(onReady: (Boolean) -> Unit) {
        repo.signInAnonymously(onReady)
    }

    // creates random 5 digit room code like HJFKR
    fun generateRoomCode() : String {

        // no O because its too similar to zero
        val letters = "ABCDEFGHIJKLMNPQRSTUVWXYZ"
        var code = ""
        for (i in 1..5) {
            val randomIndex = Random.nextInt(letters.length)
            code += letters[randomIndex]
        }
        return code
    }

    // Calls onDone with the room code if it worked, or null if it failed
    fun createRoom(onDone: (String?) -> Unit) {
        val userId = repo.getUserId()
        if (userId == null) {
            onDone(null)
            return
        }

        val code = generateRoomCode()

        repo.roomExists(code) { exists ->
            if (exists) {
                // if code already taken
                createRoom(onDone)
            } else {
                val room = Models.Room(code, userId, System.currentTimeMillis())
                repo.createRoom(room) { success ->
                    if (success) {
                        onDone(code)
                    } else {
                        onDone(null)
                    }
                }
            }
        }
    }



}