package com.example.moviematch.model

import android.content.Context
import android.content.SharedPreferences

class Preferences {

    private var preferences : SharedPreferences

    //opens local SharedPreferences file for MovieMatch
    constructor(context: Context){
        this.preferences = context.getSharedPreferences(
            "MovieMatchPreferences", Context.MODE_PRIVATE)
    }

    //Save/retrieve user's name
    fun setUserName(name: String){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putString("UserName", name)
        editor.apply()
    }
    fun getUserName(): String{
        return preferences.getString("UserName","User") ?: "User"
    }

    //Save/retrieve whether movie ratings are displayed
    fun setShowRatings(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showRatings", enabled)
        editor.apply()
    }
    fun getShowRatings(): Boolean{
        return preferences.getBoolean("showRatings", true)
    }

    //Save/retrieve whether movie descriptions are displayed
    fun setShowDescriptions(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showDescriptions", enabled)
        editor.apply()
    }
    fun getShowDescriptions(): Boolean{
        return preferences.getBoolean("showDescriptions", true)
    }

    //Save/retrieve whether movie release dates are displayed
    fun setShowReleaseDates(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showReleaseDates", enabled)
        editor.apply()
    }
    fun getShowReleaseDates(): Boolean{
        return preferences.getBoolean("showReleaseDates", true)
    }

    //Save/retrieve whether movie genres are displayed
    fun setShowGenres(enabled: Boolean){
        var editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showGenres", enabled)
        editor.apply()
    }
    fun getShowGenres(): Boolean{
        return preferences.getBoolean("showGenres", true)
    }

}