package com.example.kotlinprac8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.work.WorkManager
import com.example.kotlinprac8.ui.workmanager.WorkManagerScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Очищаем старые воркеры
        WorkManager.getInstance(this).pruneWork()

        setContent {
            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    WorkManagerScreen(
                        context = this,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
        }
    }
}