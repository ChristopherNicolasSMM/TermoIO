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
internal class NativeBridge(private val db: LocalDatabase, private val ble: MultiMonitor, private val serviceAction: (Boolean) -> Unit, private val kioskAction: (JSONObject) -> JSONObject, private val requestPermissions: () -> Unit) {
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
                // BLE e permissões são operações Android na thread principal.
                if (handleBle(raw) { reply.postMessage(it) }) return@WebMessageListener
                worker.execute {
                    val result = execute(raw)
                    web.post { if (!closed) reply.postMessage(result) }
                }
            })
        return true
    }

    private fun handleBle(raw: String, reply: (String) -> Unit): Boolean {
        val request = try { JSONObject(raw) } catch (_: Exception) { return false }
        val method = request.optString("method")
        if (!method.startsWith("ble.")&&!method.startsWith("kiosk.")) return false
        val id = request.optString("requestId")
        val response = JSONObject().put("requestId",id)
        try {
            require(BridgeContract.validId(id))
            val result: Any = when (method) {
                "ble.permissions" -> { if (!ble.permitted()) requestPermissions(); JSONObject().put("granted",ble.permitted()) }
                "ble.scan" -> { ble.startScan(); JSONObject().put("started",true) }
                "ble.devices" -> ble.devices()
                "ble.connect" -> { ble.connect(request.getJSONObject("args").getString("address")); JSONObject().put("requested",true) }
                "ble.select" -> { ble.select(request.getJSONObject("args").getString("address")); JSONObject().put("selected",true) }
                "ble.disconnect" -> { ble.disconnectSelected(); JSONObject().put("disconnected",true) }
                "ble.pair" -> { ble.pair(); JSONObject().put("requested",true) }
                "ble.config.read" -> { ble.readConfig(); JSONObject().put("requested",true) }
                "ble.config.save" -> { ble.saveConfig(request.getJSONObject("args")); JSONObject().put("requested",true) }
                "ble.status" -> ble.status()
                "ble.restore" -> { ble.restore(); JSONObject().put("requested",true) }
                "ble.monitor.start" -> { check(ble.permitted()); serviceAction(true); JSONObject().put("requested",true) }
                "ble.monitor.stop" -> { serviceAction(false);ble.disconnect(); JSONObject().put("requested",true) }
                "kiosk.start","kiosk.stop","kiosk.status","kiosk.auto","kiosk.recover","kiosk.recovery.setup" -> kioskAction(request)
                else -> error("UNKNOWN_METHOD")
            }
            response.put("ok",true).put("result",result)
        } catch (_: Exception) { response.put("ok",false).put("error","BLE_REQUEST_REJECTED") }
        reply(response.toString())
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
                "diagnostics" -> JSONObject().put("version","0.7.4-alpha").put("mode","physical").put("databaseSchema",1)
                "physical.history" -> db.physicalHistory()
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
