package com.example.smartlockclient.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartlockclient.data.LockDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val locks by viewModel.locks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val showDialog by viewModel.showAddDialog.collectAsState()


    var lockIdToDelete by remember { mutableStateOf<String?>(null) }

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


    if (lockIdToDelete != null) {
        AlertDialog(
            onDismissRequest = { lockIdToDelete = null },
            title = { Text("Удаление замка") },
            text = { Text("Вы уверены, что хотите удалить этот замок? Это действие нельзя отменить.") },
            confirmButton = {
                Button(
                    onClick = {

                        viewModel.deleteLock(lockIdToDelete!!)
                        lockIdToDelete = null
                    },

                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { lockIdToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Мои замки") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.setShowAddDialog(true) }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить замок")
            }
        }
    ) { padding ->
        if (isLoading && locks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (locks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("У вас пока нет замков. Нажмите '+' чтобы добавить.")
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

                        onDelete = { lockIdToDelete = lock.lockId }
                    )
                }
            }
        }
    }
}

@Composable
fun LockItem(lock: LockDto, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = lock.name, style = MaterialTheme.typography.titleLarge)
                    Text(text = "Статус: ${lock.status}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (lock.locked) "🔒 Заблокирован" else "🔓 Разблокирован",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (lock.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lock.locked) "Открыть" else "Закрыть")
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
        title = { Text("Новый замок") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название (напр. Входная дверь)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = { Text("Серийный номер") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, serialNumber, timezone) },
                enabled = name.isNotBlank() && serialNumber.isNotBlank()
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}