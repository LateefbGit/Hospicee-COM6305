package com.hospice.app.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hospice.app.data.ServiceLocator
import com.hospice.app.ui.common.AppScaffold
import com.hospice.app.ui.common.ErrorText
import kotlinx.coroutines.launch

@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.take(128)) },
        label = { Text(label) }, singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    AppScaffold(title = "Change password", onBack = onBack) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("Use at least 12 characters with upper-case, lower-case, a digit and a symbol.", style = MaterialTheme.typography.bodySmall)
            PasswordField("Current password", current) { current = it }
            PasswordField("New password", new) { new = it }
            PasswordField("Confirm new password", confirm) { confirm = it }
            ErrorText(error)
            if (done) Text("Password changed.", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
            Button(
                enabled = !busy && current.isNotEmpty() && new.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (new != confirm) { error = "The new passwords do not match."; return@Button }
                    busy = true; error = null; done = false
                    scope.launch {
                        ServiceLocator.auth.changePassword(current.toCharArray(), new)
                            .onSuccess { done = true; current = ""; new = ""; confirm = "" }
                            .onFailure { error = it.message }
                        busy = false
                    }
                }
            ) { Text(if (busy) "Saving…" else "Change password") }
        }
    }
}
