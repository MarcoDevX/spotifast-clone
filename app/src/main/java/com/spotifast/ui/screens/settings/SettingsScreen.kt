package com.spotifast.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.ui.theme.DarkBackground
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary
import com.spotifast.ui.theme.SpotifastTheme

@Composable
fun SettingsScreen() {
    SpotifastTheme {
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
                Text(
                    text = "Ajustes",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                // Sección Integración Spotify
                Text(
                    text = "Cuenta e integraciones",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(com.spotifast.ui.theme.CardColor, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Spotify",
                        color = TextPrimary,
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}
