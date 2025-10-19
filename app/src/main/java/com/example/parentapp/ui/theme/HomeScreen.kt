package com.example.parentapp.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parentapp.BuildConfig
import com.example.parentapp.data.VideoRow
import com.example.parentapp.vm.HomeViewModel
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel = viewModel(), onOpen: (String) -> Unit) {
    val state by vm.ui.collectAsState()
    val ctx = LocalContext.current

    // ✅ snackbar + scope
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.refresh() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Videos (${state.total})") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }  // ✅ gắn vào Scaffold
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(12.dp)) {

            OutlinedTextField(
                value = state.q,
                onValueChange = { vm.setQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tìm theo tên hoặc ghi chú…") },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Row {
                Button(onClick = { vm.refresh() }) { Text("Lọc / Refresh") }
                Spacer(Modifier.width(8.dp))
                if (BuildConfig.SHOW_SWAGGER) {
                    TextButton(onClick = {
                        val i = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("${BuildConfig.API_BASE_URL}swagger/index.html")
                        )
                        ctx.startActivity(i)
                    }) { Text("Swagger") }
                }
            }

            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

            LazyColumn(Modifier.fillMaxSize()) {
                items(state.items) { row ->
                    VideoItem(
                        row = row,
                        onPlay = { onOpen(row.name) },
                        onDownload = {
                            val encoded = URLEncoder.encode(row.name, StandardCharsets.UTF_8.toString())
                            val url = "${BuildConfig.API_BASE_URL}api/Videos/$encoded?download=true"
                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        onOpenBrowser = {
                            val encoded = URLEncoder.encode(row.name, StandardCharsets.UTF_8.toString())
                            val url = "${BuildConfig.API_BASE_URL}api/Videos/$encoded"
                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        onDelete = { name ->
                            vm.delete(name) { result ->
                                val msg = result.fold(
                                    onSuccess = { "Đã xoá: $it" },
                                    onFailure = { "Xoá lỗi: ${it.message}" }
                                )
                                // ✅ gọi snackbar từ coroutine scope (không dùng LaunchedEffect ở đây)
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoItem(
    row: VideoRow,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onOpenBrowser: () -> Unit,
    onDelete: (String) -> Unit
) {
    // ✅ state cho dialog xác nhận xoá
    var confirm by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .padding(vertical = 10.dp)
    ) {
        Text(row.name, style = MaterialTheme.typography.titleMedium)
        Text("${row.bytes} bytes", style = MaterialTheme.typography.bodySmall)
        Row {
            TextButton(onClick = onPlay) { Text("Play") }
            TextButton(onClick = onOpenBrowser) { Text("Mở trên trình duyệt") }
            TextButton(onClick = onDownload) { Text("Tải về") }
            TextButton(onClick = { confirm = true }) { Text("Xoá") } // ✅ đã có confirm
        }
        Divider()
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Xoá video?") },
            text = { Text("Bạn chắc chắn xoá “${row.name}” không? Thao tác không thể hoàn tác.") },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onDelete(row.name)
                }) { Text("Xoá") }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("Huỷ") }
            }
        )
    }
}
