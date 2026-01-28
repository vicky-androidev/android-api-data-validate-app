package com.example.datavalidator

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PostalCodeApiService {
    @GET("api/{code}")
    suspend fun getLocationsForCode(@Path("code") code: String): Response<JsonElement>
}
