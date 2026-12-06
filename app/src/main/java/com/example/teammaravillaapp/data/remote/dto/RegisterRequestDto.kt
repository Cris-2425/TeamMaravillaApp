package com.example.teammaravillaapp.data.remote.dto

data class RegisterRequestDto(val username: String, val email: String, val password: String) {
    override fun toString() = "RegisterRequestDto[REDACTED]"
}
