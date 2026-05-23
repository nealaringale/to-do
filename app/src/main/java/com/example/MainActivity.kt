package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.TaskRepository
import com.example.ui.screens.TodoListScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TaskViewModel
import com.example.ui.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Global safety net for tracking and logging any unhandled JVM exceptions
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      android.util.Log.e("MainActivityCrash", "CRITICAL: Uncaught exception on thread ${thread.name}", throwable)
      // Pass-through to default handler to keep standard crash logs clear
      System.exit(1)
    }
    
    // Initialize Database and Repository
    val database = AppDatabase.getDatabase(applicationContext)
    val dao = database.taskDao()
    val repository = TaskRepository(dao)
    
    // Create ViewModel utilizing our Factory pattern
    val viewModel = ViewModelProvider(
      this, 
      TaskViewModelFactory(application, repository)
    )[TaskViewModel::class.java]

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize()
        ) {
          TodoListScreen(viewModel = viewModel)
        }
      }
    }
  }
}
