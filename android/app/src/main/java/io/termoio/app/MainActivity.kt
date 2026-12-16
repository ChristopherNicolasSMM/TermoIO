package io.termoio.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import java.io.ByteArrayInputStream

/**
 * Hospeda exclusivamente o simulador aprovado.
 * Não executa controle de hardware. A bridge local é restrita à origem e frame principal.
 * O controle real permanece reservado ao firmware.
 */
class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var nativeBridge: NativeBridge
    private lateinit var ble: BleMonitor

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true // Necessário ao simulador local.
            settings.domStorageEnabled = true // Mantém preferências via localStorage.
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.setSupportMultipleWindows(false)
            settings.javaScriptCanOpenWindowsAutomatically = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                    !LocalOriginPolicy.allows(request.url.toString())

                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                    val url = request.url
                    // Não permitir fallback de rede, mesmo se um asset estiver ausente.
                    if (LocalOriginPolicy.allows(url.toString())) {
                        loader.shouldInterceptRequest(url)?.let { return it }
                    }
                    return WebResourceResponse("text/plain", "UTF-8", 403, "Blocked",
                        emptyMap(), ByteArrayInputStream(ByteArray(0)))
                }
            }
        }
        ble = BleMonitor(this)
        nativeBridge = NativeBridge(LocalDatabase(applicationContext), ble) {
            requestPermissions(ble.permissions(), 42)
        }
        nativeBridge.attach(webView)
        setContentView(webView)
        webView.loadUrl(LocalOriginPolicy.HOME)
    }

    override fun onDestroy() {
        // Destruir a instância evita reter a Activity após mudanças de configuração.
        ble.disconnect()
        nativeBridge.close()
        webView.stopLoading()
        (webView.parent as? android.view.ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }
}
