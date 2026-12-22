package com.spotifast.data

import android.content.Context
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.protocol.types.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.cancel

/**
 * Gestor de conexión y control remoto de la app de Spotify mediante Spotify App Remote SDK.
 *
 * Expone operaciones reales (play, pause, resume, siguiente, anterior) y una suscripción
 * al PlayerState del dispositivo activo para que el MiniPlayer refleje el estado real
 * del reproductor en lugar de datos ficticios.
 */
class SpotifyAppRemoteManager(
    private val context: Context,
    private val clientId: String,
    private val redirectUri: String
) {
    private var spotifyAppRemote: SpotifyAppRemote? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    /** Indica si hay una conexión activa con Spotify App Remote. */
    val isConnected: Boolean
        get() = spotifyAppRemote != null

    /**
     * Estado actual del reproductor como StateFlow. Emite el PlayerState recibido del
     * dispositivo conectado y mantiene el último valor para nuevos suscriptores.
     */
    private val _playerState = MutableStateFlow<PlayerState?>(null)
    val playerState: StateFlow<PlayerState?> = _playerState.asStateFlow()

    /**
     * Conecta con la app de Spotify instalada en el dispositivo.
     * Ejecuta onConnected(appRemote) cuando la conexión se establece.
     */
    fun connect(onConnected: (SpotifyAppRemote) -> Unit) {
        if (spotifyAppRemote != null) {
            onConnected(spotifyAppRemote!!)
            return
        }

        val connectionParams = ConnectionParams.Builder(clientId)
            .setRedirectUri(redirectUri)
            .showAuthView(true)
            .build()

        SpotifyAppRemote.connect(context, connectionParams, object : Connector.ConnectionListener {
            override fun onConnected(appRemote: SpotifyAppRemote) {
                spotifyAppRemote = appRemote
                // Iniciar la suscripción al PlayerState una vez conectado
                scope.launch {
                    appRemote.playerApi.subscribeToPlayerState().setEventCallback { state ->
                        _playerState.value = state
                    }
                }
                onConnected(appRemote)
            }

            override fun onFailure(throwable: Throwable) {
                // Error de conexión: no hay app de Spotify instalada o no responde.
                // El llamador puede decidir mostrar un aviso al usuario.
            }
        })
    }

    /** Reproduce el URI dado (track, álbum, playlist o contexto). */
    fun play(uri: String) {
        spotifyAppRemote?.playerApi?.play(uri)
    }

    /** Pausa la reproducción actual. */
    fun pause() {
        spotifyAppRemote?.playerApi?.pause()
    }

    /** Reanuda la reproducción pausada. */
    fun resume() {
        spotifyAppRemote?.playerApi?.resume()
    }

    /** Salta a la siguiente pista. */
    fun skipNext() {
        spotifyAppRemote?.playerApi?.skipNext()
    }

    /** Salta a la pista anterior. */
    fun skipPrevious() {
        spotifyAppRemote?.playerApi?.skipPrevious()
    }

    /** Desconecta de Spotify App Remote y libera la referencia. */
    fun disconnect() {
        scope.cancel()
        spotifyAppRemote?.let { SpotifyAppRemote.disconnect(it) }
        spotifyAppRemote = null
    }
}
