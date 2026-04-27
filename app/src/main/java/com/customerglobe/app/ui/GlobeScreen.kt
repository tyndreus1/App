package com.customerglobe.app.ui

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.customerglobe.app.data.Customer
import com.customerglobe.app.web.GlobeBridge
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GlobeScreen(
    customers: List<Customer>,
    onCityClicked: (cityId: String, city: String, country: String) -> Unit,
    onCountryClicked: (name: String, iso: String) -> Unit
) {
    val json = remember { Json { encodeDefaults = true } }
    val webViewRef = remember { arrayOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef[0]?.let { wv ->
                wv.removeJavascriptInterface(GlobeBridge.NAME)
                wv.stopLoading()
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
            }
            webViewRef[0] = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1020))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(0xFF0B1020.toInt())
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.setSupportZoom(false)
                    settings.builtInZoomControls = false
                    settings.displayZoomControls = false
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = WebView.OVER_SCROLL_NEVER

                    val bridge = GlobeBridge(
                        onCityClicked = { ev ->
                            post { onCityClicked(ev.cityId, ev.city, ev.country) }
                        },
                        onCountryClicked = { ev ->
                            post { onCountryClicked(ev.name, ev.iso) }
                        },
                        onGlobeReady = {
                            val payload = json.encodeToString(
                                ListSerializer(Customer.serializer()),
                                customers
                            )
                            post {
                                evaluateJavascript(
                                    "window.appSetCustomers(${jsStringLiteral(payload)});",
                                    null
                                )
                            }
                        }
                    )
                    addJavascriptInterface(bridge, GlobeBridge.NAME)

                    webViewClient = WebViewClient()
                    loadUrl("file:///android_asset/globe.html")
                    webViewRef[0] = this
                }
            }
        )
    }
}

private fun jsStringLiteral(raw: String): String {
    val sb = StringBuilder("\"")
    for (c in raw) {
        when {
            c == '\\' -> sb.append("\\\\")
            c == '"' -> sb.append("\\\"")
            c == '\n' -> sb.append("\\n")
            c == '\r' -> sb.append("\\r")
            c == '\t' -> sb.append("\\t")
            c.code == 0x2028 -> sb.append("\\u2028")
            c.code == 0x2029 -> sb.append("\\u2029")
            c.code < 0x20 -> sb.append("\\u%04x".format(c.code))
            else -> sb.append(c)
        }
    }
    sb.append("\"")
    return sb.toString()
}
