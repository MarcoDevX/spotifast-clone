package com.spotifast.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spotifast.ui.theme.GlassSurface
import com.spotifast.ui.theme.TextPrimary
import com.spotifast.ui.theme.TextSecondary

@Composable
fun BottomNavigation(modifier: Modifier = Modifier) {
    var selectedIndex by remember { mutableStateOf(0) }

    val items = listOf(
        NavItem(label = "Inicio", icon = Icons.Default.Home, selected = selectedIndex == 0),
        NavItem(label = "Buscar", icon = Icons.Default.Search, selected = selectedIndex == 1),
        NavItem(label = "Biblioteca", icon = Icons.Default.LibraryMusic, selected = selectedIndex == 2),
        NavItem(label = "Perfil", icon = Icons.Default.Person, selected = selectedIndex == 3)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(GlassSurface, RoundedCornerShape(28.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            BottomNavItem(
                label = item.label,
                icon = item.icon,
                selected = item.selected,
                onClick = { selectedIndex = index }
            )
        }
    }
}

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean
)

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .size(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color(0xFF84CC16) else TextSecondary
        )
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = if (selected) Color(0xFF84CC16) else TextSecondary,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}
