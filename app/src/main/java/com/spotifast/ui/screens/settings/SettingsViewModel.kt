package com.spotifast.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.spotifast.data.*

data class SettingsUiState(
    val clientId: String = "",
    val status: AuthStatus = AuthStatus.DISCONNECTED,
    val profile: SpotifyUserProfile? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

enum class AuthStatus {
    DISCONNECTED,
    WAITING_AUTHORIZATION,
    CONNECTING,
    CONNECTED,
    ERROR
}

class SettingsViewModel(
    private val context: Context,
    private val injectedTokenStore: TokenStore? = null,
    private val dispatcher: kotlinx.coroutines.CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {
    private val tokenStore: TokenStore = injectedTokenStore ?: SecureTokenStore(context)
    private val coordinator: AuthCoordinator

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        coordinator = com.spotifast.di.DependencyInjector.getAuthCoordinator(context)
        // Restaurar sesión al crear el ViewModel (al abrir Ajustes)
        restoreSession()
    }

    private fun toUiState(authState: AuthCoordinator.AuthState): SettingsUiState {
        return when (authState) {
            is AuthCoordinator.AuthState.Disconnected ->
                _uiState.value.copy(status = AuthStatus.DISCONNECTED, error = null, success = null)
            is AuthCoordinator.AuthState.WaitingAuthorization ->
                _uiState.value.copy(status = AuthStatus.WAITING_AUTHORIZATION, error = null, success = null)
            is AuthCoordinator.AuthState.Connecting ->
                _uiState.value.copy(status = AuthStatus.CONNECTING, error = null, success = null)
            is AuthCoordinator.AuthState.Connected ->
                _uiState.value.copy(
                    status = AuthStatus.CONNECTED,
                    profile = authState.profile,
                    error = null,
                    success = if (_uiState.value.status != AuthStatus.CONNECTED) "Conectado a Spotify correctamente" else null
                )
            is AuthCoordinator.AuthState.Error ->
                _uiState.value.copy(status = AuthStatus.ERROR, error = authState.message, success = null)
        }
    }

    fun saveClientId(clientId: String) {
        tokenStore.saveClientId(clientId)
        _uiState.value = _uiState.value.copy(clientId = clientId, error = null, success = null)
    }

    fun getEffectiveClientId(): String {
        return tokenStore.getClientId() ?: ""
    }

    fun isAuthenticated(): Boolean {
        return coordinator.isAuthenticated()
    }

    private fun restoreSession() {
        coordinator.restoreSession()
        // Sincronizar el clientId almacenado con el UI state
        _uiState.value = _uiState.value.copy(clientId = tokenStore.getClientId() ?: "")

        viewModelScope.launch(dispatcher) {
            coordinator.authState.collect { authState ->
                _uiState.value = toUiState(authState)
            }
        }
    }

    fun startSpotifyAuth() {
        val clientId = tokenStore.getClientId()
        if (clientId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(error = "Debes introducir un Client ID válido")
            return
        }

        _uiState.value = _uiState.value.copy(
            status = AuthStatus.WAITING_AUTHORIZATION,
            error = null,
            success = null
        )

        viewModelScope.launch {
            try {
                val codeVerifier = SpotifyAuthService.generateCodeVerifier()
                val codeChallenge = SpotifyAuthService.generateCodeChallenge(codeVerifier)
                val state = SpotifyAuthService.generateState()

                tokenStore.saveAuthRequest(codeVerifier, state)

                val authUrl = SpotifyAuthManager.getAuthUrl(
                    clientId = clientId,
                    redirectUri = SPOTIFY_REDIRECT_URI,
                    scopes = SPOTIFY_SCOPES,
                    codeChallenge = codeChallenge,
                    state = state
                )
                SpotifyAuthManager.initiateAuth(context, authUrl)

                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.CONNECTING,
                    success = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "Error iniciando la autorización: ${e.message ?: "desconocido"}"
                )
            }
        }
    }

    fun handleAuthCallback(code: String?, state: String?, error: String?, errorDescription: String?) {
        viewModelScope.launch {
            coordinator.handleIntent(
                android.content.Intent().setData(
                    android.net.Uri.parse("maybach-auth://spotify-callback")
                        .buildUpon()
                        .appendQueryParameter("code", code ?: "")
                        .appendQueryParameter("state", state ?: "")
                        .also { if (error != null) it.appendQueryParameter("error", error) }
                        .also { if (errorDescription != null) it.appendQueryParameter("error_description", errorDescription) }
                        .build()
                )
            )
        }
    }

    fun refreshToken() {
        viewModelScope.launch {
            val newToken = coordinator.refreshToken()
            if (newToken != null) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.CONNECTED,
                    profile = coordinator.getCurrentProfile(),
                    error = null,
                    success = "Sesión renovada correctamente"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "No se pudo renovar la sesión. Vuelve a conectar con Spotify."
                )
            }
        }
    }

    fun logout() {
        coordinator.logout()
        _uiState.value = SettingsUiState()
    }
}
