package kz.qarjyflow.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kz.qarjyflow.QarjyApp
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.RefreshResult
import java.util.concurrent.TimeUnit

/**
 * Фонда бағамды жаңартады (8- және 9-дәріс: WorkManager, CoroutineWorker).
 * Қолданба жабық болса да, интернет болғанда кэш жаңарып тұрады.
 */
class RatesSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as QarjyApp).container.ratesRepository
        return when (val result = repository.refresh()) {
            is RefreshResult.Success -> Result.success()
            is RefreshResult.Failure -> when (result.error) {
                // уақытша қате: WorkManager backoff бойынша кейін қайталайды
                AppError.NO_INTERNET, AppError.TIMEOUT, AppError.SERVER -> Result.retry()
                AppError.EMPTY_RESPONSE, AppError.UNKNOWN -> Result.failure()
            }
        }
    }

    companion object {
        private const val UNIQUE_NAME = "rates_sync"

        /** 12 сағат сайын, тек интернет болғанда. KEEP — бар жұмысты қайта жасамайды. */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<RatesSyncWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
