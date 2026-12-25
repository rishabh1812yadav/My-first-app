package com.study.lock

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudyTimePickerDialog(onDismiss: () -> Unit, onConfirm: (hour: Int, minute: Int) -> Unit) {
    var hour by remember { mutableStateOf(6) }
    var minute by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Time Chuno", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ if (hour > 0) hour-- }) { Icon(Icons.Default.Remove, null) }
                    Text(String.format("%02d", hour), fontSize = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton({ if (hour < 23) hour++ }) { Icon(Icons.Default.Add, null) }
                }
                Text(":", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ if (minute > 0) minute-- }) { Icon(Icons.Default.Remove, null) }
                    Text(String.format("%02d", minute), fontSize = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton({ if (minute < 59) minute++ }) { Icon(Icons.Default.Add, null) }
                }
            }
        },
        confirmButton = { Button({ onConfirm(hour, minute) }) { Text("Save Alarm") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
