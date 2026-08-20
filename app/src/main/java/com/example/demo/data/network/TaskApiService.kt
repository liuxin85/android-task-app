package com.example.demo.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface TaskApiService {
    @GET("todos")
    suspend fun getTasks(@Query("userId") userId: Int): List<RemoteTaskDto>
}
