package com.example.atelier.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.atelier.modeldata.DataLogin
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.Peran
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "atelier_sesi")

// Data sesi login yang tersimpan di DataStore (SRS 2.1, REQ-AUTH-04)
data class Sesi(
    val accessToken: String,
    val refreshToken: String,
    val refreshExpiresAt: Long,
    val userId: Int,
    val nama: String,
    val email: String,
    val peran: Peran
) {
    // REQ-AUTH-01: sesi berlaku selama refresh token belum kedaluwarsa
    val masihBerlaku: Boolean get() = refreshExpiresAt > System.currentTimeMillis()
}

// Status sesi login: masih dibaca, tidak ada, atau aktif
sealed interface StatusSesi {
    // Sesi sedang dibaca dari DataStore (halaman Splash)
    object Memuat : StatusSesi
    // Belum login atau sesi sudah dihapus
    object TidakAda : StatusSesi
    // Pengguna sedang login
    data class Aktif(val sesi: Sesi) : StatusSesi
}

/*
 * Menyimpan access token, refresh token, dan peran pengguna di DataStore
 * Preferences. Nilai terakhir juga disimpan di memori (statusSesi) dan
 * diperbarui langsung setiap kali ditulis, agar interceptor OkHttp selalu
 * membaca token terbaru tanpa menunggu.
 */
class SessionManager(context: Context) {
    private val dataStore = context.applicationContext.dataStoreSesi
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _statusSesi = MutableStateFlow<StatusSesi>(StatusSesi.Memuat)
    val statusSesi: StateFlow<StatusSesi> = _statusSesi.asStateFlow()

    init {
        // REQ-AUTH-01: saat aplikasi dibuka, sesi dibaca dari DataStore
        scope.launch {
            val prefs = try {
                dataStore.data.first()
            } catch (e: Exception) {
                null
            }
            _statusSesi.value = prefs?.keStatus() ?: StatusSesi.TidakAda
        }
    }

    val sesiSaatIni: Sesi? get() = (statusSesi.value as? StatusSesi.Aktif)?.sesi

    // Access token saat ini (dipakai AuthInterceptor)
    fun getAccessToken(): String? = sesiSaatIni?.accessToken

    // Refresh token saat ini (dipakai TokenAuthenticator dan logout)
    fun getRefreshToken(): String? = sesiSaatIni?.refreshToken

    // Menyimpan hasil login (token, masa berlaku, dan data user) ke DataStore
    suspend fun simpanSesi(login: DataLogin) {
        _statusSesi.value = dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = login.accessToken
            prefs[KEY_REFRESH_TOKEN] = login.refreshToken
            prefs[KEY_REFRESH_EXPIRES_AT] = login.refreshExpiresAt
            prefs.simpanUser(login.user)
        }.keStatus()
    }

    // REQ-SES-01: access token baru hasil refresh (peran ikut diperbarui)
    suspend fun perbaruiAccessToken(accessToken: String, user: DataUser) {
        _statusSesi.value = dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs.simpanUser(user)
        }.keStatus()
    }

    // REQ-SES-02 & REQ-PRF-03: sesi di perangkat dihapus
    suspend fun hapusSesi() {
        _statusSesi.value = StatusSesi.TidakAda
        dataStore.edit { it.clear() }
    }

    // Menyimpan id, nama, email, dan peran user ke preferences
    private fun androidx.datastore.preferences.core.MutablePreferences.simpanUser(user: DataUser) {
        this[KEY_USER_ID] = user.id
        this[KEY_NAMA] = user.nama
        this[KEY_EMAIL] = user.email
        this[KEY_ROLE] = user.role
    }

    // Mengubah isi preferences menjadi StatusSesi
    private fun Preferences.keStatus(): StatusSesi =
        keSesi()?.let { StatusSesi.Aktif(it) } ?: StatusSesi.TidakAda

    // Membaca isi preferences menjadi objek Sesi; null jika data tidak lengkap
    private fun Preferences.keSesi(): Sesi? {
        val accessToken = this[KEY_ACCESS_TOKEN] ?: return null
        val refreshToken = this[KEY_REFRESH_TOKEN] ?: return null
        val peran = Peran.dari(this[KEY_ROLE]) ?: return null
        return Sesi(
            accessToken = accessToken,
            refreshToken = refreshToken,
            refreshExpiresAt = this[KEY_REFRESH_EXPIRES_AT] ?: 0L,
            userId = this[KEY_USER_ID] ?: 0,
            nama = this[KEY_NAMA].orEmpty(),
            email = this[KEY_EMAIL].orEmpty(),
            peran = peran
        )
    }

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_REFRESH_EXPIRES_AT = longPreferencesKey("refresh_expires_at")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_NAMA = stringPreferencesKey("nama")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_ROLE = stringPreferencesKey("role")
    }
}
