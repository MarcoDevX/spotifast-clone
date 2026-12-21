package com.spotifast.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.spotifast.data.*
import com.spotifast.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Asumiendo la existencia de estas clases configuradas
    val tokenStore = remember { SecureTokenStore(context) }
    val repository = remember { SpotifyRepository(tokenStore) }
    
    var clientId by remember { mutableStateOf(tokenStore.getClientId() ?: "") }
    var isAuthenticated by remember { mutableStateOf(repository.isAuthenticated()) }
    var userProfile by remember { mutableStateOf<SpotifyUserProfile?>(null) }
    
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            repository.loadUserProfile()
            // Asumiendo que MaybachUiState se maneja o se expone directamente
            // Para simplificar, asumiremos que esto actualiza la UI
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Ajustes", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Cuenta e integraciones", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(16.dp))
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardColor, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Spotify", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                
                OutlinedTextField(
                    value = clientId,
                    onValueChange = { 
                        clientId = it
                        tokenStore.saveClientId(it) 
                    },
                    label = { Text("Client ID", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                
                if (isAuthenticated) {
                    Button(
                        onClick = { 
                            repository.logout()
                            isAuthenticated = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Desconectar de Spotify")
                    }
                } else {
                    Button(
                        onClick = {
                            val verifier = SpotifyAuthService.generateCodeVerifier()
                            val challenge = SpotifyAuthService.generateCodeChallenge(verifier)
                            val state = SpotifyAuthService.generateState()
                            val authUrl = SpotifyAuthManager.getAuthUrl(
                                clientId = clientId.ifEmpty { SPOTIFY_CLIENT_ID },
                                redirectUri = SPOTIFY_REDIRECT_URI,
                                scopes = SPOTIFY_SCOPES,
                                codeChallenge = challenge,
                                state = state
                            )
                            SpotifyAuthManager.initiateAuth(context, authUrl)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = clientId.isNotEmpty() || SPOTIFY_CLIENT_ID.isNotEmpty()
                    ) {
                        Text("Conectar con Spotify")
                    }
                }
            }
        }
    }
}
