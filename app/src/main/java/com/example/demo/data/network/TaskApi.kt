package com.example.demo.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TaskApi {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val service: TaskApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TaskApiService::class.java)
    }
}
