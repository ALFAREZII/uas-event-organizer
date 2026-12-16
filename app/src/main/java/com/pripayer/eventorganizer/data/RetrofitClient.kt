package com.pripayer.eventorganizer.data

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

interface TiketApiService {
    @GET("tiket.php")
    suspend fun getTiket(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<TiketListResponse>

    @GET("tiket.php")
    suspend fun searchTiket(
        @Query("search") keyword: String
    ): Response<TiketListResponse>

    @GET("tiket.php")
    suspend fun getTiketById(
        @Query("id") id: Int
    ): Response<TiketDetailResponse>

    @POST("tiket.php")
    suspend fun createTiket(
        @Body body: TiketRequest
    ): Response<ActionResponse>

    @PUT("tiket.php")
    suspend fun updateTiket(
        @Query("id") id: Int,
        @Body body: TiketRequest
    ): Response<ActionResponse>

    @DELETE("tiket.php")
    suspend fun deleteTiket(
        @Query("id") id: Int
    ): Response<ActionResponse>
}
object RetrofitClient {
    // Emulator: http://10.0.2.2/UTS_event_organizer/api/
    // HP fisik (satu WiFi/LAN): http://<IP_LAN_Laptop>/UTS_event_organizer/api/
    const val BASE_URL = "http://10.0.2.2/UTS_event_organizer/api/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: TiketApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TiketApiService::class.java)
    }

    fun parseErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrBlank()) return "Permintaan gagal yahaha"
        return try {
            val parsed = Gson().fromJson(errorBody, ErrorResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() } ?: errorBody
        } catch (_: Exception) {
            errorBody
        }
    }

    fun formatNetworkException(e: Exception): String = when (e) {
        is SocketTimeoutException -> "Koneksi timeout (server lambat merespons yahaha)"
        is ConnectException, is UnknownHostException -> "Gagal terhubung ke server (cek IP/WiFi/server kayaknya)"
        else -> "Error jaringan: ${e.localizedMessage ?: "tidak diketahui yahaha"}"
    }
}