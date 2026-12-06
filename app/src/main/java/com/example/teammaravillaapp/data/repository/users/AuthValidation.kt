package com.example.teammaravillaapp.data.repository.users

import java.util.Locale

object AuthValidation {
    fun username(value: String) = value.trim().lowercase(Locale.ROOT)
    fun validUsername(value: String) = username(value).matches(Regex("[a-z0-9._-]{3,30}"))
    fun validPassword(value: String, registering: Boolean) = value.isNotBlank() &&
        (!registering || value.length >= 12) && value.toByteArray(Charsets.UTF_8).size <= 72
    fun validEmail(value: String) = value.trim().length <= 254 && value.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
}

enum class AuthProblem { VALIDATION, CREDENTIALS, DUPLICATE, NETWORK, SERVER, STORAGE }
class AuthFailure(val problem: AuthProblem) : Exception(problem.name)
