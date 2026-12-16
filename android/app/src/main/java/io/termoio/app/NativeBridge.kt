package io.termoio.app

import android.net.Uri
import android.webkit.WebView
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * Canal assíncrono limitado à origem local e ao frame principal.
 * Não usar addJavascriptInterface como fallback: versões sem suporte
 * mantêm o simulador original, sem expor operações nativas.
 */
internal class NativeBridge(private val db: LocalDatabase) {
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var closed = false

    fun attach(view: WebView): Boolean {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) return false
        WebViewCompat.addWebMessageListener(view, "TermoIONative",
            setOf("https://appassets.androidplatform.net"),
            WebViewCompat.WebMessageListener { web, message, origin, mainFrame, reply ->
                if (!mainFrame || !trusted(origin) || closed) return@WebMessageListener
                val raw = message.data ?: return@WebMessageListener
                if (raw.length > BridgeContract.MAX_MESSAGE) {
                    reply.postMessage(JSONObject().put("ok",false).put("error","MESSAGE_TOO_LARGE").toString())
                    return@WebMessageListener
                }
                worker.execute {
                    val result = execute(raw)
                    web.post { if (!closed) reply.postMessage(result) }
                }
            })
        return true
    }

    private fun trusted(origin: Uri): Boolean =
        origin.scheme == "https" && origin.host == "appassets.androidplatform.net" && origin.port == -1

    private fun execute(raw: String): String {
        var requestId = ""
        return try {
            val request = JSONObject(raw)
            requestId = request.getString("requestId")
            require(BridgeContract.validId(requestId))
            val args = request.optJSONObject("args") ?: JSONObject()
            val result: Any = when (request.getString("method")) {
                "diagnostics" -> JSONObject().put("version","0.3.0-alpha").put("mode","simulation").put("databaseSchema",1)
                "devices.list" -> db.devices()
                "devices.save" -> {
                    val id = args.getString("id")
                    val name = args.getString("name")
                    val sp = args.getDouble("setpoint")
                    val hy = args.getDouble("hysteresis")
                    val mode = args.getString("mode")
                    require(BridgeContract.validId(id) && BridgeContract.validName(name))
                    require(BridgeContract.validTemperature(sp) && BridgeContract.validHysteresis(hy) && BridgeContract.validMode(mode))
                    db.saveDevice(id,name,sp,hy,mode)
                    JSONObject().put("saved",true)
                }
                "telemetry.record" -> {
                    val id = args.getString("id")
                    val temperature = args.getDouble("temperature")
                    require(BridgeContract.validId(id) && BridgeContract.validTemperature(temperature))
                    JSONObject().put("id",db.record(id,temperature))
                }
                "telemetry.history" -> {
                    val id = args.getString("id")
                    require(BridgeContract.validId(id))
                    db.history(id)
                }
                else -> error("UNKNOWN_METHOD")
            }
            JSONObject().put("requestId",requestId).put("ok",true).put("result",result).toString()
        } catch (_: Exception) {
            // Não expor stack trace, SQL ou dados sensíveis à interface.
            JSONObject().put("requestId",requestId).put("ok",false).put("error","REQUEST_REJECTED").toString()
        }
    }

    fun close() {
        closed = true
        // Enfileirar fechamento após operações pendentes, evitando corrida com SQLite.
        worker.execute { db.close() }
        worker.shutdown()
    }
}
