package com.spotifast.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun Header(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Spotifast",
            style = MaterialTheme.typography.displayLarge,
            color = TextPrimary
        )
        Text(
            text = "Tu música, elevada",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
