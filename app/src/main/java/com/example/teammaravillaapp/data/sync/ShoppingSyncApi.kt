package com.example.teammaravillaapp.data.sync

import com.example.teammaravillaapp.data.session.SessionLease
import retrofit2.http.*

data class ShoppingListDto(val id: String, val name: String, val background: String,
    val items: List<ShoppingItemDto>, val createdAt: String, val updatedAt: String)
data class ShoppingItemDto(val productId: String, val quantity: Int, val checked: Boolean,
    val position: Int, val addedAt: String)
data class CreateListBody(val id: String, val name: String, val background: String)
data class UpdateListBody(val name: String, val background: String)

data class PutItemBody(val quantity: Int, val checked: Boolean)

interface ShoppingSyncApi {
    @PUT("api/lists/{id}/items/{productId}") suspend fun putItem(@Tag lease: SessionLease, @Path("id") id: String, @Path("productId") productId: String, @Body body: PutItemBody): ShoppingItemDto
    @DELETE("api/lists/{id}/items/{productId}") suspend fun deleteItem(@Tag lease: SessionLease, @Path("id") id: String, @Path("productId") productId: String)

    @GET("api/lists") suspend fun all(@Tag lease: SessionLease): List<ShoppingListDto>
    @GET("api/lists/{id}") suspend fun get(@Tag lease: SessionLease, @Path("id") id: String): ShoppingListDto
    @POST("api/lists") suspend fun create(@Tag lease: SessionLease, @Body body: CreateListBody): ShoppingListDto
    @PUT("api/lists/{id}") suspend fun update(@Tag lease: SessionLease, @Path("id") id: String, @Body body: UpdateListBody): ShoppingListDto
    @DELETE("api/lists/{id}") suspend fun delete(@Tag lease: SessionLease, @Path("id") id: String)
}
