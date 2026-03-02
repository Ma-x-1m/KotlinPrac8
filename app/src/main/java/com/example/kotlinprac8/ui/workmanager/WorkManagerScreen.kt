package com.example.kotlinprac8.ui.workmanager

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.kotlinprac8.constants.*
import com.example.kotlinprac8.workers.CompressWorker
import com.example.kotlinprac8.workers.UploadWorker
import com.example.kotlinprac8.workers.WatermarkWorker


@Composable
fun WorkManagerScreen(
    context: Context,
    modifier: Modifier = Modifier
) {
    val workManager = WorkManager.getInstance(context)
    val workInfos by workManager
        .getWorkInfosForUniqueWorkLiveData(PHOTO_PROCESSING_CHAIN)
        .observeAsState()

    val compressWork = OneTimeWorkRequestBuilder<CompressWorker>()
        .addTag(COMPRESS_TAG)  // ✅ ТУТ!
        .build()

    // Находим активные воркеры по тегам
    val compressInfo = workInfos?.find { it.tags.contains(COMPRESS_TAG) }
    val watermarkInfo = workInfos?.find { it.tags.contains(WATERMARK_TAG) }
    val uploadInfo = workInfos?.find { it.tags.contains(UPLOAD_TAG) }

    val activeInfo = when {
        uploadInfo?.state == WorkInfo.State.RUNNING -> uploadInfo
        watermarkInfo?.state == WorkInfo.State.RUNNING -> watermarkInfo
        compressInfo?.state == WorkInfo.State.RUNNING -> compressInfo
        else -> null
    }

    val isAnyFailed = workInfos?.any { it.state == WorkInfo.State.FAILED } ?: false
    val isFinished = uploadInfo?.state == WorkInfo.State.SUCCEEDED
    val progress = activeInfo?.progress?.getInt(PROGRESS_KEY, 0) ?: 0

    val statusText = when {
        isAnyFailed -> "❌ Ошибка обработки!"
        isFinished -> "✅ Фото загружено!"
        uploadInfo?.state == WorkInfo.State.RUNNING -> "☁️ Загружаем в облако..."
        watermarkInfo?.state == WorkInfo.State.RUNNING -> "💧 Добавляем водяной знак..."
        compressInfo?.state == WorkInfo.State.RUNNING -> "📦 Сжимаем фото..."
        else -> "⏳ Ожидание"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Статус
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isAnyFailed -> Color(0xFFE57373)
                    isFinished -> Color(0xFF4CAF50)
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
            )
        ) {
            Text(
                text = statusText,
                modifier = Modifier.padding(24.dp),
                fontSize = 20.sp,
                color = Color.White
            )
        }

        // Прогресс
        if (activeInfo != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$progress%",
                        fontSize = 18.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Результат
        if (isFinished) {
            val resultFile = uploadInfo?.outputData?.getString(FILE_PATH_KEY)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text(
                    text = "Файл: ${resultFile ?: "Неизвестно"}",
                    modifier = Modifier.padding(20.dp),
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        // Кнопка запуска
        Button(
            onClick = {
                val compressWork = OneTimeWorkRequestBuilder<CompressWorker>()
                    .addTag(COMPRESS_TAG)
                    .build()

                val watermarkWork = OneTimeWorkRequestBuilder<WatermarkWorker>()
                    .addTag(WATERMARK_TAG)
                    .build()

                val uploadWork = OneTimeWorkRequestBuilder<UploadWorker>()
                    .addTag(UPLOAD_TAG)
                    .build()

                workManager.beginUniqueWork(
                    PHOTO_PROCESSING_CHAIN,
                    ExistingWorkPolicy.REPLACE,
                    compressWork
                ).then(watermarkWork)
                    .then(uploadWork)
                    .enqueue()
            },
            enabled = activeInfo == null && !isFinished,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("🚀 Начать обработку и загрузку", fontSize = 16.sp)
        }
    }
}