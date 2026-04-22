package com.example.smartlockclient.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockSettingsScreen(
    viewModel: LockSettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val lockName by viewModel.lockName.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val roles by viewModel.roles.collectAsState()

    var editNameText by remember { mutableStateOf(lockName) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Налаштування") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, "Назад") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddUserDialog = true }) {
                Icon(Icons.Default.PersonAdd, "Додати")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text("Основні налаштування", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = editNameText,
                    onValueChange = { editNameText = it },
                    label = { Text("Назва замка") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.saveNewName(editNameText) },
                    enabled = editNameText.isNotBlank() && editNameText != lockName && !isLoading
                ) { Text("Зберегти") }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(24.dp))

            Text("Користувачі та Ролі", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading && roles.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn {
                    items(roles, key = { it.userID }) { roleItem ->

                        val canDelete = roleItem.lockRole != "OWNER"
                        UserRoleItem(
                            email = roleItem.email ?: "Невідомий email",
                            role = roleItem.lockRole,
                            canDelete = canDelete,
                            onDelete = { viewModel.removeUser(roleItem.email ?: "") }
                        )
                    }
                }
            }
        }

        if (showAddUserDialog) {
            var newEmail by remember { mutableStateOf("") }

            var selectedRole by remember { mutableStateOf("GUEST") }

            AlertDialog(
                onDismissRequest = { showAddUserDialog = false },
                title = { Text("Додати користувача") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it },
                            label = { Text("Email користувача") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Роль: $selectedRole", style = MaterialTheme.typography.bodyMedium)

                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.addUser(newEmail, selectedRole)
                        showAddUserDialog = false
                    }) { Text("Додати") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddUserDialog = false }) { Text("Скасувати") }
                }
            )
        }
    }
}

@Composable
fun UserRoleItem(email: String, role: String, canDelete: Boolean, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = email, style = MaterialTheme.typography.bodyLarge)
                Text(text = "Роль: $role", style = MaterialTheme.typography.bodySmall)
            }
            if (canDelete) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Видалити") }
            }
        }
    }
}