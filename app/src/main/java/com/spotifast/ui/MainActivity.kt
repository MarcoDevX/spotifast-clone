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
import com.spotifast.ui.components.BottomNavigation
import com.spotifast.ui.components.MiniPlayer
import com.spotifast.ui.screens.home.HomeScreen
import com.spotifast.ui.screens.settings.SettingsScreen
import com.spotifast.ui.theme.DarkBackground
import com.spotifast.ui.theme.SpotifastTheme
 
class MainActivity : ComponentActivity() {
    // Datos pendientes del callback de autenticación de Spotify
    var pendingAuthCode: String? = null
        private set
    var pendingAuthState: String? = null
        private set
    var pendingAuthError: String? = null
        private set
    var pendingAuthErrorDescription: String? = null
        private set
 
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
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
                            MiniPlayer(modifier = Modifier.fillMaxWidth().height(72.dp))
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
                            0 -> HomeScreen()
                            3 -> SettingsScreen()
                            else -> Text("Pantalla en desarrollo", color = Color.White)
                        }
                    }
                }
            }
        }
    }
 
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }
 
    private fun handleIntent(intent: Intent?) {
        val data = intent?.data
        if (data != null && data.scheme == "maybach-auth" && data.host == "spotify-callback") {
            pendingAuthCode = data.getQueryParameter("code")
            pendingAuthState = data.getQueryParameter("state")
            pendingAuthError = data.getQueryParameter("error")
            pendingAuthErrorDescription = data.getQueryParameter("error_description")
        }
    }
 
    /** Consume y limpia los datos pendientes del callback. */
    fun consumePendingAuth(): AuthCallbackData? {
        if (pendingAuthCode == null && pendingAuthState == null && pendingAuthError == null) {
            return null
        }
        val data = AuthCallbackData(
            code = pendingAuthCode,
            state = pendingAuthState,
            error = pendingAuthError,
            errorDescription = pendingAuthErrorDescription
        )
        pendingAuthCode = null
        pendingAuthState = null
        pendingAuthError = null
        pendingAuthErrorDescription = null
        return data
    }
}
 
data class AuthCallbackData(
    val code: String?,
    val state: String?,
    val error: String?,
    val errorDescription: String?
)
