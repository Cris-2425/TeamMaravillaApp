package com.example.teammaravillaapp.data.remote.datasource.users

import com.example.teammaravillaapp.data.remote.api.AuthApi
import com.example.teammaravillaapp.data.remote.dto.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteAuthDataSourceImpl @Inject constructor(private val api: AuthApi) : RemoteAuthDataSource {
    override suspend fun login(name: String, password: String) = api.login(LoginRequestDto(name, password))
    override suspend fun register(name: String, email: String, password: String) = api.register(RegisterRequestDto(name, email, password))
    override suspend fun me() = api.me()
}
