package io.termoio.app
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.admin.DevicePolicyManager
/** Somente aparelho dedicado e opção explícita. Android comum não é forçado a abrir a UI. */
class BootReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent){
        if(intent.action!=Intent.ACTION_BOOT_COMPLETED)return
        val pin=KioskPin(context)
        if(pin.auto()&&pin.configured()&&context.getSystemService(DevicePolicyManager::class.java).isDeviceOwnerApp(context.packageName))
            context.startActivity(Intent(context,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
