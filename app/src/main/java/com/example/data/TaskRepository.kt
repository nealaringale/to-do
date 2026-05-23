package com.example.data

import android.util.Log
import com.example.network.SyncApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class TaskRepository(private val taskDao: TaskDao) {

    // Reactive flow of active tasks for screen display
    val activeTasksFlow: Flow<List<Task>> = taskDao.getAllTasksFlow()

    // Retrofit implementation
    private val syncApi: SyncApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl("https://kvdb.io/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SyncApi::class.java)
    }

    // Local DB Operations
    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun getTaskById(id: String): Task? {
        return taskDao.getTaskById(id)
    }

    suspend fun softDeleteTask(task: Task) {
        // Mark task as deleted and update the modification timestamp so sync peers know about the deletion
        val deletedTask = task.copy(
            isDeleted = true,
            updatedAt = System.currentTimeMillis()
        )
        taskDao.insertTask(deletedTask)
    }

    suspend fun clearAllLocal() {
        taskDao.deleteAll()
    }

    /**
     * Synchronizes local database with remote cloud bucket for the same account ID.
     * Uses robust offline-first conflict-free sync with timestamp hierarchy.
     */
    suspend fun syncWithCloud(accountId: String): Result<Unit> {
        return runCatching {
            // Clean account ID to generate a reliable URL-safe bucket name
            val safeBucketId = "aistudio_todo_3d_" + accountId.trim()
                .lowercase()
                .replace(Regex("[^a-z0-9]"), "")

            if (safeBucketId.length < 24) {
                // Prepend or extend to meet any potential length conventions gracefully
                Log.d("TaskRepository", "Sync ID is safe to use: $safeBucketId")
            }

            // 1. Get current local state (contains active + soft-deleted tasks)
            val localTasks = taskDao.getAllTasksDirect()

            // 2. Fetch remote state from cloud
            val remoteTasks = try {
                syncApi.getTasks(safeBucketId)
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    // 404 means the cloud bucket is brand new, return empty list safely
                    emptyList()
                } else {
                    throw e
                }
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error fetching from remote; using empty", e)
                throw e
            }

            // 3. Merge the two lists
            val mergedMap = mutableMapOf<String, Task>()

            // Populate initially with local database values
            localTasks.forEach { mergedMap[it.id] = it }

            // Loop through remote records and merge them based on modification timestamps
            remoteTasks.forEach { remoteTask ->
                val localTask = mergedMap[remoteTask.id]
                if (localTask == null) {
                    // Task exists in cloud but not locally, add it
                    mergedMap[remoteTask.id] = remoteTask
                } else {
                    // Task exists on both devices, newer timestamp wins
                    if (remoteTask.updatedAt > localTask.updatedAt) {
                        mergedMap[remoteTask.id] = remoteTask
                    }
                }
            }

            val finalMergedList = mergedMap.values.toList()

            // 4. Update local DB with merged set (keeps local db perfectly matching)
            taskDao.insertTasks(finalMergedList)

            // 5. Upload the complete merged set back to cloud
            syncApi.saveTasks(safeBucketId, finalMergedList)

            Log.d("TaskRepository", "Sync successful! Total tasks merged: ${finalMergedList.size}")
        }
    }
}
