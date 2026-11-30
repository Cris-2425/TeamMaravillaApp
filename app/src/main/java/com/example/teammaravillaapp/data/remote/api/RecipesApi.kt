package com.example.teammaravillaapp.data.remote.api

import com.example.teammaravillaapp.data.remote.dto.RecipeDto
import retrofit2.http.GET
import retrofit2.http.Path

interface RecipesApi {
    @GET("api/recipes") suspend fun getAll(): List<RecipeDto>
    @GET("api/recipes/{id}") suspend fun getById(@Path("id") id: Int): RecipeDto
}
