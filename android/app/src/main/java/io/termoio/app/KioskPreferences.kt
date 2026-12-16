package io.termoio.app
import android.content.Context

/** Quiosque de conveniência para bancada, sem autenticação de saída.
 * Migração descarta apenas credenciais antigas do quiosque, preservando dados físicos.
 */
internal class KioskPreferences(context:Context){
    private val prefs=context.getSharedPreferences("kiosk_private",Context.MODE_PRIVATE)
    init {
        if(!prefs.getBoolean("confirmation_only",false)){
            // Desabilita boot antigo uma vez para exigir opção explícita na nova política.
            prefs.edit().clear().putBoolean("confirmation_only",true).putBoolean("auto",false).commit()
        }
    }
    fun auto()=prefs.getBoolean("auto",false)
    fun auto(value:Boolean){prefs.edit().putBoolean("auto",value).apply()}
}
