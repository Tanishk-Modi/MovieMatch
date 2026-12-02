package com.example.moviematch.model

import android.content.Context
import android.content.SharedPreferences

class Preferences {

    private var preferences : SharedPreferences

    constructor(context: Context){
        this.preferences = context.getSharedPreferences(
            "MovieMatchPreferences", Context.MODE_PRIVATE)
    }

    fun setUserName(name: String){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putString("UserName", name)
        editor.apply()
    }
    fun getUserName(): String{
        return preferences.getString("UserName","User") ?: "User"
    }

    fun setShowRatings(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showRatings", enabled)
        editor.apply()
    }
    fun getShowRatings(): Boolean{
        return preferences.getBoolean("showRatings", true)
    }

    fun setShowDescriptions(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showDescriptions", enabled)
        editor.apply()
    }
    fun getShowDescriptions(): Boolean{
        return preferences.getBoolean("showDescriptions", true)
    }

    fun setShowReleaseDates(enabled: Boolean){
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showReleaseDates", enabled)
        editor.apply()
    }
    fun getShowReleaseDates(): Boolean{
        return preferences.getBoolean("showReleaseDates", true)
    }

    fun setShowGenres(enabled: Boolean){
        var editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("showGenres", enabled)
        editor.apply()
    }
    fun getShowGenres(): Boolean{
        return preferences.getBoolean("showGenres", true)
    }

}