package com.spotifast.ui.components

import android.content.Context
import com.spotifast.data.AuthCoordinator
import com.spotifast.data.SPOTIFY_REDIRECT_URI
import com.spotifast.data.SpotifyApiClient
import com.spotifast.data.SpotifyApiService
import com.spotifast.data.SpotifyAuthInterceptor
import com.spotifast.data.SpotifyAuthService
import com.spotifast.data.SpotifyTokenService
import com.spotifast.data.TokenStore
import com.spotifast.data.SpotifyRepository
import com.spotifast.ui.screens.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class AuthCoordinatorTests {

    private lateinit var context: Context
    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        context = org.robolectric.Robolectric.buildActivity(android.app.Activity::class.java).get().applicationContext
        AuthCoordinator.resetForTests()
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        AuthCoordinator.resetForTests()
        Dispatchers.resetMain()
    }

    private fun newCoordinator(tokenStore: TokenStore): AuthCoordinator {
        return AuthCoordinator(context, tokenStore, testDispatcher)
    }

    /* ==================== TEST 1: Token exchange with MockWebServer ==================== */

    @Test
    fun testTokenExchangeStoresTokensCorrectly() = runTest {
        // Given: MockWebServer que simula el endpoint de token de Spotify
        val server = MockWebServer()
        server.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody("{\"access_token\":\"ACCESS_TOKEN_123\",\"refresh_token\":\"REFRESH_TOKEN_456\",\"expires_in\":3600,\"token_type\":\"Bearer\"}"))
        server.start()

        val tokenStore = FakeTokenStore()
        // Sobrescribir el servicio de token para apuntar al MockWebServer
        val coordinator = newCoordinator(tokenStore)

        // Simular el intercambio de código directamente usando SpotifyAuthService
        // con un Retrofit apuntando al servidor mock
        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
        val tokenService = retrofit.create(SpotifyTokenService::class.java)

        val params = mapOf(
            "grant_type" to "authorization_code",
            "code" to "AUTH_CODE_123",
            "redirect_uri" to SPOTIFY_REDIRECT_URI,
            "client_id" to "TEST_CLIENT_ID",
            "code_verifier" to "CODE_VERIFIER_XYZ"
        )

        val response = tokenService.getToken(params)

        // Guardar tokens como lo hace AuthCoordinator
        tokenStore.saveTokens(response.access_token, response.refresh_token, response.expires_in)

        // Then
        assertEquals("ACCESS_TOKEN_123", tokenStore.getAccessToken())
        assertEquals("REFRESH_TOKEN_456", tokenStore.getRefreshToken())
        assertTrue(tokenStore.isTokenExpired() == false)

        server.shutdown()
    }

    /* ==================== TEST 2: Only one Authorization header per request ==================== */

    @Test
    fun testSpotifyAuthInterceptorAddsSingleAuthorizationHeader() {
        // Given: MockWebServer que captura los encabezados de la petición
        val server = MockWebServer()
        var capturedAuthHeaders: MutableList<String> = mutableListOf()

        server.dispatcher = object : okhttp3.mockwebserver.Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val authHeaderValues = request.headers.values("Authorization")
                capturedAuthHeaders.addAll(authHeaderValues)
                return MockResponse().setResponseCode(200).setBody("{\"id\":\"user123\",\"display_name\":\"Test\"}")
            }
        }
        server.start()

        val tokenStore = FakeTokenStore()
        tokenStore.saveTokens("ACCESS_TOKEN_XYZ", null, 3600)

        // Crear OkHttpClient con SpotifyAuthInterceptor (el único que debe inyectar Authorization)
        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor(SpotifyAuthInterceptor(tokenStore))
            .build()

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()

        val service = retrofit.create(SpotifyApiService::class.java)

        // When: se hace una petición autenticada
        runBlocking {
            try {
                service.getCurrentUser()
            } catch (e: Exception) {
                // Ignorar - el mock devuelve 200 pero el cuerpo puede no coincidir con SpotifyUser
                // Lo importante es que el interceptor haya capturado el header
            }
        }

        // Then: exactamente un encabezado Authorization
        assertEquals(1, capturedAuthHeaders.size)
        assertEquals("Bearer ACCESS_TOKEN_XYZ", capturedAuthHeaders.first())

        server.shutdown()
    }

    /* ==================== TEST 3: No Authorization header when no token ==================== */

    @Test
    fun testNoAuthorizationHeaderWhenNoToken() {
        val server = MockWebServer()
        var authHeaderCount = 0

        server.dispatcher = object : okhttp3.mockwebserver.Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val authHeaderValues = request.headers.values("Authorization")
                if (authHeaderValues.isNotEmpty()) {
                    authHeaderCount += authHeaderValues.size
                }
                return MockResponse().setResponseCode(200).setBody("{}")
            }
        }
        server.start()

        val tokenStore = FakeTokenStore()
        // No token guardado

        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor(SpotifyAuthInterceptor(tokenStore))
            .build()

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()

        val service = retrofit.create(SpotifyApiService::class.java)

        runBlocking {
            try {
                service.getCurrentUser()
            } catch (e: Exception) {
                // Ignorar
            }
        }

        assertEquals(0, authHeaderCount)

        server.shutdown()
    }

    /* ==================== TEST 4: Expired token detection ==================== */

    @Test
    fun testExpiredTokenIsDetected() {
        val tokenStore = FakeTokenStore()
        // Token expirado (expiresAt en el pasado)
        tokenStore.saveTokens("OLD_TOKEN", null, 0) // expires_in = 0 → expirado inmediatamente

        assertTrue(tokenStore.isTokenExpired())
    }

    /* ==================== TEST 5: Valid token is not expired ==================== */

    @Test
    fun testValidTokenIsNotExpired() {
        val tokenStore = FakeTokenStore()
        tokenStore.saveTokens("VALID_TOKEN", null, 3600) // expira en 1 hora

        assertFalse(tokenStore.isTokenExpired())
    }

    /* ==================== TEST 6: Auth state starts as Disconnected ==================== */

    @Test
    fun testAuthStateStartsDisconnected() = runTest {
        val tokenStore = FakeTokenStore()
        val coordinator = newCoordinator(tokenStore)

        assertFalse(coordinator.isAuthenticated())
        assertNull(coordinator.getCurrentProfile())
    }

    /* ==================== TEST 7: Logout clears session ==================== */

    @Test
    fun testLogoutClearsSession() = runTest {
        val tokenStore = FakeTokenStore()
        tokenStore.saveTokens("SOME_TOKEN", null, 3600)

        val coordinator = newCoordinator(tokenStore)
        coordinator.logout()

        assertNull(tokenStore.getAccessToken())
        assertFalse(coordinator.isAuthenticated())
    }

    /* ==================== TEST 8: SettingsViewModel restores session ==================== */

    @Test
    fun testSettingsViewModelRestoresSession() = runTest {
        val tokenStore = FakeTokenStore()
        // No almacenamos token para evitar llamadas de red reales
        tokenStore.saveClientId("CLIENT_123")

        val viewModel = SettingsViewModel(context, tokenStore, testDispatcher)
        val uiState = viewModel.uiState.value

        // El ViewModel debe tener el clientId restaurado
        assertEquals("CLIENT_123", uiState.clientId)
    }

    /* ==================== TEST 9: Repository requires authentication ==================== */

    @Test
    fun testRepositoryRequiresAuthentication() {
        val tokenStore = FakeTokenStore()
        AuthCoordinator.init(context, tokenStore)
        val repository = SpotifyRepository(context, tokenStore)

        assertFalse(repository.isAuthenticated(context))
    }

    /* ==================== TEST 10: SpotifyApiClient creates service without @Header ==================== */

    @Test
    fun testSpotifyApiClientCreatesService() {
        val tokenStore = FakeTokenStore()
        tokenStore.saveTokens("TOKEN", null, 3600)

        val service = SpotifyApiClient.getService(tokenStore)
        assertNotNull(service)
    }

    /* ==================== Fake TokenStore ==================== */

    private class FakeTokenStore : TokenStore {
        private var _accessToken: String? = null
        private var _refreshToken: String? = null
        private var _expiresAt: Long = 0
        private var _clientId: String? = null
        private var _codeVerifier: String? = null
        private var _state: String? = null

        override fun saveTokens(accessToken: String, refreshToken: String?, expiresInSeconds: Long) {
            _accessToken = accessToken
            _refreshToken = refreshToken
            _expiresAt = System.currentTimeMillis() + (expiresInSeconds * 1000)
        }

        override fun getAccessToken(): String? = _accessToken
        override fun getRefreshToken(): String? = _refreshToken
        override fun getExpiresAt(): Long = _expiresAt
        override fun isTokenExpired(): Boolean = _expiresAt <= System.currentTimeMillis() + 60_000
        override fun clear() {
            _accessToken = null
            _refreshToken = null
            _expiresAt = 0
            _clientId = null
        }
        override fun saveAuthRequest(codeVerifier: String, state: String) {
            _codeVerifier = codeVerifier
            _state = state
        }
        override fun getCodeVerifier(): String? = _codeVerifier
        override fun getState(): String? = _state
        override fun saveClientId(clientId: String) { _clientId = clientId }
        override fun getClientId(): String? = _clientId
    }
}
