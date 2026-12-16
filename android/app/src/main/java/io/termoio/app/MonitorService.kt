package io.termoio.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder

/** Serviço iniciado por ação explícita enquanto a Activity está visível.
 * A conexão pertence ao processo, não à WebView. Não iniciar silenciosamente no boot.
 */
class MonitorService:Service(){
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
        val manager=getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("monitor","Monitoramento TermoIO",NotificationManager.IMPORTANCE_LOW))
        val open=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val note=Notification.Builder(this,"monitor").setSmallIcon(R.drawable.ic_termoio)
            .setContentTitle("TermoIO").setContentText("Monitoramento Bluetooth ativo; controle permanece no ESP32.")
            .setContentIntent(open).setOngoing(true).build()
        startForeground(61,note)
        RuntimeMonitor.get(this).setContinuous(true)
        RuntimeMonitor.get(this).restore()
        return START_NOT_STICKY
    }
    override fun onDestroy(){
        RuntimeMonitor.get(this).setContinuous(false)
        RuntimeMonitor.get(this).disconnect()
        super.onDestroy()
    }
}
internal object RuntimeMonitor{
    private var instance:MultiMonitor?=null
    fun get(context:Context):MultiMonitor=instance?:MultiMonitor(context.applicationContext).also{instance=it}
}
