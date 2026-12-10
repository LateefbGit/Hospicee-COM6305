package com.hospice.app.ui.staff

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import com.hospice.app.data.ServiceLocator
import com.hospice.app.data.entities.RoleName
import com.hospice.app.ui.common.AppScaffold
import com.hospice.app.ui.common.ChoiceField
import com.hospice.app.ui.common.EmptyState
import com.hospice.app.ui.common.ErrorText
import com.hospice.app.ui.common.FormField
import com.hospice.app.ui.common.LoadingState
import kotlinx.coroutines.launch

@Composable
fun StaffListScreen(onBack: () -> Unit, onAdd: () -> Unit) {
    val rows by remember { ServiceLocator.staff.staff() }.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold(
        title = "Staff", onBack = onBack,
        fab = { FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Add staff member") } }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            ErrorText(error)
            val list = rows
            when {
                list == null -> LoadingState()
                list.isEmpty() -> EmptyState("No staff found.")
                else -> LazyColumn {
                    items(list, key = { it.staffId }) { s ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(s.fullName, style = MaterialTheme.typography.titleMedium)
                                Text("${RoleName.valueOf(s.role).label} | ${s.jobTitle}", style = MaterialTheme.typography.bodySmall)
                                Text("Username: ${s.username} | ${if (s.active) "Active" else "Deactivated"}", style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            ServiceLocator.staff.setActive(s.userId, !s.active)
                                                .onFailure { error = it.message }
                                        }
                                    },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) { Text(if (s.active) "Deactivate account" else "Reactivate account") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffFormScreen(onDone: () -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val roleLabels = RoleName.entries.associateBy { it.label }

    AppScaffold(title = "Add staff member", onBack = onBack) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            FormField("First name", first, { first = it }, maxLength = 50)
            FormField("Surname", last, { last = it }, maxLength = 50)
            FormField("Job title", title, { title = it }, maxLength = 60)
            FormField("Email", email, { email = it }, keyboard = KeyboardType.Email, maxLength = 100)
            ChoiceField("Role", roleLabels.keys.toList(), role) { role = it }
            FormField("Username (lower-case)", username, { username = it }, maxLength = 30)
            OutlinedTextField(
                value = password, onValueChange = { password = it.take(128) },
                label = { Text("Initial password (12+ chars, mixed, symbol)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            ErrorText(error)
            Button(
                enabled = !saving, modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val selected = roleLabels[role]
                    if (selected == null) { error = "Select a role."; return@Button }
                    saving = true; error = null
                    scope.launch {
                        ServiceLocator.staff.createStaff(username, password, selected, first, last, title, email)
                            .onSuccess { onDone() }.onFailure { error = it.message }
                        password = ""; saving = false
                    }
                }
            ) { Text(if (saving) "Saving…" else "Create account") }
            Spacer(Modifier.height(24.dp))
        }
    }
}
