package kz.qarjyflow.di

import android.content.Context
import kz.qarjyflow.BuildConfig
import kz.qarjyflow.data.local.QarjyDatabase
import kz.qarjyflow.data.remote.RatesApi
import kz.qarjyflow.data.repository.DefaultRatesRepository
import kz.qarjyflow.data.repository.FirstLaunchSeeder
import kz.qarjyflow.data.repository.OfflineTransactionRepository
import kz.qarjyflow.data.repository.PrefsSettingsRepository
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Қолмен DI (15-дәріс). Барлық тәуелділік осы жерде бір рет жасалады
 * және QarjyApp ішінде сақталады. `by lazy` — алғаш керек болғанда ғана жасалады.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            // Релизде логты өшіреміз: трафик пен құпия деректер Logcat-қа шықпауы керек
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .cache(Cache(File(appContext.cacheDir, "http_cache"), 10L * 1024 * 1024)) // 10 МБ
            .addInterceptor(logging)
            .build()
    }

    private val ratesApi: RatesApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.RATES_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RatesApi::class.java)
    }

    private val database: QarjyDatabase by lazy { QarjyDatabase.create(appContext) }

    val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    val ratesRepository: RatesRepository by lazy {
        DefaultRatesRepository(api = ratesApi, dao = database.rateDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        PrefsSettingsRepository(appContext)
    }

    val firstLaunchSeeder: FirstLaunchSeeder by lazy {
        FirstLaunchSeeder(transactionRepository, ratesRepository, settingsRepository)
    }
}
