package com.spotifast.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spotifast.BuildConfig
import com.spotifast.data.AuthCoordinator
import com.spotifast.data.SecureTokenStore
import com.spotifast.data.SpotifyAppRemoteManager
import com.spotifast.data.SpotifyRepository
import com.spotifast.data.SPOTIFY_REDIRECT_URI
import com.spotifast.ui.components.BottomNavigation
import com.spotifast.ui.components.MiniPlayer
import com.spotifast.ui.screens.home.HomeScreen
import com.spotifast.ui.screens.library.LibraryScreen
import com.spotifast.ui.screens.search.SearchScreen
import com.spotifast.ui.screens.settings.SettingsScreen
import com.spotifast.ui.theme.DarkBackground
import com.spotifast.ui.theme.SpotifastTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        SpotifyRepository.getInstance(applicationContext)
    }

    private val authCoordinator by lazy {
        AuthCoordinator.get()
    }

    private val appRemote by lazy {
        val tokenStore = SecureTokenStore(applicationContext)
        val clientId = tokenStore.getClientId() ?: BuildConfig.SPOTIFY_CLIENT_ID
        SpotifyAppRemoteManager(
            context = applicationContext,
            clientId = clientId,
            redirectUri = SPOTIFY_REDIRECT_URI
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar el coordinador de autenticación con el Context de la aplicación
        AuthCoordinator.init(applicationContext)

        // Restaurar sesión persistente si existe (token guardado, no expirado)
        AuthCoordinator.get().restoreSession()

        // Procesar callback de OAuth recibido en la creación de la Activity
        AuthCoordinator.get().handleIntent(intent)

        setContent {
            SpotifastTheme {
                var selectedIndex by remember { mutableIntStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DarkBackground,
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            MiniPlayer(appRemote = appRemote, modifier = Modifier.fillMaxWidth().height(72.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            BottomNavigation(
                                selectedIndex = selectedIndex,
                                onNavigationItemSelected = { selectedIndex = it },
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            )
                        }
                    }
                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        when (selectedIndex) {
                            0 -> HomeScreen(repository = repository, coordinator = authCoordinator)
                            1 -> SearchScreen(repository = repository, appRemote = appRemote, coordinator = authCoordinator)
                            2 -> LibraryScreen(repository = repository, coordinator = authCoordinator)
                            3 -> SettingsScreen()
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Conectar con Spotify App Remote cuando la actividad se hace visible
        appRemote.connect { appRemote ->
            // Conexión establecida; MiniPlayer recibirá PlayerState vía su flujo
        }
    }

    override fun onStop() {
        super.onStop()
        // Mantener la conexión activa en segundo plano si se desea reproducir;
        // aquí no desconectamos para permitir reproducción continua.
    }

    override fun onDestroy() {
        super.onDestroy()
        appRemote.disconnect()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        // Procesar callback de OAuth recibido mediante onNewIntent
        // (cuando la Activity ya existe y vuelve del navegador)
        AuthCoordinator.get().handleIntent(intent)
    }
}
