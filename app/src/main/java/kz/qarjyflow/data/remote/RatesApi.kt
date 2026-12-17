package kz.qarjyflow.data.remote

import kz.qarjyflow.data.remote.dto.RatesResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

/** Retrofit интерфейсі. Іске асыруын Retrofit өзі жасайды (retrofit.create). */
interface RatesApi {

    @GET("v6/latest/{base}")
    suspend fun getLatestRates(@Path("base") base: String = "USD"): RatesResponseDto
}
