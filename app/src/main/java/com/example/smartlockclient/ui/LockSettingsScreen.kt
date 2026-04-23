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
    onNavigateBack: () -> Unit,
    onLockDeleted: () -> Unit
) {
    val lockName by viewModel.lockName.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val roles by viewModel.roles.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()

    var editNameText by remember { mutableStateOf(lockName) }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showDeleteLockDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        },
        floatingActionButton = {
            if (currentUserRole == "OWNER" || currentUserRole == "ADMIN") {
                FloatingActionButton(onClick = { showAddUserDialog = true }) {
                    Icon(Icons.Default.PersonAdd, "Add")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text("General Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = editNameText,
                    onValueChange = { editNameText = it },
                    label = { Text("Lock Name") },
                    modifier = Modifier.weight(1f),
                    enabled = (currentUserRole == "OWNER" || currentUserRole == "ADMIN")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.saveNewName(editNameText) },
                    enabled = editNameText.isNotBlank() && editNameText != lockName && !isLoading && (currentUserRole == "OWNER" || currentUserRole == "ADMIN")
                ) { Text("Save") }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(24.dp))

            Text("Users & Roles", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading && roles.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn {
                    items(roles, key = { it.userID }) { roleItem ->

                        val canDelete = (currentUserRole == "OWNER" || currentUserRole == "ADMIN") && roleItem.lockRole != "OWNER"
                        UserRoleItem(
                            email = roleItem.email ?: "Unknown email",
                            role = roleItem.lockRole,
                            canDelete = canDelete,
                            onDelete = { viewModel.removeUser(roleItem.email ?: "") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(24.dp))

            if (currentUserRole == "OWNER" || currentUserRole == "ADMIN") {
                Button(
                    onClick = { showDeleteLockDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete Lock")
                }
            }
        }

        if (errorMessage != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Error") },
                text = { Text(errorMessage!!) },
                confirmButton = {
                    Button(onClick = { viewModel.clearError() }) { Text("OK") }
                }
            )
        }

        if (showDeleteLockDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteLockDialog = false },
                title = { Text("Delete Lock") },
                text = { Text("Are you sure you want to delete this lock? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteLock(onSuccess = onLockDeleted)
                            showDeleteLockDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteLockDialog = false }) { Text("Cancel") }
                }
            )
        }

        if (showAddUserDialog) {
            var newEmail by remember { mutableStateOf("") }

            var selectedRole by remember { mutableStateOf("GUEST") }
            val rolesOptions = listOf("ADMIN", "MEMBER", "GUEST")
            var expandedRoleDropdown by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showAddUserDialog = false },
                title = { Text("Add User") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it },
                            label = { Text("User Email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ExposedDropdownMenuBox(
                            expanded = expandedRoleDropdown,
                            onExpandedChange = { expandedRoleDropdown = !expandedRoleDropdown }
                        ) {
                            OutlinedTextField(
                                value = selectedRole,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Role") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRoleDropdown) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedRoleDropdown,
                                onDismissRequest = { expandedRoleDropdown = false }
                            ) {
                                rolesOptions.forEach { roleOption ->
                                    DropdownMenuItem(
                                        text = { Text(roleOption) },
                                        onClick = {
                                            selectedRole = roleOption
                                            expandedRoleDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.addUser(newEmail, selectedRole)
                        showAddUserDialog = false
                    }) { Text("Add") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddUserDialog = false }) { Text("Cancel") }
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
                Text(text = "Role: $role", style = MaterialTheme.typography.bodySmall)
            }
            if (canDelete) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            }
        }
    }
}