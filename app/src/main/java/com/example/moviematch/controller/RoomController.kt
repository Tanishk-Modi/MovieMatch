package com.example.moviematch.controller

import com.example.moviematch.model.Room
import com.example.moviematch.model.Member
import com.example.moviematch.model.RoomRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlin.random.Random

// handles all logic for creating, joining, and managing rooms

class RoomController {

    private val repo : RoomRepository = RoomRepository()

    fun start(onSignIn: (Boolean) -> Unit) {
        // as soon as app starts
        repo.signInAnonymously(onSignIn) // pass callback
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

    fun createRoom(maxMembers: Int, userName: String = "Player 1", onRoomCreated: (roomCode: String?) -> Unit) {

        // first check if user is signed in
        val userId = repo.getUserId()
        if (userId == null) {
            onRoomCreated(null)
            return
        }

        val roomCode = generateRoomCode()

        // check for duplicate rooms
        repo.roomExists(roomCode) { exists ->
            if (exists) {
                // try again with new code
                createRoom(maxMembers, userName, onRoomCreated)
            } else {
                // build room obj
                val room = Room(
                    code = roomCode,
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

                        // create member obj for host
                        val host = Member(userId, hostName, System.currentTimeMillis())

                        // add host to room
                        repo.addMember(roomCode, host) { memberSaved ->
                            if (memberSaved) {
                                onRoomCreated(roomCode)
                            } else {
                                onRoomCreated(null)
                            }
                        }
                    // room saving failed for some reason
                    } else {
                        onRoomCreated(null)
                    }
                }
            }
        }
    }

    fun joinRoom(inputCode: String, userName: String = "", onJoinResult: (Boolean, String) -> Unit) {

        val roomCode = inputCode.trim().uppercase()
        val userId = repo.getUserId()

        // lots of validation checks...
        if (roomCode.length != 5) {
            onJoinResult(false, "Room codes are 5 letters")
        } else if (userId == null) {
            onJoinResult(false, "Not signed in")
        } else {

            // code is fine, but check if room exists or has alr started
            repo.getRoom(roomCode) { room ->
                if (room == null) {
                    onJoinResult(false, "Room not found")
                } else if (room.started) {
                    onJoinResult(false, "That room already started")
                } else {

                    // room is valid but now check capacity
                    repo.getMemberCount(roomCode) { memberCount ->
                        if (memberCount == -1) {
                            onJoinResult(false, "Couldn't check the room. Try again.")
                        } else if (memberCount >= room.maxMembers) {
                            onJoinResult(false, "Room is full")
                        } else {

                            // everything works, create member
                            val defaultName = "Player " + (memberCount + 1)

                            val finalName : String
                            if (userName.isBlank()) {
                                finalName = defaultName
                            } else {
                                finalName = userName
                            }

                            // create obj and add to firebase
                            val member = Member(userId, finalName, System.currentTimeMillis())
                            repo.addMember(roomCode, member) { saved ->
                                if (saved) {
                                    onJoinResult(true, roomCode)
                                } else {
                                    onJoinResult(false, "Couldn't join. Try again.")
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

    // listener for things like host clicking start
    fun watchRoom(code: String, onChange: (Room?) -> Unit): ListenerRegistration {
        return repo.listenToRoom(code, onChange)
    }

    fun getUserId(): String? {
        return repo.getUserId()
    }

    fun startRoom(roomCode: String, onRoomStarted: (Boolean) -> Unit) {
        repo.startRoom(roomCode, onRoomStarted)
    }

}