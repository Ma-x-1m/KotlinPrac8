package com.example.kotlinprac8.workers

import android.content.Context
import androidx.work.WorkerParameters
import com.example.kotlinprac8.constants.WATERMARK_TAG
import kotlin.random.Random

class WatermarkWorker(context: Context, params: WorkerParameters) : BaseStepWorker(context, params) {

    override suspend fun doWork(): Result {
        simulateProgress()
        return if (Random.nextBoolean()) {
            Result.success()
        } else {
            Result.failure()
        }
    }
}