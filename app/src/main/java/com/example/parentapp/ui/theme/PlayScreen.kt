@file:OptIn(
    androidx.media3.common.util.UnstableApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.example.parentapp.ui

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.ui.PlayerView
import com.example.parentapp.data.Api
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(name: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val url: String = remember(name) { Api.streamUrl(name) }

    // DataSource (dùng OkHttp của bạn)
    val dataSourceFactory = remember {
        OkHttpDataSource.Factory(Api.httpClientForPlayer)
            .setUserAgent("ParentApp/1.0")
    }
    // Extractors cho MP4 progressive
    val progressiveFactory = remember(dataSourceFactory) {
        val extractors = DefaultExtractorsFactory()
            .setConstantBitrateSeekingEnabled(true)
        ProgressiveMediaSource.Factory(dataSourceFactory, extractors)
    }

    var didFallback by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var viewWidth by remember { mutableIntStateOf(0) }
    var viewHeight by remember { mutableIntStateOf(0) }

    val player: ExoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(url)
            val mediaSource = progressiveFactory.createMediaSource(mediaItem)
            setMediaSource(mediaSource)
            prepare()
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    playerError = error.message
                }
            })
        }
    }

    // Fallback 1: nếu player báo lỗi -> mở ngoài
    LaunchedEffect(playerError) {
        if (!didFallback && playerError != null) {
            didFallback = true
            openExternal(context, url)
        }
    }
    // Fallback 2: sau 1000ms nếu view vẫn 0x0 -> mở ngoài
    LaunchedEffect(viewWidth, viewHeight) {
        if (!didFallback && (viewWidth == 0 || viewHeight == 0)) {
            delay(1000)
            if (!didFallback && (viewWidth == 0 || viewHeight == 0)) {
                didFallback = true
                openExternal(context, url)
            }
        }
    }

    DisposableEffect(player) { onDispose { player.release() } }
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(12.dp)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)         // 👈 đảm bảo KHÔNG 0×0
                    .onSizeChanged { sz ->
                        viewWidth = sz.width
                        viewHeight = sz.height
                        android.util.Log.d("PLAYER", "PlayerView size = ${sz.width} x ${sz.height}")
                    },
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = true
                        this.player = player
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                },
                update = { it.player = player }
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { openExternal(context, url) },
                    modifier = Modifier.weight(1f)
                ) { Text("Mở ngoài") }

                Button(
                    onClick = {
                        val req = DownloadManager.Request(Uri.parse(Api.downloadUrl(name)))
                            .setTitle(name)
                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            .setAllowedOverMetered(true)
                            .setAllowedOverRoaming(true)
                        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        dm.enqueue(req)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Tải về") }
            }

            playerError?.let { err ->
                Spacer(Modifier.height(8.dp))
                Text(
                    "Lỗi phát trong ứng dụng: $err",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun openExternal(context: Context, url: String) {
    val uri = Uri.parse(url)
    val i = Intent(Intent.ACTION_VIEW, uri).apply {
        setDataAndType(uri, "video/*")   // ưu tiên app video; nếu không có sẽ mở trình duyệt
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(i)
}
