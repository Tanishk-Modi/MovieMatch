package com.example.moviematch.model

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

// downloads one poster image on a background thread
class PosterTask : Thread {

    // onDone is called from the background thread.
    // the Activity must use runOnUiThread { } to show the image
    private var onDone : ( Bitmap? ) -> Unit

    private var url : String

    constructor( url : String, onDone : ( Bitmap? ) -> Unit ) {
        this.url = url
        this.onDone = onDone
    }

    override fun run( ) {
        super.run( )

        var bitmap : Bitmap? = null
        try {
            var connection : HttpURLConnection = URL( url ).openConnection( ) as HttpURLConnection
            try {
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                var iStream : InputStream = connection.getInputStream( )
                bitmap = BitmapFactory.decodeStream( iStream )
                iStream.close( )
            } finally {
                connection.disconnect( )
            }
        } catch( e : Exception ) {
            Log.w( "PosterTask", "exception: " + e.message )
        }

        onDone( bitmap )
    }
}
