package com.spotifast.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.ui.theme.SurfaceColor
import com.spotifast.ui.theme.TextSecondary

@Composable
fun SearchBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
            .height(48.dp)
            .background(SurfaceColor),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(text = "Buscar música...", modifier = Modifier.padding(16.dp), color = TextSecondary)
    }
}
