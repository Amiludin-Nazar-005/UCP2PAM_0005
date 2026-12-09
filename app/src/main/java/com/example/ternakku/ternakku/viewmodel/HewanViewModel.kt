package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class ListUiState(
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

data class DetailUiState(
    val hewan: Hewan? = null,
    val loading: Boolean = false,
    val error: String? = null
)

data class FormUiState(
    val hewan: Hewan? = null,   // terisi saat mode edit
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class HewanViewModel(private val repo: TernakRepository) : ViewModel() {

    private val _list = MutableStateFlow(ListUiState())
    val list: StateFlow<ListUiState> = _list.asStateFlow()

    private val _detail = MutableStateFlow(DetailUiState())
    val detail: StateFlow<DetailUiState> = _detail.asStateFlow()

    private val _form = MutableStateFlow(FormUiState())
    val form: StateFlow<FormUiState> = _form.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    // ---------- READ + SEARCH ----------
    fun loadList() {
        viewModelScope.launch {
            _list.update { it.copy(loading = true, error = null) }
            repo.getAll()
                .onSuccess { r -> _list.update { it.copy(items = r.data.orEmpty(), loading = false) } }
                .onFailure { e ->
                    handleAuth(e)
                    _list.update { it.copy(loading = false, error = e.message) }
                }
        }
    }

    fun onQueryChange(q: String) = _list.update { it.copy(query = q) }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detail.value = DetailUiState(loading = true)
            repo.getById(id)
                .onSuccess { r -> _detail.value = DetailUiState(hewan = r.data) }
                .onFailure { e ->
                    handleAuth(e)
                    _detail.value = DetailUiState(error = e.message)
                }
        }
    }

    // ---------- CREATE / UPDATE ----------
    fun prepareForm(id: Int?) {
        if (id == null) {
            _form.value = FormUiState()
            return
        }
        viewModelScope.launch {
            _form.value = FormUiState(loading = true)
            repo.getById(id)
                .onSuccess { r -> _form.value = FormUiState(hewan = r.data) }
                .onFailure { e ->
                    handleAuth(e)
                    _form.value = FormUiState(error = e.message)
                }
        }
    }

    fun resetForm() { _form.value = FormUiState() }

    fun save(id: Int?, nama: String, jenis: String, tanggal: String, harga: String, status: String) {
        val n = nama.trim()
        val j = jenis.trim()
        val t = tanggal.trim()
        val h = harga.toIntOrNull() ?: 0
        val err = when {
            n.isEmpty() -> "Nama hewan wajib diisi"
            j.isEmpty() -> "Jenis hewan wajib diisi"
            h <= 0 -> "Harga harus berupa angka lebih dari 0"
            t.isNotEmpty() && !isValidDate(t) -> "Format tanggal lahir harus YYYY-MM-DD"
            else -> null
        }
        if (err != null) {
            _form.update { it.copy(error = err) }
            return
        }
        val body = HewanRequest(n, j, t.ifEmpty { null }, h, status)

        viewModelScope.launch {
            _form.update { it.copy(saving = true, error = null) }
            val result = if (id == null) repo.create(body) else repo.update(id, body)
            result
                .onSuccess {
                    _message.value = if (id == null) "Hewan berhasil ditambahkan" else "Data berhasil diperbarui"
                    _form.update { it.copy(saving = false, saved = true) }
                }
                .onFailure { e ->
                    handleAuth(e)
                    _form.update { it.copy(saving = false, error = e.message) }
                }
        }
    }

    // ---------- DELETE ----------
    fun delete(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repo.delete(id)
                .onSuccess {
                    _message.value = "Data hewan berhasil dihapus"
                    onSuccess()
                }
                .onFailure { e ->
                    handleAuth(e)
                    _message.value = e.message
                }
        }
    }

    // ---------- Util ----------
    fun consumeMessage() { _message.value = null }
    fun ackSessionExpired() { _sessionExpired.value = false }

    fun reset() {
        _list.value = ListUiState()
        _detail.value = DetailUiState()
        _form.value = FormUiState()
        _message.value = null
    }

    private fun handleAuth(e: Throwable) {
        if (e is ApiException && (e.code == 401 || e.code == 403)) {
            viewModelScope.launch { repo.logout() }
            _sessionExpired.value = true
        }
    }

    private fun isValidDate(s: String): Boolean = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(s) != null &&
            Regex("""\d{4}-\d{2}-\d{2}""").matches(s)
    } catch (e: Exception) {
        false
    }
}
