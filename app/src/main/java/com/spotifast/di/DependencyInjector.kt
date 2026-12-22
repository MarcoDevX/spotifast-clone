package com.spotifast.di

import android.content.Context
import com.spotifast.data.AuthCoordinator
import com.spotifast.data.SecureTokenStore
import com.spotifast.data.SpotifyRepository
import com.spotifast.data.TokenStore

/**
 * Inyector centralizado de dependencias para garantizar una única instancia
 * de los servicios críticos durante el ciclo de vida de la aplicación.
 */
object DependencyInjector {
    private var tokenStore: TokenStore? = null
    private var authCoordinator: AuthCoordinator? = null
    private var spotifyRepository: SpotifyRepository? = null

    fun getTokenStore(context: Context): TokenStore {
        return tokenStore ?: synchronized(this) {
            tokenStore ?: SecureTokenStore(context.applicationContext).also { tokenStore = it }
        }
    }

    fun getAuthCoordinator(context: Context): AuthCoordinator {
        return authCoordinator ?: synchronized(this) {
            authCoordinator ?: AuthCoordinator(context.applicationContext, getTokenStore(context)).also { authCoordinator = it }
        }
    }

    fun getSpotifyRepository(context: Context): SpotifyRepository {
        return spotifyRepository ?: synchronized(this) {
            spotifyRepository ?: SpotifyRepository(context, getTokenStore(context)).also { spotifyRepository = it }
        }
    }
}
