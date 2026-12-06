package com.example.teammaravillaapp.data.remote.datasource.products

import com.example.teammaravillaapp.model.Product

interface RemoteProductDataSource { suspend fun fetchAll(): List<Product> }
