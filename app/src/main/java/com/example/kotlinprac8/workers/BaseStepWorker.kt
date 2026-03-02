package com.example.kotlinprac8.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

abstract class BaseStepWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    protected suspend fun simulateProgress() {
        for (i in 0..100 step 25) {
            setProgress(workDataOf("progress" to i))
            delay(700)
        }
    }
}