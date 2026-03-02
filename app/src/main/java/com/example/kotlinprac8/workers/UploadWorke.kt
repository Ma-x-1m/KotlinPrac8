package com.example.kotlinprac8.workers

import android.content.Context
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.kotlinprac8.constants.FILE_PATH_KEY
import com.example.kotlinprac8.constants.UPLOAD_TAG


class UploadWorker(context: Context, params: WorkerParameters) : BaseStepWorker(context, params) {

    override suspend fun doWork(): Result {
        simulateProgress()
        return Result.success(
            workDataOf(FILE_PATH_KEY to "https://cloud.com/final_photo.jpg")
        )
    }
}