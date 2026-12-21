package com.spotifast.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.ui.theme.GlassSurface
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun BottomNavigation(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(GlassSurface, RoundedCornerShape(16.dp))
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Inicio", color = TextPrimary)
        Text(text = "Buscar", color = TextSecondary)
        Text(text = "Biblioteca", color = TextSecondary)
    }
}
