package pe.edu.upc.creditotiendas.cliente.model.client

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import pe.edu.upc.creditotiendas.cliente.BuildConfig
import pe.edu.upc.creditotiendas.cliente.model.response.WebService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    /** Debug → backend local (10.0.2.2:8080); Release → backend desplegado. Ver buildTypes en build.gradle.kts. */
    val BASE_URL = BuildConfig.BASE_URL
    const val PREFS = "ct_prefs"
    const val KEY_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_NAME = "user_name"

    private fun client(context: Context): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor(AuthInterceptor(context.applicationContext))
            .build()
    }

    fun create(context: Context): WebService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client(context))
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WebService::class.java)
}
