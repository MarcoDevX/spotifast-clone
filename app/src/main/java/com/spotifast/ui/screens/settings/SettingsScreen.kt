package com.spotifast.ui.screens.settings
 
import android.content.Context
import android.net.Uri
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
import com.spotifast.ui.MainActivity
import com.spotifast.ui.theme.*
 
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val activity = context as MainActivity
    val viewModel: SettingsViewModel = remember { SettingsViewModel(context) }
    val uiState by viewModel.uiState.collectAsState()
 
    // Procesar callback de autenticación cuando regrese de Spotify
    var callbackProcessed by remember { mutableBooleanStateOf(false) }
 
    LaunchedEffect(Unit) {
        // Al entrar a la pantalla, verificar si hay un callback pendiente de autenticación
        val pending = activity.consumePendingAuth()
        if (pending != null) {
            viewModel.handleAuthCallback(
                code = pending.code,
                state = pending.state,
                error = pending.error,
                errorDescription = pending.errorDescription
            )
            callbackProcessed = true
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
                    value = uiState.clientId,
                    onValueChange = {
                        viewModel.saveClientId(it)
                    },
                    label = { Text("Client ID", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
 
                when (uiState.status) {
                    SettingsViewModel.AuthStatus.DISCONNECTED -> {
                        Button(
                            onClick = { viewModel.startSpotifyAuth() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.clientId.isNotEmpty()
                        ) {
                            Text("Conectar con Spotify")
                        }
                    }
 
                    SettingsViewModel.AuthStatus.WAITING_AUTHORIZATION -> {
                        Text("Esperando autorización en el navegador...", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        CircularProgressIndicator(color = PrimaryColor)
                    }
 
                    SettingsViewModel.AuthStatus.CONNECTING -> {
                        Text("Verificando tu cuenta de Spotify...", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        CircularProgressIndicator(color = PrimaryColor)
                    }
 
                    SettingsViewModel.AuthStatus.CONNECTED -> {
                        Text(
                            "Conectado como ${uiState.profile?.displayName ?: uiState.profile?.id ?: "usuario"}",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Desconectar de Spotify")
                        }
                    }
 
                    SettingsViewModel.AuthStatus.ERROR -> {
                        Text(
                            uiState.error ?: "Error desconocido",
                            color = androidx.compose.ui.graphics.Color.Red,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                viewModel.saveClientId(uiState.clientId)
                                viewModel.startSpotifyAuth()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volver a intentar")
                        }
                    }
                }
 
                uiState.success?.let { success ->
                    Text(
                        success,
                        color = PrimaryColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
