package com.example.readwise.data.datasources.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    
    // IMPORTANT: Changez cette URL selon votre configuration
    // Pour l'émulateur Android: http://10.0.2.2:3000/
    // Pour un appareil réel: http://VOTRE_IP_LOCAL:3000/
    private const val BASE_URL = "https://red-candies-melt.loca.lt/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val api: ReadWiseApi = retrofit.create(ReadWiseApi::class.java)
}
