// app/src/main/java/com/example/parentapp/vm/HomeViewModel.kt
package com.example.parentapp.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parentapp.data.Api
import com.example.parentapp.data.VideoRow
import com.example.parentapp.data.ListResponse   // 👈 THÊM import này
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.parentapp.BuildConfig
data class HomeState(
    val loading: Boolean = false,
    val items: List<VideoRow> = emptyList(),
    val total: Int = 0,
    val error: String? = null,
    val q: String = "",
    val app: String? = null
)

class HomeViewModel : ViewModel() {
    private val _ui = MutableStateFlow(HomeState())
    val ui = _ui.asStateFlow()

    fun setQuery(q: String) { _ui.value = _ui.value.copy(q = q) }
    fun setApp(app: String?) { _ui.value = _ui.value.copy(app = app) }

    fun refresh(skip: Int = 0, take: Int = 200) {
        val q = _ui.value.q.takeIf { it.isNotBlank() }
        val app = _ui.value.app
        viewModelScope.launch {
            try {
                _ui.value = _ui.value.copy(loading = true, error = null)

                // 👇 ĐỌC ListResponse thay vì List<VideoRow>
                val resp: ListResponse = Api.svc.list(app = app, q = q, skip = skip, take = take)

                _ui.value = _ui.value.copy(
                    loading = false,
                    items = resp.items,   // dùng danh sách từ server
                    total = resp.total    // tổng theo server (hữu ích khi phân trang)
                )
            } catch (e: Exception) {
                _ui.value = _ui.value.copy(loading = false, error = e.message ?: "Load failed")
            }
        }
    }

    private val parentKey: String = BuildConfig.PARENT_KEY  // ví dụ thêm vào build.gradle

    fun delete(name: String, onDone: (Result<String>) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = Api.svc.delete(Api.encodeName(name), parentKey)
                refresh()
                onDone(Result.success(resp.deleted))
            } catch (e: Exception) {
                onDone(Result.failure(e))
            }
        }
    }

}
