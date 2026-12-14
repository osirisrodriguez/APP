package com.yomu.xvideos.data

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Persistencia local de cuentas, favoritos e historial en SharedPreferences.
 *
 * Cada cuenta guarda su propia lista de favoritos e historial, de modo que
 * varios usuarios pueden compartir el mismo dispositivo sin mezclar datos.
 * Las contraseñas se almacenan con PBKDF2 (sal aleatoria), nunca en claro.
 */
class LocalStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun favorites(): List<Video> = readUserList(KEY_FAVORITES)

    fun history(): List<Video> = readUserList(KEY_HISTORY)

    fun currentUser(): String? {
        val accounts = readAccounts()
        val key = accounts.optString(KEY_CURRENT, "")
        if (key.isBlank()) return null
        val user = userMap(accounts).optJSONObject(key) ?: return null
        return user.optString("display", key).ifBlank { key }
    }

    fun hasAccounts(): Boolean = userMap(readAccounts()).length() > 0

    fun wifiOnly(): Boolean = prefs.getBoolean(KEY_WIFI_ONLY, false)

    fun saveFavorites(videos: List<Video>) = writeUserList(KEY_FAVORITES, videos)

    fun saveHistory(videos: List<Video>) = writeUserList(KEY_HISTORY, videos)

    fun saveWifiOnly(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY, enabled).apply()
    }

    fun logout() {
        val accounts = readAccounts()
        accounts.remove(KEY_CURRENT)
        saveAccounts(accounts)
    }

    /** Crea una cuenta nueva y la deja como sesión activa. */
    suspend fun register(name: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            val display = name.trim()
            if (display.length < MIN_NAME || display.length > MAX_NAME) {
                return@withContext AuthResult.Invalid(
                    "El nombre debe tener entre $MIN_NAME y $MAX_NAME caracteres."
                )
            }
            if (password.length < MIN_PASSWORD) {
                return@withContext AuthResult.Invalid(
                    "La contraseña debe tener al menos $MIN_PASSWORD caracteres."
                )
            }

            val accounts = readAccounts()
            val users = userMap(accounts)
            val key = normalizeName(display)
            if (findKey(users, display) != null) {
                return@withContext AuthResult.UserExists
            }

            val isFirst = users.length() == 0
            val salt = newSalt()
            val hash = hashPassword(password, salt)
            val user = JSONObject().apply {
                put("display", display)
                put("createdAt", System.currentTimeMillis())
                put("salt", salt)
                put("hash", hash)
                put(KEY_FAVORITES, if (isFirst) legacyArray(KEY_FAVORITES) else JSONArray())
                put(KEY_HISTORY, if (isFirst) legacyArray(KEY_HISTORY) else JSONArray())
            }
            users.put(key, user)
            accounts.put(KEY_USERS, users)
            accounts.put(KEY_CURRENT, key)
            saveAccounts(accounts)
            if (isFirst) clearLegacy()
            AuthResult.Success
        }

    /** Verifica las credenciales y deja la cuenta como sesión activa. */
    suspend fun login(name: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            val display = name.trim()
            if (display.isEmpty() || password.isEmpty()) {
                return@withContext AuthResult.Invalid(
                    "Escribe tu usuario y tu contraseña."
                )
            }

            val accounts = readAccounts()
            val users = userMap(accounts)
            val key = findKey(users, display)
            val user = key?.let { users.optJSONObject(it) }
                ?: return@withContext AuthResult.UserNotFound
            val salt = user.optString("salt")
            val storedHash = user.optString("hash")
            if (salt.isBlank() || storedHash.isBlank()) {
                return@withContext AuthResult.WrongPassword
            }
            val computed = hashPassword(password, salt)
            if (!constantTimeEquals(computed, storedHash)) {
                return@withContext AuthResult.WrongPassword
            }

            accounts.put(KEY_CURRENT, key)
            saveAccounts(accounts)
            AuthResult.Success
        }

    private fun readUserList(listKey: String): List<Video> {
        val accounts = readAccounts()
        val key = accounts.optString(KEY_CURRENT, "")
        if (key.isBlank()) return emptyList()
        val user = userMap(accounts).optJSONObject(key) ?: return emptyList()
        return videoList(user.optJSONArray(listKey))
    }

    private fun writeUserList(listKey: String, videos: List<Video>) {
        val accounts = readAccounts()
        val key = accounts.optString(KEY_CURRENT, "")
        if (key.isBlank()) return
        val users = userMap(accounts)
        val user = users.optJSONObject(key) ?: return
        val array = JSONArray()
        videos.forEach { array.put(it.toJson()) }
        user.put(listKey, array)
        saveAccounts(accounts)
    }

    private fun readAccounts(): JSONObject {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyAccounts()
        return runCatching { JSONObject(raw) }.getOrElse { emptyAccounts() }
    }

    private fun emptyAccounts(): JSONObject = JSONObject().apply {
        put(KEY_USERS, JSONObject())
    }

    private fun userMap(accounts: JSONObject): JSONObject =
        accounts.optJSONObject(KEY_USERS) ?: JSONObject().also { accounts.put(KEY_USERS, it) }

    private fun saveAccounts(accounts: JSONObject) {
        prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply()
    }

    private fun normalizeName(name: String): String = name.trim().lowercase()

    private fun findKey(users: JSONObject, name: String): String? {
        val wanted = normalizeName(name)
        val keys = users.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key.equals(wanted, ignoreCase = true)) return key
        }
        return null
    }

    private fun newSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val key = factory.generateSecret(spec).encoded
            Base64.encodeToString(key, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(), b.toByteArray())

    private fun legacyArray(key: String): JSONArray {
        val raw = prefs.getString(key, null) ?: return JSONArray()
        return runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
    }

    private fun clearLegacy() {
        prefs.edit()
            .remove(KEY_FAVORITES)
            .remove(KEY_HISTORY)
            .remove(KEY_USERNAME)
            .apply()
    }

    private fun videoList(array: JSONArray?): List<Video> {
        if (array == null) return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(item.toVideo())
            }
        }
    }

    private fun Video.toJson(): JSONObject = JSONObject().apply {
        put("url", url)
        put("title", title)
        put("thumbnail", thumbnail)
        put("duration", duration)
        put("quality", quality)
        put("savedAt", savedAt)
        put("source", source.id)
    }

    private fun JSONObject.toVideo(): Video = Video(
        url = optString("url"),
        title = optString("title"),
        thumbnail = optString("thumbnail"),
        duration = optString("duration"),
        quality = optString("quality"),
        savedAt = optLong("savedAt", System.currentTimeMillis()),
        source = Source.fromId(optString("source")),
    )

    companion object {
        private const val PREFS = "xv_reader"
        private const val KEY_ACCOUNTS = "accounts_v1"
        private const val KEY_USERS = "users"
        private const val KEY_CURRENT = "current"

        // Claves antiguas: solo se usan para migrar la primera cuenta.
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_HISTORY = "history"
        private const val KEY_USERNAME = "username"

        private const val KEY_WIFI_ONLY = "wifi_only"

        private const val MIN_NAME = 3
        private const val MAX_NAME = 24
        private const val MIN_PASSWORD = 4
        private const val SALT_BYTES = 16
        private const val ITERATIONS = 100_000
        private const val KEY_BITS = 256
    }
}
