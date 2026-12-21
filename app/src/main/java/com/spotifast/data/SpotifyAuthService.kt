package com.spotifast.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*

object SpotifyAuthService {

    fun generateCodeVerifier(): String {
        val random = SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateCodeChallenge(codeVerifier: String): String {
        val bytes = codeVerifier.toByteArray(Charsets.US_ASCII)
        val digest = MessageDigest.getInstance("SHA-256")
        val hashed = digest.digest(bytes)
        return Base64.encodeToString(hashed, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateState(): String {
        return UUID.randomUUID().toString()
    }
}
