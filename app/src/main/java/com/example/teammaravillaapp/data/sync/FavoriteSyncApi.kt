package com.example.teammaravillaapp.data.sync

import com.example.teammaravillaapp.data.session.SessionLease
import retrofit2.http.*

data class FavoriteIdsDto(val recipeIds: List<Int>)
interface FavoriteSyncApi {
    @GET("api/favorites") suspend fun all(@Tag lease: SessionLease): FavoriteIdsDto
    @PUT("api/favorites/{id}") suspend fun put(@Tag lease: SessionLease, @Path("id") id: Int)
    @DELETE("api/favorites/{id}") suspend fun delete(@Tag lease: SessionLease, @Path("id") id: Int)
}
