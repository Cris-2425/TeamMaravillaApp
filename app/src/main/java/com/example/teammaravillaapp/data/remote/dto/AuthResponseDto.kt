package com.example.teammaravillaapp.data.remote.dto

data class BackendUserDto(val id: String, val username: String, val email: String)
data class AuthResponseDto(val accessToken: String, val tokenType: String, val expiresIn: Long, val user: BackendUserDto) {
    override fun toString() = "AuthResponseDto[REDACTED]"
}
