package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import com.example.ui.theme.GletraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GletraTheme {
                GletraApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GletraApp() {
    val context = LocalContext.current
    var isNetworkAvailable by remember { mutableStateOf(Utils.isNetworkAvailable(context)) }
    var isLoading by remember { mutableStateOf(true) }
    var currentUrl by remember { mutableStateOf("https://gletra.com") } // Placeholder
    var webView: android.webkit.WebView? by remember { mutableStateOf(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    var showExitDialog by remember { mutableStateOf(false) }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Gletra?") },
            text = { Text("Are you sure you want to exit the app?") },
            confirmButton = {
                TextButton(onClick = { (context as? android.app.Activity)?.finish() }) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    BackHandler(enabled = webView?.canGoBack() != true) {
        showExitDialog = true
    }

    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (isLoading && isNetworkAvailable && !isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (isNetworkAvailable) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        isRefreshing = true
                        webView?.reload()
                        // isRefreshing will be set to false by onLoadingChange
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    WebViewContainer(
                        url = currentUrl,
                        onProgressChange = { /* Progress */ },
                        onLoadingChange = { 
                            isLoading = it
                            if (!it) isRefreshing = false
                        },
                        webViewProvider = { webView = it }
                    )
                }
            } else {
                NoInternetScreen(onRetry = {
                    isNetworkAvailable = Utils.isNetworkAvailable(context)
                })
            }
        }
    }
}

