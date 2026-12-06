package com.example.teammaravillaapp.di

import com.example.teammaravillaapp.data.remote.datasource.products.RemoteProductDataSource
import com.example.teammaravillaapp.data.remote.datasource.products.RemoteProductDataSourceImpl
import com.example.teammaravillaapp.data.remote.datasource.recipes.RemoteRecipesDataSource
import com.example.teammaravillaapp.data.remote.datasource.recipes.RemoteRecipesDataSourceImpl
import com.example.teammaravillaapp.data.remote.datasource.users.RemoteAuthDataSource
import com.example.teammaravillaapp.data.remote.datasource.users.RemoteAuthDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindRemoteProductDataSource(
        impl: RemoteProductDataSourceImpl
    ): RemoteProductDataSource@Binds
    @Singleton
    abstract fun bindRemoteRecipesDataSource(
        impl: RemoteRecipesDataSourceImpl
    ): RemoteRecipesDataSource@Binds
    @Singleton
    abstract fun bindRemoteAuthDataSource(
        impl: RemoteAuthDataSourceImpl
    ): RemoteAuthDataSource
}
