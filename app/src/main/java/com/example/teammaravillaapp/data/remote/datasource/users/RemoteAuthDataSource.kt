package com.example.teammaravillaapp.data.remote.datasource.users

import com.example.teammaravillaapp.data.remote.dto.*

interface RemoteAuthDataSource {
    suspend fun login(name: String, password: String): AuthResponseDto
    suspend fun register(name: String, email: String, password: String): BackendUserDto
    suspend fun me(): BackendUserDto
}
