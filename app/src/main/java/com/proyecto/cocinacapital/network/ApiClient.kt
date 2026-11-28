package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Crea una instancia de Retrofit por cada microservicio. Las URLs vienen de BuildConfig. */
object ApiClient {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
                }
            }
            .build()
    }

    // Nominatim exige identificar la app con un User-Agent propio (nombre genérico, sin datos personales)
    private val okHttpNominatim: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .addInterceptor { cadena ->
                cadena.proceed(
                    cadena.request().newBuilder()
                        .header("User-Agent", "CocinaCapitalApp/${BuildConfig.VERSION_NAME} (proyecto academico)")
                        .build()
                )
            }
            .build()
    }

    // Adjunta el JWT de la sesión activa; lo usan ms-promociones y ms-tickets, que validan el token
    private val okHttpAutenticado: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .addInterceptor { cadena ->
                val token = SesionToken.token
                val solicitud = if (token != null) {
                    cadena.request().newBuilder().header("Authorization", "Bearer $token").build()
                } else {
                    cadena.request()
                }
                cadena.proceed(solicitud)
            }
            .build()
    }

    private fun retrofit(urlBase: String, cliente: OkHttpClient = okHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val usuarioApi: UsuarioApi by lazy { retrofit(BuildConfig.URL_USUARIOS).create(UsuarioApi::class.java) }

    val promocionApi: PromocionApi by lazy {
        retrofit(BuildConfig.URL_PROMOCIONES, okHttpAutenticado).create(PromocionApi::class.java)
    }

    val ticketApi: TicketApi by lazy {
        retrofit(BuildConfig.URL_TICKETS, okHttpAutenticado).create(TicketApi::class.java)
    }

    // API externa: instancia de Retrofit separada, no comparte URL ni datos con los microservicios
    val nominatimApi: NominatimApi by lazy {
        retrofit(BuildConfig.URL_NOMINATIM, okHttpNominatim).create(NominatimApi::class.java)
    }
}
