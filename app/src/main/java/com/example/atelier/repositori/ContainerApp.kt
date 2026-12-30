package com.example.atelier.repositori

import android.app.Application
import android.content.Context
import com.example.atelier.BuildConfig
import com.example.atelier.apiservice.ServiceApiAuth
import com.example.atelier.apiservice.ServiceApiBahan
import com.example.atelier.apiservice.ServiceApiDashboard
import com.example.atelier.apiservice.ServiceApiDesain
import com.example.atelier.apiservice.ServiceApiFeedback
import com.example.atelier.apiservice.ServiceApiInvoice
import com.example.atelier.apiservice.ServiceApiLaporan
import com.example.atelier.apiservice.ServiceApiPesanan
import com.example.atelier.apiservice.ServiceApiUser
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

// Konfigurasi JSON dipakai bersama oleh Retrofit dan parser pesan error
val JsonAtelier = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
    // Field bernilai null tidak dikirim (mis. password kosong saat ubah akun)
    explicitNulls = false
}

// Wadah dependensi (dependency injection manual): semua repository dibuat di satu tempat
interface ContainerApp {
    val sessionManager: SessionManager
    val penyimpananLokal: PenyimpananLokal
    val repositoryAuth: RepositoryAuth
    val repositoryDashboard: RepositoryDashboard
    val repositoryUser: RepositoryUser
    val repositoryPesanan: RepositoryPesanan
    val repositoryFeedback: RepositoryFeedback
    val repositoryDesain: RepositoryDesain
    val repositoryBahan: RepositoryBahan
    val repositoryInvoice: RepositoryInvoice
    val repositoryLaporan: RepositoryLaporan
}

// Implementasi ContainerApp: menyiapkan OkHttp, Retrofit, DataStore, dan penyimpanan lokal
class DefaultContainerApp(context: Context) : ContainerApp {
    /*
     * Alamat backend diatur di local.properties (api.base.url), contoh
     * http://192.168.1.10:3000/api/ untuk HP fisik di jaringan Wi-Fi yang sama.
     * Bawaan: http://10.0.2.2:3000/api/ (localhost laptop dari emulator).
     */
    private val baseUrl = BuildConfig.BASE_URL

    override val sessionManager: SessionManager = SessionManager(context)
    override val penyimpananLokal: PenyimpananLokal = PenyimpananLokal(context)

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val converter = JsonAtelier.asConverterFactory("application/json".toMediaType())

    // Klien khusus untuk refresh token (tanpa authenticator agar tidak berulang)
    private val retrofitRefresh: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(converter)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
                    .build()
            )
            .build()
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .authenticator(TokenAuthenticator(sessionManager) { retrofitRefresh.create(ServiceApiAuth::class.java) })
        .addInterceptor(logging)
        .connectTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(converter)
        .client(klien)
        .build()

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofit.create(ServiceApiAuth::class.java), sessionManager)
    }

    override val repositoryDashboard: RepositoryDashboard by lazy {
        JaringanRepositoryDashboard(retrofit.create(ServiceApiDashboard::class.java))
    }

    override val repositoryUser: RepositoryUser by lazy {
        JaringanRepositoryUser(retrofit.create(ServiceApiUser::class.java))
    }

    override val repositoryPesanan: RepositoryPesanan by lazy {
        JaringanRepositoryPesanan(retrofit.create(ServiceApiPesanan::class.java))
    }

    override val repositoryFeedback: RepositoryFeedback by lazy {
        JaringanRepositoryFeedback(retrofit.create(ServiceApiFeedback::class.java))
    }

    override val repositoryDesain: RepositoryDesain by lazy {
        JaringanRepositoryDesain(retrofit.create(ServiceApiDesain::class.java))
    }

    override val repositoryBahan: RepositoryBahan by lazy {
        JaringanRepositoryBahan(retrofit.create(ServiceApiBahan::class.java))
    }

    override val repositoryInvoice: RepositoryInvoice by lazy {
        JaringanRepositoryInvoice(retrofit.create(ServiceApiInvoice::class.java))
    }

    override val repositoryLaporan: RepositoryLaporan by lazy {
        JaringanRepositoryLaporan(retrofit.create(ServiceApiLaporan::class.java))
    }

    companion object {
        private const val TIMEOUT_DETIK = 15L
    }
}

// Kelas Application: ContainerApp dibuat sekali saat aplikasi dijalankan
class AplikasiAtelier : Application() {
    lateinit var container: ContainerApp

    // Membuat ContainerApp saat aplikasi pertama kali dibuka
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
