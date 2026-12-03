package com.example.moviematch.controller

import com.example.moviematch.model.Room
import com.example.moviematch.model.Member
import com.example.moviematch.model.RoomRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlin.random.Random

class RoomController {

    private val repo : RoomRepository = RoomRepository()

    fun start(onReady: (Boolean) -> Unit) {
        repo.signInAnonymously(onReady)
    }

    // creates random 5 digit room code like HJFKR
    fun generateRoomCode() : String {
        val letters = "ABCDEFGHIJKLMNPQRSTUVWXYZ"
        var code = ""
        for (i in 1..5) {
            val randomIndex = Random.nextInt(letters.length)
            code += letters[randomIndex]
        }
        return code
    }

    fun createRoom(maxMembers: Int, userName: String = "Player 1", onDone: (String?) -> Unit) {
        val userId = repo.getUserId()
        if (userId == null) {
            onDone(null)
            return
        }

        val code = generateRoomCode()

        repo.roomExists(code) { exists ->
            if (exists) {
                createRoom(maxMembers, userName, onDone)
            } else {
                val room = Room(
                    code = code,
                    hostId = userId,
                    createdAt = System.currentTimeMillis(),
                    maxMembers = maxMembers
                )
                repo.createRoom(room) { roomSaved ->
                    if (roomSaved) {
                        val hostName = if (userName.isBlank()) "Player 1" else userName
                        val host = Member(userId, hostName, System.currentTimeMillis())
                        repo.addMember(code, host) { memberSaved ->
                            if (memberSaved) {
                                onDone(code)
                            } else {
                                onDone(null)
                            }
                        }
                    } else {
                        onDone(null)
                    }
                }
            }
        }
    }

    fun joinRoom(inputCode: String, userName: String = "", onDone: (Boolean, String) -> Unit) {
        val code = inputCode.trim().uppercase()
        val userId = repo.getUserId()

        if (code.length != 5) {
            onDone(false, "Room codes are 5 letters")
        } else if (userId == null) {
            onDone(false, "Not signed in")
        } else {
            repo.getRoom(code) { room ->
                if (room == null) {
                    onDone(false, "Room not found")
                } else if (room.started) {
                    onDone(false, "That room already started")
                } else {
                    repo.getMemberCount(code) { count ->
                        if (count == -1) {
                            onDone(false, "Couldn't check the room. Try again.")
                        } else if (count >= room.maxMembers) {
                            onDone(false, "Room is full")
                        } else {
                            val defaultName = "Player " + (count + 1)
                            val finalName = if (userName.isBlank()) defaultName else userName
                            val member = Member(userId, finalName, System.currentTimeMillis())
                            repo.addMember(code, member) { saved ->
                                if (saved) {
                                    onDone(true, code)
                                } else {
                                    onDone(false, "Couldn't join. Try again.")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun leaveRoom(code: String) {
        val userId = repo.getUserId()
        if (userId != null) {
            repo.removeMember(code, userId)
        }
    }

    fun watchMembers(code: String, onChange: (List<Member>) -> Unit): ListenerRegistration {
        return repo.listenToMembers(code, onChange)
    }

    fun getUserId(): String? {
        return repo.getUserId()
    }

    fun watchRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return repo.listenToRoom(code, onChange)
    }

    fun startRoom(code: String, onDone: (Boolean) -> Unit) {
        repo.startRoom(code, onDone)
    }

}