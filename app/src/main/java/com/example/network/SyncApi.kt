package com.example.network

import com.example.data.Task
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SyncApi {
    // Fetches the tasks list stored in the remote bucket
    @GET("v1/{bucket}/all_tasks")
    suspend fun getTasks(@Path("bucket") bucket: String): List<Task>

    // Saves the complete merged tasks list to the remote bucket
    @POST("v1/{bucket}/all_tasks")
    suspend fun saveTasks(@Path("bucket") bucket: String, @Body tasks: List<Task>): String
}
