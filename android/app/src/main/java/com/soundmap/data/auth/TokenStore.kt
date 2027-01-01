package com.soundmap.data.auth
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
class TokenStore(context: Context) {
 private val prefs = EncryptedSharedPreferences.create(context, "sound_map_auth", MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(), EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
 fun token()=prefs.getString("token",null); fun save(token:String)=prefs.edit().putString("token",token).apply(); fun clear()=prefs.edit().clear().apply()
}
