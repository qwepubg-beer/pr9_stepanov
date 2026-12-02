package com.example.pr8_stepanov
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import com.google.gson.JsonElement
import retrofit2.http.Query

interface RestCountriesApi {

    // Эндпоинт для поиска по названию
    @GET("name/{name}")
    suspend fun getCountryByName(
        @Path("name") name: String
    ): Response<JsonElement>
}