package com.example.a22026_12_10.ui.repository

object TokenManager {
    var token = ""
        private set

    fun clearToken(){
        token = ""
    }
    fun setToken(newToken:String){
        token = newToken
    }

    var user = ""
        private set


}