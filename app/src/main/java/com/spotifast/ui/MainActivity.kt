package com.spotifast.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.spotifast.ui.theme.SpotifastTheme
import com.spotifast.ui.screens.home.HomeScreen

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import com.spotifast.ui.components.BottomNavigation
import com.spotifast.ui.components.MiniPlayer
import androidx.compose.foundation.layout.*
import com.spotifast.ui.screens.home.HomeScreen
import com.spotifast.ui.screens.settings.SettingsScreen
import com.spotifast.ui.theme.DarkBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                            else -> Text("Pantalla en desarrollo", color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }
        }
    }
}
