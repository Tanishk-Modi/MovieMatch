package com.example.moviematch.view

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.moviematch.R
import com.example.moviematch.model.Preferences

class SettingsActivity : AppCompatActivity() {

    private lateinit var preferences : Preferences
    private lateinit var nameInput : EditText
    private lateinit var showGenres : CheckBox
    private lateinit var showDescriptions : CheckBox
    private lateinit var showReleaseDates : CheckBox
    private lateinit var showRatings : CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        preferences = Preferences( this )

        // fill the screen with what was saved before
        nameInput = findViewById( R.id.nameInput )
        nameInput.setText( preferences.getUserName( ) )
        showGenres = findViewById( R.id.showGenres )
        showGenres.isChecked = preferences.getShowGenres( )
        showDescriptions = findViewById( R.id.showDescriptions )
        showDescriptions.isChecked = preferences.getShowDescriptions( )
        showReleaseDates = findViewById( R.id.showReleaseDates )
        showReleaseDates.isChecked = preferences.getShowReleaseDates( )
        showRatings = findViewById( R.id.showRatings )
        showRatings.isChecked = preferences.getShowRatings( )

        var saveButton : Button = findViewById( R.id.saveButton )
        saveButton.setOnClickListener { save( ) }
        var backButton : Button = findViewById( R.id.backButton )
        backButton.setOnClickListener { finish( ) }
    }

    fun save( ) {
        var name : String = nameInput.text.toString( ).trim( )
        if( name.isNotEmpty( ) )
            preferences.setUserName( name )

        preferences.setShowGenres( showGenres.isChecked )
        preferences.setShowDescriptions( showDescriptions.isChecked )
        preferences.setShowReleaseDates( showReleaseDates.isChecked )
        preferences.setShowRatings( showRatings.isChecked )

        Toast.makeText( this, "Settings saved", Toast.LENGTH_SHORT ).show( )
        finish( )
    }
}
