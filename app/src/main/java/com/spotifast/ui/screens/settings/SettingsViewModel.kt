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

class SettingsViewModel(private val context: Context) : ViewModel() {
    private val tokenStore = SecureTokenStore(context)
    private val repository = SpotifyRepository(tokenStore)
 
    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
 
    fun saveClientId(clientId: String) {
        tokenStore.saveClientId(clientId)
        _uiState.value = _uiState.value.copy(clientId = clientId, error = null, success = null)
    }
 
    fun getEffectiveClientId(): String {
        return tokenStore.getClientId() ?: ""
    }
 
    fun isAuthenticated(): Boolean {
        return repository.isAuthenticated()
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
            if (error != null) {
                when (error) {
                    "access_denied" -> {
                        _uiState.value = _uiState.value.copy(
                            status = AuthStatus.DISCONNECTED,
                            error = "Autorización cancelada por el usuario."
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            status = AuthStatus.DISCONNECTED,
                            error = "Error de Spotify: $error. ${errorDescription ?: ""}"
                        )
                    }
                }
                return@launch
            }
 
            if (code == null || code.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "No se recibió código de autorización."
                )
                return@launch
            }
 
            val storedState = tokenStore.getState()
            if (state == null || state != storedState) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "Estado de seguridad inválido. Intenta conectar nuevamente."
                )
                return@launch
            }
 
            _uiState.value = _uiState.value.copy(
                status = AuthStatus.CONNECTING,
                error = null
            )
 
            try {
                val codeVerifier = tokenStore.getCodeVerifier() ?: throw Exception("code_verifier no encontrado")
                val clientId = tokenStore.getClientId() ?: throw Exception("Client ID no encontrado")
 
                val tokenService = SpotifyAuthService.getTokenService()
                val params = mapOf(
                    "grant_type" to "authorization_code",
                    "code" to code,
                    "redirect_uri" to SPOTIFY_REDIRECT_URI,
                    "client_id" to clientId,
                    "code_verifier" to codeVerifier
                )
 
                val tokenResponse = withContext(Dispatchers.IO) {
                    tokenService.getToken(params)
                }
 
                tokenStore.saveTokens(
                    accessToken = tokenResponse.access_token,
                    refreshToken = tokenResponse.refresh_token,
                    expiresInSeconds = tokenResponse.expires_in
                )
 
                repository.loadUserProfile()
                val profileState = repository.userProfile.value
 
                when (profileState) {
                    is MaybachUiState.Success<SpotifyUserProfile?> -> {
                        val profile = profileState.data
                        _uiState.value = _uiState.value.copy(
                            status = AuthStatus.CONNECTED,
                            profile = profile,
                            error = null,
                            success = "Conectado a Spotify correctamente"
                        )
                    }
                    is MaybachUiState.Error -> {
                        _uiState.value = _uiState.value.copy(
                            status = AuthStatus.DISCONNECTED,
                            error = profileState.message ?: "Error cargando el perfil de Spotify"
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            status = AuthStatus.DISCONNECTED,
                            error = "No se pudo verificar el perfil de Spotify."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "Error intercambiando el código: ${e.message ?: "desconocido"}"
                )
            }
        }
    }
 
    fun refreshToken() {
        viewModelScope.launch {
            val refreshToken = tokenStore.getRefreshToken() ?: return@launch
            val clientId = tokenStore.getClientId() ?: return@launch
 
            try {
                val tokenService = SpotifyAuthService.getTokenService()
                val params = mapOf(
                    "grant_type" to "refresh_token",
                    "refresh_token" to refreshToken,
                    "client_id" to clientId
                )
 
                val tokenResponse = withContext(Dispatchers.IO) {
                    tokenService.getToken(params)
                }
 
                tokenStore.saveTokens(
                    accessToken = tokenResponse.access_token,
                    refreshToken = tokenResponse.refresh_token ?: refreshToken,
                    expiresInSeconds = tokenResponse.expires_in
                )
 
                repository.loadUserProfile()
                val profileState = repository.userProfile.value
 
                if (profileState is MaybachUiState.Success<SpotifyUserProfile?>) {
                    val profile = profileState.data
                    _uiState.value = _uiState.value.copy(
                        status = AuthStatus.CONNECTED,
                        profile = profile,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        status = AuthStatus.DISCONNECTED,
                        error = "No se pudo renovar la sesión."
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    status = AuthStatus.DISCONNECTED,
                    error = "Error renovando token: ${e.message ?: "desconocido"}"
                )
            }
        }
    }
 
    fun logout() {
        tokenStore.clear()
        repository.logout()
        _uiState.value = SettingsUiState()
    }
}
