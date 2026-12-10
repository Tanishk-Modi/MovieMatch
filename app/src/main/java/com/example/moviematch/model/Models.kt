package com.example.moviematch.model

    //Stores room info and current status
    data class Room(
        val code: String = "",
        val hostId: String = "",
        val createdAt: Long = 0,
        val maxMembers: Int = 2,
        val started: Boolean = false
    )

    //Represents a user who has joined a room
    data class Member(
        val userId: String = "",
        val name: String = "",
        val joinedAt: Long = 0
    )

    //Stores Movie info retrieved from TMDB API
    data class Movie(
        val id: Int = 0,
        val title: String = "",
        val overview: String = "",
        val posterPath: String? = null,
        val genres: List<String> = emptyList(),
        val releaseDate: String = "",
        val voteAverage: Double = 0.0
    )

    //Represents user's like or dislike for a Movie
    data class Vote(
        val userId: String = "",
        val movieId: Int = 0,
        val liked: Boolean = false
    )
