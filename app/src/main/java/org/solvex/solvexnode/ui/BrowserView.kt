package org.solvex.solvexnode.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BrowserView(modifier: Modifier = Modifier, agateBridgeService: Any?) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanline")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    val ExecutiveGold = Color(0xFFD4AF37)

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF09090B)).padding(16.dp)) {
        Text("SECURE UPLINK ESTABLISHED", color = ExecutiveGold, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, Brush.linearGradient(listOf(ExecutiveGold, Color.DarkGray, ExecutiveGold)), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString = "Agate-Freedom-SIM-AI-OS-Node"
                        setBackgroundColor(android.graphics.Color.BLACK)
                        
                        bindToTun0Interface(context)

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val url = request?.url.toString()
                                logEventToConsensusVault("BrowserView_Request", url)
                                return super.shouldInterceptRequest(view, request)
                            }
                        }
                        loadUrl("http://solvex.internal.node")
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Holographic Scanline Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .offset(y = offsetY.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, ExecutiveGold.copy(alpha = 0.5f), Color.Transparent)))
            )
        }
    }
}

private fun bindToTun0Interface(context: Context) {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val networks = connectivityManager.allNetworks
    var tun0Network: Network? = null
    
    for (network in networks) {
        val linkProperties = connectivityManager.getLinkProperties(network)
        if (linkProperties != null && linkProperties.interfaceName == "tun0") {
            tun0Network = network
            break
        }
    }
    
    tun0Network?.let {
        connectivityManager.bindProcessToNetwork(it)
    }
}

private fun logEventToConsensusVault(action: String, data: String) {
    try {
        val vaultPath = File(System.getProperty("user.home"), ".agate_node/vault")
        if (!vaultPath.exists()) vaultPath.mkdirs()
        
        val ledgerFile = File(vaultPath, "consensus_memory.json")
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        
        val logEntry = JSONObject().apply {
            put("timestamp", timestamp)
            put("status", "SECURE_EXECUTION")
            put("payload", JSONObject().apply {
                put("action", action)
                put("data", data)
                put("routing", "tun0")
            })
        }
        
        FileOutputStream(ledgerFile, true).bufferedWriter().use { out ->
            out.append(logEntry.toString() + "\n")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
