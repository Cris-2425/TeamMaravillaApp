package com.example.teammaravillaapp.model

data class UserList(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val background: ListBackground,
    val productIds: List<String> = emptyList()
)