package com.example.teammaravillaapp.data.remote.api

import com.example.teammaravillaapp.data.remote.dto.ProductDto
import retrofit2.http.GET

interface ProductApi {
    @GET("api/products") suspend fun getAll(): List<ProductDto>
}
