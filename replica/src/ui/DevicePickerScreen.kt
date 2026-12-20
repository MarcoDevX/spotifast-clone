package com.spotifast.ui

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DevicePickerScreen(devices: List<String>, onDeviceSelected: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Seleccionar dispositivo", modifier = Modifier.padding(bottom = 8.dp))
        LazyColumn {
            items(devices) { device ->
                Button(onClick = { onDeviceSelected(device) }, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(device)
                }
            }
        }
    }
}
