package com.example.teammaravillaapp.di

import com.example.teammaravillaapp.BuildConfig
import com.example.teammaravillaapp.data.remote.*
import com.example.teammaravillaapp.data.remote.api.*
import com.example.teammaravillaapp.data.session.*
import com.example.teammaravillaapp.data.sync.ShoppingSyncApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton fun syncSession(store: SessionStore): SyncSession = store
    @Provides @Singleton fun shoppingSyncApi(@Backend retrofit: Retrofit): ShoppingSyncApi = retrofit.create(ShoppingSyncApi::class.java)

    @Provides @Singleton fun bearerSession(store: SessionStore): BearerSession = store
    @Provides @Singleton @Backend
    fun backendClient(bearer: BearerInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(bearer)
        .connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS).callTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false).followSslRedirects(false)
        .build()

    @Provides @Singleton @Backend
    fun backendRetrofit(@Backend client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL).client(client)
        .addConverterFactory(GsonConverterFactory.create()).build()

    @Provides @Singleton
    fun legacyRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl("https://legacy.invalid/")
        .client(OkHttpClient.Builder().addInterceptor {
            throw IOException("Servicio antiguo desactivado durante la migración")
        }.build())
        .addConverterFactory(GsonConverterFactory.create()).build()

    @Provides @Singleton fun authApi(@Backend retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
    @Provides @Singleton fun productApi(@Backend retrofit: Retrofit): ProductApi = retrofit.create(ProductApi::class.java)
    @Provides @Singleton fun recipesApi(@Backend retrofit: Retrofit): RecipesApi = retrofit.create(RecipesApi::class.java)
    @Provides @Singleton fun listsApi(retrofit: Retrofit): ListsApi = retrofit.create(ListsApi::class.java)
    @Provides @Singleton fun favoritesApi(retrofit: Retrofit): FavoritesApi = retrofit.create(FavoritesApi::class.java)
    @Provides @Singleton fun imageApi(retrofit: Retrofit): ImageApi = retrofit.create(ImageApi::class.java)
    @Provides @Singleton fun storageApi(retrofit: Retrofit): JsonStorageApi = retrofit.create(JsonStorageApi::class.java)
}
