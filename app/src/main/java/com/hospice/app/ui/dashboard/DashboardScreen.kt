package com.hospice.app.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import com.hospice.app.security.Session

/** Dashboard tiles are shown only if the signed-in role holds the matching permission. */
@Composable
fun DashboardScreen(session: Session, onLogout: () -> Unit) {
    val modules = listOf(
        "Patients" to Permission.VIEW_PATIENT_DEMOGRAPHICS,
        "Staff" to Permission.MANAGE_STAFF,
        "Appointments" to Permission.MANAGE_APPOINTMENTS,
        "Visits" to Permission.MANAGE_VISITS,
        "Care records" to Permission.VIEW_CLINICAL_RECORDS
    ).filter { Rbac.can(session.role, it.second) }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
        Text("Signed in as ${session.username} (${session.role.label})")
        Spacer(Modifier.height(16.dp))
        modules.forEach { (name, _) ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text("Coming in a later release", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
    }
}
