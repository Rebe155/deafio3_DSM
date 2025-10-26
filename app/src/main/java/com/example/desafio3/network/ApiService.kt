package com.example.desafio3.network

import com.example.desafio3.model.Job
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface ApiService {
    @GET("jobs")
    suspend fun getJobs(): List<Job>
}

object ApiClient {
    private const val BASE_URL = "https://68163b7232debfe95dbdd500.mockapi.io/academic/v1/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val service: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}