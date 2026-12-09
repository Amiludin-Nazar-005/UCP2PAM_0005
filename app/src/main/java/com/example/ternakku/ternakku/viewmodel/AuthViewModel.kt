package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
    val registered: Boolean = false
)

class AuthViewModel(private val repo: TernakRepository) : ViewModel() {

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _startRoute.value = if (repo.loadSession()) Routes.LIST else Routes.LOGIN
        }
    }

    fun clearState() = _state.update { AuthUiState() }

    fun login(email: String, password: String) {
        val e = normalizeEmail(email)
        when {
            e.isEmpty() || password.isEmpty() -> return setError("Email dan password wajib diisi")
            !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> return setError("Format email salah")
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.login(e, password)
                .onSuccess { _state.update { s -> s.copy(loading = false, loggedIn = true) } }
                .onFailure { ex -> _state.update { s -> s.copy(loading = false, error = ex.message) } }
        }
    }

    fun register(username: String, email: String, password: String) {
        val u = username.trim()
        val e = email.trim()
        when {
            u.length < 3 -> return setError("Username minimal 3 karakter")
            u.any { it.isWhitespace() } -> return setError("Username tidak boleh mengandung spasi")
            !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> return setError("Format email salah")
            password.length < 8 -> return setError("Password minimal 8 karakter")
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.register(u, e, password)
                .onSuccess { _state.update { s -> s.copy(loading = false, registered = true) } }
                .onFailure { ex -> _state.update { s -> s.copy(loading = false, error = ex.message) } }
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }

    private fun setError(msg: String) = _state.update { it.copy(error = msg) }

    /**
     * Backend memakai normalizeEmail() saat register (huruf kecil; untuk Gmail titik & "+tag" dibuang)
     * tetapi TIDAK saat login. Agar login tetap cocok, email dinormalisasi dengan aturan yang sama di sini.
     */
    private fun normalizeEmail(raw: String): String {
        val email = raw.trim().lowercase()
        val at = email.lastIndexOf('@')
        if (at <= 0) return email
        var local = email.substring(0, at)
        var domain = email.substring(at + 1)
        if (domain == "gmail.com" || domain == "googlemail.com") {
            local = local.substringBefore('+').replace(".", "")
            domain = "gmail.com"
        }
        return "$local@$domain"
    }
}
