package com.example.atelier.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.repositori.RepositoryAuth
import com.example.atelier.repositori.toPesanError
import kotlinx.coroutines.launch

// State halaman Login: isi field, pesan kesalahan, status memuat, dan status berhasil
data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    @param:StringRes val errorEmail: Int? = null,
    @param:StringRes val errorPassword: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null,
    val isSuccess: Boolean = false
)

// ViewModel halaman Login (UC-01)
class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiState by mutableStateOf(UIStateLogin())
        private set

    // Memperbarui field email dan menghapus pesan kesalahannya
    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, errorEmail = null, pesanError = null)
    }

    // Memperbarui field password dan menghapus pesan kesalahannya
    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, errorPassword = null, pesanError = null)
    }

    /*
     * REQ-AUTH-02: email harus valid dan password wajib diisi; jika tidak,
     * pesan kesalahan tampil di bawah field dan data tidak dikirim.
     */
    private fun validasi(): Boolean {
        val email = uiState.email.trim()
        val errorEmail = when {
            email.isEmpty() -> R.string.login_error_email_wajib
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.string.login_error_email_format
            else -> null
        }
        val errorPassword = if (uiState.password.isEmpty()) R.string.login_error_password_wajib else null
        uiState = uiState.copy(errorEmail = errorEmail, errorPassword = errorPassword)
        return errorEmail == null && errorPassword == null
    }

    // REQ-AUTH-03: jika gagal muncul pesan "Email atau password salah" dari server
    fun login() {
        if (uiState.isLoading || !validasi()) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            uiState = jalankan { repositoryAuth.login(uiState.email.trim(), uiState.password) }.fold(
                onSuccess = { uiState.copy(isLoading = false, isSuccess = true) },
                onFailure = { uiState.copy(isLoading = false, pesanError = it.toPesanError()) }
            )
        }
    }
}
