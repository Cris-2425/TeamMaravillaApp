package com.example.teammaravillaapp.data.remote.datasource.products

import com.example.teammaravillaapp.data.remote.api.ProductApi
import com.example.teammaravillaapp.data.remote.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProductDataSourceImpl @Inject constructor(private val api: ProductApi) : RemoteProductDataSource {
    override suspend fun fetchAll() = api.getAll().map { it.toDomain() }
}
