package com.autowall.app.data

import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface CloudinaryApi {
    
    @GET("resources/image")
    suspend fun getWallpapers(
        @Query("tags") tags: Boolean = true,
        @Query("max_results") maxResults: Int = 30,
        @Query("next_cursor") nextCursor: String? = null
    ): CloudinaryResponse
    
    @GET("resources/image/tags/{tag}")
    suspend fun getWallpapersByTag(
        @retrofit2.http.Path("tag") tag: String,
        @Query("max_results") maxResults: Int = 50
    ): CloudinaryResponse
    
    companion object {
        private const val CLOUD_NAME = "dpp76da1j"
        private const val API_KEY = "741186474396275"
        private const val API_SECRET = "FavloKehtwQuGh3FCTfXiuTxF3I"
        private const val BASE_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/"
        
        fun create(): CloudinaryApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val original = chain.request()
                    val credentials = Credentials.basic(API_KEY, API_SECRET)
                    val request = original.newBuilder()
                        .header("Authorization", credentials)
                        .build()
                    chain.proceed(request)
                }
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            return retrofit.create(CloudinaryApi::class.java)
        }
    }
}
