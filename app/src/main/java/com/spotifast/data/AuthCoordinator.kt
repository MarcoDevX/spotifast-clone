package com.spotifast.data

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import retrofit2.HttpException

/**
 * Coordinador único de autenticación de Spotify.
 *
 * Es el propietario del estado de sesión, la persistencia de tokens, la renovación
 * automática y el procesamiento del callback de OAuth (tanto en onCreate como en onNewIntent).
 *
 * Se inicializa una vez desde MainActivity con el Context de la aplicación.
 */
class AuthCoordinator internal constructor(
    private val context: Context,
    private val injectedTokenStore: TokenStore? = null,
    private val dispatcher: kotlinx.coroutines.CoroutineDispatcher = Dispatchers.Main
) {

    private val tokenStore: TokenStore = injectedTokenStore ?: SecureTokenStore(context)

    /* ===== Coroutine scope propio (no es ViewModel) ===== */

    // Coroutine scope con SupervisorJob: una excepción en una corrutina hija no cancela
    // el scope entero. Se usa el dispatcher inyectado (o Dispatchers.Main por defecto).
    private val scope = CoroutineScope(dispatcher + kotlinx.coroutines.SupervisorJob())

    /* ===== Estado de autenticación ===== */

    sealed class AuthState {
        object Disconnected : AuthState()
        object WaitingAuthorization : AuthState()
        object Connecting : AuthState()
        data class Connected(val profile: SpotifyUserProfile?) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Disconnected)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /* ===== Renovación de tokens (evitar renovaciones concurrentes) ===== */

    private val refreshMutex = Mutex()

    /* ===== Callbacks pendientes (evitar procesamiento doble) ===== */

    @Volatile
    private var processedCallbackId: String? = null

    /* ===== Inicialización ===== */

    companion object {
        @Volatile
        private var instance: AuthCoordinator? = null

        fun init(context: Context, tokenStore: TokenStore? = null): AuthCoordinator {
            return instance ?: AuthCoordinator(context.applicationContext, tokenStore).also { instance = it }
        }

        /** Reinicia la instancia para pruebas. Solo usar en tests. */
        fun resetForTests() {
            instance = null
        }

        fun get(): AuthCoordinator =
            instance ?: throw IllegalStateException("AuthCoordinator no inicializado. Llama a init(context) primero.")
    }

    /* ===== Restauración de sesión al iniciar ===== */

    fun restoreSession() {
        val accessToken = tokenStore.getAccessToken()
        if (accessToken == null || accessToken.isBlank()) {
            _authState.value = AuthState.Disconnected
            return
        }

        if (tokenStore.isTokenExpired()) {
            // Intentar renovar silenciosamente
            scope.launch {
                refreshAccessTokenInternal()
            }
            return
        }

        // Token válido: cargar perfil para confirmar conexión activa
        scope.launch {
            loadProfileFromToken(accessToken)
        }
    }

    /* ===== Procesamiento del callback de OAuth ===== */

    /**
     * Recibe el Intent de MainActivity (tanto onCreate como onNewIntent).
     * Extrae los parámetros del callback de Spotify y los entrega a processCallback.
     */
    fun handleIntent(intent: Intent?) {
        val data = intent?.data
        if (data == null || data.scheme != "maybach-auth" || data.host != "spotify-callback") {
            return
        }

        val code = data.getQueryParameter("code")
        val state = data.getQueryParameter("state")
        val error = data.getQueryParameter("error")
        val errorDescription = data.getQueryParameter("error_description")

        // Evitar procesar el mismo callback dos veces
        val callbackId = buildString {
            append(code ?: "")
            append("|")
            append(state ?: "")
            append("|")
            append(error ?: "")
        }

        if (callbackId == processedCallbackId) {
            return
        }

        processedCallbackId = callbackId

        scope.launch {
            processCallback(
                code = code,
                state = state,
                error = error,
                errorDescription = errorDescription
            )
        }
    }

    private suspend fun processCallback(
        code: String?,
        state: String?,
        error: String?,
        errorDescription: String?
    ) {
        if (error != null) {
            when (error) {
                "access_denied" -> {
                    _authState.value = AuthState.Error("Autorización cancelada por el usuario.")
                }
                else -> {
                    _authState.value = AuthState.Error("Error de Spotify: $error. ${errorDescription ?: ""}")
                }
            }
            return
        }

        if (code == null || code.isBlank()) {
            _authState.value = AuthState.Error("No se recibió código de autorización.")
            return
        }

        val storedState = tokenStore.getState()
        if (state == null || state != storedState) {
            _authState.value = AuthState.Error("Estado de seguridad inválido. Intenta conectar nuevamente.")
            return
        }

        _authState.value = AuthState.Connecting

        try {
            val codeVerifier = tokenStore.getCodeVerifier()
                ?: throw Exception("code_verifier no encontrado")
            val clientId = tokenStore.getClientId()
                ?: throw Exception("Client ID no encontrado")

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

            loadProfileFromToken(tokenResponse.access_token)

        } catch (e: Exception) {
            _authState.value = AuthState.Error("Error intercambiando el código: ${e.message ?: "desconocido"}")
        }
    }

    /* ===== Carga de perfil ===== */

    private suspend fun loadProfileFromToken(accessToken: String) {
        try {
            val service = SpotifyApiClient.getService(tokenStore)
            val user = service.getCurrentUser()
            val profile = SpotifyUserProfile(
                id = user.id,
                displayName = user.display_name,
                email = null,
                product = null
            )
            _authState.value = AuthState.Connected(profile)
        } catch (e: Exception) {
            _authState.value = AuthState.Error("Error cargando el perfil de Spotify: ${e.message ?: "desconocido"}")
        }
    }

    /* ===== Token válido para peticiones API ===== */

    /**
     * Devuelve un access token válido, renovándolo si está cerca de expirar.
     * Devuelve null si no hay sesión ni se puede renovar.
     */
    suspend fun getValidAccessToken(): String? {
        val token = tokenStore.getAccessToken()
        if (token == null || token.isBlank()) {
            return null
        }

        if (!tokenStore.isTokenExpired()) {
            return token
        }

        // Token expirado: intentar renovar
        val refreshed = refreshAccessTokenInternal()
        return if (refreshed) tokenStore.getAccessToken() else null
    }

    /**
     * Renueva el access token usando el refresh token.
     * Devuelve true si la renovación tuvo éxito.
     */
    private suspend fun refreshAccessTokenInternal(): Boolean {
        return refreshMutex.withLock {
            val refreshToken = tokenStore.getRefreshToken()
            val clientId = tokenStore.getClientId()
            if (refreshToken == null || clientId == null) {
                _authState.value = AuthState.Disconnected
                return@withLock false
            }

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

                // Recargar perfil con el nuevo token
                loadProfileFromToken(tokenResponse.access_token)
                true

            } catch (e: Exception) {
                _authState.value = AuthState.Disconnected
                false
            }
        }
    }

    /**
     * Renueva el token y devuelve el nuevo access token, o null si falla.
     * Llamado desde SettingsViewModel.refreshToken().
     */
    suspend fun refreshToken(): String? {
        val success = refreshAccessTokenInternal()
        return if (success) tokenStore.getAccessToken() else null
    }

    /* ===== Estado de autenticación ===== */

    fun isAuthenticated(): Boolean {
        val state = _authState.value
        return state is AuthState.Connected
    }

    fun getCurrentProfile(): SpotifyUserProfile? {
        val state = _authState.value
        return if (state is AuthState.Connected) state.profile else null
    }

    /* ===== Cierre de sesión ===== */

    fun logout() {
        tokenStore.clear()
        processedCallbackId = null
        _authState.value = AuthState.Disconnected
    }

    /* ===== Verificación de error 401 ===== */

    /**
     * Determina si una excepción de Retrofit es un error de autenticación (401).
     * No imprime tokens ni secretos en logs.
     */
    fun isAuthError(throwable: Throwable): Boolean {
        return throwable is HttpException && throwable.code() == 401
    }
}
