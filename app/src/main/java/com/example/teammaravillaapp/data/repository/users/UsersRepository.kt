package com.example.teammaravillaapp.data.repository.users

interface UsersRepository {
    suspend fun validateSession()

    suspend fun login(
        username: String,
        password: String,
        rememberMe: Boolean
    ): Boolean

    /** El registro no devuelve un token; el usuario debe iniciar sesión después. */
    suspend fun register(
        username: String,
        email: String,
        password: String,
        rememberMe: Boolean
    ): Boolean

    suspend fun logout()
}