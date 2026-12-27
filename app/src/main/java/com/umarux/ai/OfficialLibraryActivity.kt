package com.umarux.ai

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val LibraryBg = Color(0xFF061A12)
private val LibraryPanel = Color(0xFF0C2E21)
private val LibraryText = Color(0xFFF3FAF6)
private val LibraryGold = Color(0xFFF5C451)

class OfficialLibraryActivity : ComponentActivity() {
    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cycle = intent.getStringExtra("cycle").orEmpty().ifBlank { "1" }
        val level = intent.getStringExtra("level_label").orEmpty()
        val subject = intent.getStringExtra("subject").orEmpty()
        val url = "https://telmidtice.men.gov.ma/courses?level=$cycle"

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF22C55E),
                background = LibraryBg,
                surface = LibraryPanel,
                onSurface = LibraryText
            )) {
                var canGoBack by remember { mutableStateOf(false) }
                var webView by remember { mutableStateOf<WebView?>(null) }
                BackHandler(enabled = canGoBack) {
                    webView?.goBack()
                }
                Column(Modifier.fillMaxSize().background(LibraryBg)) {
                    Row(
                        Modifier.fillMaxWidth().background(LibraryPanel).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Default.ArrowBack, null, tint = LibraryText)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("مكتبة الدروس الرسمية", color = LibraryText, fontSize = 18.sp)
                            Text("$level • $subject", color = LibraryGold, fontSize = 11.sp)
                        }
                    }
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.loadsImagesAutomatically = true
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView, pageUrl: String) {
                                        canGoBack = view.canGoBack()
                                    }
                                }
                                loadUrl(url)
                                webView = this
                            }
                        },
                        update = { view -> webView = view }
                    )
                }
            }
        }
    }
}
