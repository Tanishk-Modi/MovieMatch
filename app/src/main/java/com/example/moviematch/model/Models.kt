package com.example.moviematch.model

class Models {

    data class Room(
        val code: String = "",
        val hostId: String = "",
        val createdAt: Long = 0,
        val maxMembers: Int = 2,
        val started: Boolean = false
    )

    data class Member(
        val userId: String = "",
        val name: String = "",
        val joinedAt: Long = 0
    )

}