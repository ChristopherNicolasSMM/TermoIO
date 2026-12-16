package io.termoio.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import org.json.JSONArray
import org.json.JSONObject

/**
 * Banco relacional local. O simulador não é fonte de telemetria física.
 * Identificadores e origem permanecem explícitos para evitar misturar dados reais e virtuais.
 * SQLiteOpenHelper reduz dependências nesta etapa; futura adoção de Room exige migração testada.
 */
internal class LocalDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "termoio.db", null, 1) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE devices (id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL, source TEXT NOT NULL CHECK(source IN ('simulation','physical')))")
        db.execSQL("CREATE TABLE device_configs (device_id TEXT PRIMARY KEY REFERENCES devices(id) ON DELETE CASCADE, setpoint REAL NOT NULL CHECK(setpoint BETWEEN -55 AND 125), hysteresis REAL NOT NULL CHECK(hysteresis BETWEEN 0.1 AND 10), mode TEXT NOT NULL CHECK(mode IN ('cool','heat','monitor')))")
        db.execSQL("CREATE TABLE telemetry (id INTEGER PRIMARY KEY, device_id TEXT NOT NULL REFERENCES devices(id) ON DELETE CASCADE, timestamp_ms INTEGER NOT NULL, temperature REAL NOT NULL CHECK(temperature BETWEEN -55 AND 125))")
        db.execSQL("CREATE INDEX telemetry_device_time ON telemetry(device_id,timestamp_ms)")
        db.execSQL("CREATE TABLE app_settings (key TEXT PRIMARY KEY NOT NULL, value TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Nunca apagar histórico silenciosamente. Cada versão futura terá migração explícita.
        error("Migração de banco não implementada: $oldVersion -> $newVersion")
    }

    fun saveDevice(id: String, name: String, setpoint: Double, hysteresis: Double, mode: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            // UPDATE + INSERT evita REPLACE, que apagaria relações por cascata.
            val values = ContentValues().apply { put("name", name); put("source", "simulation") }
            if (db.update("devices", values, "id=? AND source=?", arrayOf(id, "simulation")) == 0) {
                values.put("id", id)
                db.insertOrThrow("devices", null, values)
            }
            val config = ContentValues().apply {
                put("device_id", id); put("setpoint", setpoint); put("hysteresis", hysteresis); put("mode", mode)
            }
            db.insertWithOnConflict("device_configs", null, config, SQLiteDatabase.CONFLICT_REPLACE)
                .also { check(it != -1L) }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    // Histórico físico usa namespace próprio e timestamp de recepção, nunca dados inventados.
    fun recordPhysical(address:String,temperature:Double,timestamp:Long){
        require(address.matches(Regex("(?i)[0-9a-f]{2}(:[0-9a-f]{2}){5}")))
        require(BridgeContract.validTemperature(temperature))
        val id="ble_"+address.replace(":","").uppercase(java.util.Locale.ROOT)
        val db=writableDatabase
        db.beginTransaction()
        try{
            db.insertWithOnConflict("devices",null,ContentValues().apply{
                put("id",id);put("name","TermoIO "+address);put("source","physical")
            },SQLiteDatabase.CONFLICT_IGNORE)
            db.insertOrThrow("telemetry",null,ContentValues().apply{
                put("device_id",id);put("timestamp_ms",timestamp);put("temperature",temperature)
            })
            db.setTransactionSuccessful()
        }finally{db.endTransaction()}
    }
    fun physicalHistory():JSONArray{
        val result=JSONArray()
        readableDatabase.rawQuery("SELECT d.id,d.name,t.timestamp_ms,t.temperature FROM telemetry t JOIN devices d ON d.id=t.device_id WHERE d.source='physical' ORDER BY t.timestamp_ms DESC,t.id DESC LIMIT 100",null).use{c->
            while(c.moveToNext())result.put(JSONObject().put("id",c.getString(0)).put("name",c.getString(1)).put("timestamp_ms",c.getLong(2)).put("temperature",c.getDouble(3)))
        }
        return result
    }

    fun devices(): JSONArray {
        val result = JSONArray()
        readableDatabase.rawQuery("SELECT d.id,d.name,d.source,c.setpoint,c.hysteresis,c.mode FROM devices d JOIN device_configs c ON c.device_id=d.id ORDER BY d.id", null).use { cursor ->
            while (cursor.moveToNext()) result.put(JSONObject().apply {
                put("id", cursor.getString(0)); put("name", cursor.getString(1)); put("source", cursor.getString(2))
                put("setpoint", cursor.getDouble(3)); put("hysteresis", cursor.getDouble(4)); put("mode", cursor.getString(5))
            })
        }
        return result
    }

    fun record(id: String, temperature: Double): Long {
        return writableDatabase.insertOrThrow("telemetry", null, ContentValues().apply {
            put("device_id", id); put("timestamp_ms", System.currentTimeMillis()); put("temperature", temperature)
        })
    }

    fun history(id: String): JSONArray {
        val result = JSONArray()
        readableDatabase.query("telemetry", arrayOf("timestamp_ms","temperature"), "device_id=?", arrayOf(id), null, null, "timestamp_ms DESC,id DESC", "100").use { c ->
            while(c.moveToNext()) result.put(JSONObject().put("timestamp_ms",c.getLong(0)).put("temperature",c.getDouble(1)))
        }
        return result
    }
}
