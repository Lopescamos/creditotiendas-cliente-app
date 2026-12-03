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
    /** Debug y Release → backend desplegado en Render. Ver buildTypes en build.gradle.kts. */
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
            // Render (plan free) duerme la instancia tras inactividad y la
            // primera petición que la despierta puede tardar 50+ segundos en
            // responder — 30s se quedaba corto y la app mostraba error de red
            // en el primer intento.
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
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
