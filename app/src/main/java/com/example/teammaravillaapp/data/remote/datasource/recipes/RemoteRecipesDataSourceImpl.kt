package com.example.teammaravillaapp.data.remote.datasource.recipes

import com.example.teammaravillaapp.data.remote.api.RecipesApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteRecipesDataSourceImpl @Inject constructor(private val api: RecipesApi) : RemoteRecipesDataSource {
    override suspend fun fetchAll() = api.getAll()
    override suspend fun fetchById(id: Int) = api.getById(id)
}
