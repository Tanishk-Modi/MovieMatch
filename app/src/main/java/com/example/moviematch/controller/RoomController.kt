package com.example.moviematch.controller

import com.example.moviematch.model.Room
import com.example.moviematch.model.Member
import com.example.moviematch.model.RoomRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlin.random.Random

// handles all logic for creating, joining, and managing rooms

class RoomController {

    private val repo : RoomRepository = RoomRepository()

    fun start(onReady: (Boolean) -> Unit) {
        // as soon as app starts
        repo.signInAnonymously(onReady)
    }

    // creates random 5 digit room code like HJFKR
    fun generateRoomCode() : String {
        // no O cuz its too similar to zero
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

        // someone else already has same code
        repo.roomExists(code) { exists ->
            if (exists) {
                // try again
                createRoom(maxMembers, userName, onDone)
            } else {
                val room = Room(
                    code = code,
                    hostId = userId,
                    createdAt = System.currentTimeMillis(),
                    maxMembers = maxMembers
                )

                // send room obj to firebase
                repo.createRoom(room) { roomSaved ->
                    if (roomSaved) {
                        // host is automatically player 1
                        val hostName: String
                        if (userName.isBlank()) {
                            hostName = "Player 1"
                        } else {
                            hostName = userName
                        }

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

        // lots of validation checks...
        if (code.length != 5) {
            onDone(false, "Room codes are 5 letters")
        } else if (userId == null) {
            onDone(false, "Not signed in")
        } else {
            // we are able to get room code
            repo.getRoom(code) { room ->
                if (room == null) {
                    onDone(false, "Room not found")
                } else if (room.started) {
                    onDone(false, "That room already started")
                } else {
                    // room size validation
                    repo.getMemberCount(code) { count ->
                        if (count == -1) {
                            onDone(false, "Couldn't check the room. Try again.")
                        } else if (count >= room.maxMembers) {
                            onDone(false, "Room is full")

                        // everything works, create member
                        } else {
                            val defaultName = "Player " + (count + 1)

                            val finalName : String
                            if (userName.isBlank()) {
                                finalName = defaultName
                            } else {
                                finalName = userName
                            }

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

    // removes user from room's member list in firebase
    fun leaveRoom(code: String) {
        val userId = repo.getUserId()
        if (userId != null) {
            repo.removeMember(code, userId)
        }
    }

    // listener for member list changes
    fun watchMembers(code: String, onChange: (List<Member>) -> Unit): ListenerRegistration {
        return repo.listenToMembers(code, onChange)
    }

    fun getUserId(): String? {
        return repo.getUserId()
    }

    // listener for things like host clicking start
    fun watchRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return repo.listenToRoom(code, onChange)
    }

    fun startRoom(code: String, onDone: (Boolean) -> Unit) {
        repo.startRoom(code, onDone)
    }

}