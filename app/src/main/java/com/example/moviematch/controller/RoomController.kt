package com.example.moviematch.controller

import com.example.moviematch.model.RoomRepository

class RoomController {

    private val repo : RoomRepository = RoomRepository()

    fun start(onReady: (Boolean) -> Unit) {
        repo.signInAnonymously(onReady)
    }

}