package com.example.moviematch.model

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

    data class Movie(
        val id: Int = 0,
        val title: String = "",
        val overview: String = "",
        val posterPath: String? = null,
        val genres: List<String> = emptyList(),
        val releaseDate: String = "",
        val voteAverage: Double = 0.0
    )


    data class Vote(
        val userId: String = "",
        val movieId: Int = 0,
        val liked: Boolean = false
    )
