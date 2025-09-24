package com.example.yamanturkoz.marketinventorytrackingapp.json


import com.example.yamanturkoz.marketinventorytrackingapp.db.Product
import retrofit2.Call
import retrofit2.http.GET


interface ApiService {
    @GET("b/FUAG")
    fun getMovies(): Call<List<Product>>
}