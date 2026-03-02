package com.example.kotlinprac8.workers

import android.content.Context
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.kotlinprac8.constants.COMPRESS_TAG
import kotlin.random.Random

class CompressWorker(context: Context, params: WorkerParameters) : BaseStepWorker(context, params) {

    override suspend fun doWork(): Result {
        simulateProgress()
        return Result.success()
    }
}