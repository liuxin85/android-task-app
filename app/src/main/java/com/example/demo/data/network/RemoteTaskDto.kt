package com.example.demo.data.network

/** The JSON shape returned by https://jsonplaceholder.typicode.com/todos. */
data class RemoteTaskDto(
    val id: Long,
    val title: String,
    val completed: Boolean,
)
