package com.example.smartlockclient.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartlockclient.data.LockDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel, onNavigateToSettings: (String, String) -> Unit, onNavigateToProfile: () -> Unit) {
    val locks by viewModel.locks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val showDialog by viewModel.showAddDialog.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.fetchLocks()
    }

    if (showDialog) {
        AddLockDialog(
            onDismiss = { viewModel.setShowAddDialog(false) },
            onConfirm = { name, serial, tz ->
                viewModel.addLock(name, serial, tz)
            }
        )
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("My Locks") },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                }
            ) 
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.setShowAddDialog(true) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Lock")
            }
        }
    ) { padding ->
        if (isLoading && locks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (locks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You don't have any locks yet. Tap '+' to add.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {

                items(
                    items = locks,
                    key = { lock -> lock.lockId }
                ) { lock ->
                    LockItem(
                        lock = lock,
                        onToggle = { viewModel.toggleLock(lock.lockId, lock.locked) },

                        onNavigateToSettings = { onNavigateToSettings(lock.lockId, lock.name) }
                    )
                }
            }
        }
    }
}

@Composable
fun LockItem(lock: LockDto, onToggle: () -> Unit, onNavigateToSettings: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = lock.name, style = MaterialTheme.typography.titleLarge)
                    Text(text = "Status: ${lock.status}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (lock.locked) "🔒 Locked" else "🔓 Unlocked",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (lock.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onNavigateToSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lock.locked) "Unlock" else "Lock")
            }
        }
    }
}

@Composable
fun AddLockDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }

    var timezone by remember { mutableStateOf("Europe/Kyiv") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Lock") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g. Front Door)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = { Text("Serial Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, serialNumber, timezone) },
                enabled = name.isNotBlank() && serialNumber.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}