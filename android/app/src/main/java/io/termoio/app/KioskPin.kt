package io.termoio.app
import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** PIN local, nunca enviado à WebView ou ao firmware. */
internal class KioskPin(context:Context){
    private val prefs=context.getSharedPreferences("kiosk_private",Context.MODE_PRIVATE)
    fun configured()=prefs.contains("hash")
    private fun derive(pin:String,salt:ByteArray):ByteArray{
        val spec=PBEKeySpec(pin.toCharArray(),salt,120000,256)
        return try{SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded}finally{spec.clearPassword()}
    }
    fun set(pin:String):Boolean{
        if(configured()||!pin.matches(Regex("[0-9]{6,12}")))return false
        val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
        return prefs.edit().putString("salt",Base64.encodeToString(salt,Base64.NO_WRAP))
            .putString("hash",Base64.encodeToString(derive(pin,salt),Base64.NO_WRAP)).commit()
    }
    fun verify(pin:String):Boolean{
        val now=System.currentTimeMillis()
        if(now<prefs.getLong("until",0))return false
        val salt=prefs.getString("salt",null)?:return false
        val hash=prefs.getString("hash",null)?:return false
        val ok=MessageDigest.isEqual(derive(pin,Base64.decode(salt,Base64.DEFAULT)),Base64.decode(hash,Base64.DEFAULT))
        val count=if(ok)0 else prefs.getInt("failures",0)+1
        prefs.edit().putInt("failures",if(count>=5)0 else count).putLong("until",if(count>=5)now+30000 else 0).commit()
        return ok
    }
    fun auto()=prefs.getBoolean("auto",false)
    fun auto(value:Boolean)=prefs.edit().putBoolean("auto",value).apply()
}
