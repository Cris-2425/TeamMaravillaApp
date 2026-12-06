package com.example.teammaravillaapp.data.remote.api

import com.example.teammaravillaapp.data.remote.dto.*
import retrofit2.http.*

interface AuthApi {
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequestDto): AuthResponseDto
    @POST("api/auth/register") suspend fun register(@Body request: RegisterRequestDto): BackendUserDto
    @GET("api/auth/me") suspend fun me(): BackendUserDto
}
