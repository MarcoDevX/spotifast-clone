package com.spotifast.data

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Único mecanismo de inyección del encabezado Authorization.
 *
 * Cada petición a Spotify lleva exactamente un Authorization: Bearer <access_token>
 * cuando existe un token disponible. Si no hay token, se envía sin encabezado
 * (peticiones no autenticadas o endpoints públicos).
 *
 * Nunca imprime tokens ni secretos en logs.
 */
class SpotifyAuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenStore.getAccessToken()

        val request: Request = if (token != null && token.isNotEmpty()) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")  // header(), no addHeader() → nunca duplicado
                .build()
        } else {
            chain.request()
        }

        return chain.proceed(request)
    }
}
