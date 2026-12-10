package com.example.moviematch.model

import android.util.Log
import java.io.InputStream
import java.net.URL
import java.net.HttpURLConnection
import java.util.Scanner
import org.json.JSONObject

class MovieAPI : Thread {

    //Hardcoded token
    private val apiToken = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJjYjEyZjY4Y2NkMzkwZGQ4MGI3ZTZlN2Y5MWRhMjEzMCIsIm5iZiI6MTc5NjA3NzMxOS4zMjcwMDAxLCJzdWIiOiI2YjBkZjcwN2JhOThmM2VhMDY2MjY1NjkiLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.PnVtu2Ml4DBW80-tsxOp3MOndrrdkyWDjWAiDbYKPuE"
    private val baseUrl = "https://api.themoviedb.org/3"
    private val imageBaseUrl = "https://image.tmdb.org/t/p/w500"

    // onDone is called from the background thread.
    // if it changes the screen, the Activity must use runOnUiThread { }
    private var onDone: (ArrayList<Movie>?) -> Unit //Whatever caller wants done after movies retrieved from API

    private var page: Int //App fetches a page of 20 movies from the API

    //Sets page number and onDone function
    constructor(page: Int, onDone: (ArrayList<Movie>?) -> Unit){
        this.onDone = onDone
        this.page = page
    }

    //Fetches a page of movies from TMDB API on a background thread
    //Parses the result, and calls onDone with the result
    override fun run() {
        super.run()

        var result: String = ""
        var movies: ArrayList<Movie>? = null

        try {

            //URL to the specific page number we chose
            var url: URL = URL(
                "$baseUrl/discover/movie?sort_by=popularity.desc&page=$page&include_adult=false"
            )

            var connection: HttpURLConnection = url.openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "GET"

                connection.setRequestProperty("Authorization", "Bearer $apiToken")

                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                var iStream: InputStream = connection.getInputStream()

                var scan: Scanner = Scanner(iStream)

                while (scan.hasNextLine()) {
                    result += scan.nextLine()
                }

                scan.close()

                movies = parseMovies(result)
            } finally {
                connection.disconnect()
            }
        }
        catch(e : Exception) {
            Log.w("MovieApi", "exception: " + e.message)
        }

        onDone(movies)
    }

    //Converts JSON response into an ArrayList of MovieObjects we can use
    private fun parseMovies(result: String): ArrayList<Movie>{
        var json: JSONObject = JSONObject(result)

        var movieArray = json.getJSONArray("results")
        var movies: ArrayList<Movie> = ArrayList<Movie>()

        for (i in 0 until movieArray.length()){
            var movieJson = movieArray.getJSONObject(i)

            var movie : Movie = parseMovie(movieJson)

            movies.add(movie)
        }
        return movies
    }

    //Extracts info from a JSON object to create a Movie object
    private fun parseMovie(json: JSONObject): Movie{

        var genres: ArrayList<String> = ArrayList<String>()
        var genreArray = json.getJSONArray("genre_ids")

        for (i in 0 until genreArray.length()){
            var genreId : Int = genreArray.getInt(i)
            genres.add(getGenreName(genreId))
        }

        var movie = Movie(
            id = json.getInt("id"),
            title = json.getString("title"),
            overview = json.optString("overview"),
            posterPath =
                if (json.isNull("poster_path")){
                    null
                }
                else{
                    json.getString("poster_path")
                },
            genres = genres,
            releaseDate = json.optString("release_date"),
            voteAverage = json.optDouble("vote_average", 0.0)
        )

        return movie
    }

    //Combines image base URL and poster path to get the URL for the movie's poster
    fun getPosterUrl(posterPath: String?): String? {
        if (posterPath == null){
            return null
        }

        return imageBaseUrl + posterPath
    }


    // Function to take in a TMDB integer ID and return actual name of genre
    fun getGenreName(genreId : Int): String {
        when (genreId) {
            28 -> return "Action"
            12 -> return "Adventure"
            16 -> return "Animation"
            35 -> return "Comedy"
            80 -> return "Crime"
            99 -> return "Documentary"
            18 -> return "Drama"
            10751 -> return "Family"
            14 -> return "Fantasy"
            36 -> return "History"
            27 -> return "Horror"
            10402 -> return "Music"
            9648 -> return "Mystery"
            10749 -> return "Romance"
            878 -> return "Science Fiction"
            10770 -> return "TV Movie"
            53 -> return "Thriller"
            10752 -> return "War"
            37 -> return "Western"
            else -> return "Unknown"
        }
    }


}