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
 * Hospeda a interface física; simulador somente por navegação explícita.
 * Não executa controle de hardware. A bridge local é restrita à origem e frame principal.
 * O controle real permanece reservado ao firmware.
 */
class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var nativeBridge: NativeBridge
    private lateinit var ble: MultiMonitor
    private lateinit var kioskPrefs:KioskPreferences

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        kioskPrefs=KioskPreferences(this)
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
            webChromeClient=android.webkit.WebChromeClient()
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
        ble = RuntimeMonitor.get(this)
        nativeBridge = NativeBridge(LocalDatabase(applicationContext), ble, { start ->
            val intent=android.content.Intent(this,MonitorService::class.java)
            if(start){
                if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),43)
                startForegroundService(intent)
            } else stopService(intent)
        }, { request -> kiosk(request) }) {
            requestPermissions(ble.permissions(), 42)
        }
        nativeBridge.attach(webView)
        setContentView(webView)
        webView.loadUrl("https://appassets.androidplatform.net/assets/dashboard-real.html")
        if(kioskPrefs.auto()&&getSystemService(android.app.admin.DevicePolicyManager::class.java).isDeviceOwnerApp(packageName)) {
            webView.post { enterKiosk() }
        }
    }

    private fun enterKiosk(){
        val dpm=getSystemService(android.app.admin.DevicePolicyManager::class.java)
        if(dpm.isDeviceOwnerApp(packageName))dpm.setLockTaskPackages(android.content.ComponentName(this,TermoAdminReceiver::class.java),arrayOf(packageName))
        startLockTask()
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    private fun kiosk(request:org.json.JSONObject):org.json.JSONObject{
        val dpm=getSystemService(android.app.admin.DevicePolicyManager::class.java)
        val am=getSystemService(android.app.ActivityManager::class.java)
        val owner=dpm.isDeviceOwnerApp(packageName)
        when(request.getString("method")){
            "kiosk.start" -> {
                if(am.lockTaskModeState==android.app.ActivityManager.LOCK_TASK_MODE_NONE)enterKiosk()
            }
            "kiosk.stop" -> android.app.AlertDialog.Builder(this)
                .setTitle("Sair do modo quiosque?")
                .setMessage("O aplicativo voltará ao modo normal. O controle térmico continuará no ESP32.")
                .setNegativeButton("Não",null)
                .setPositiveButton("Sim"){_,_->
                    kioskPrefs.auto(false)
                    if(am.lockTaskModeState!=android.app.ActivityManager.LOCK_TASK_MODE_NONE)stopLockTask()
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }.show()
            "kiosk.auto" -> {
                check(owner){"Início automático exige Device Owner"}
                kioskPrefs.auto(!kioskPrefs.auto())
            }
        }
        return org.json.JSONObject().put("deviceOwner",owner).put("lockTask",am.lockTaskModeState)
            .put("autoStart",kioskPrefs.auto())
    }

    override fun onDestroy() {
        // Destruir a instância evita reter a Activity após mudanças de configuração.
        if(isFinishing&&!ble.isContinuous())ble.disconnect()
        nativeBridge.close()
        webView.stopLoading()
        (webView.parent as? android.view.ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }
}
