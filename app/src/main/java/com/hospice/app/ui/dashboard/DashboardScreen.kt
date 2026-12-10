package com.hospice.app.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hospice.app.navigation.Routes
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import com.hospice.app.security.Session

private data class Module(val title: String, val subtitle: String, val route: String, val permission: Permission?)

/** Dashboard tiles are shown only if the signed-in role holds the matching permission. */
@Composable
fun DashboardScreen(session: Session, onNavigate: (String) -> Unit, onLogout: () -> Unit) {
    val modules = listOf(
        Module("Patients", "Register, search and view patients", Routes.PATIENTS, Permission.VIEW_PATIENT_DEMOGRAPHICS),
        Module("My patients", "Patients on my care list", Routes.MY_PATIENTS, Permission.VIEW_CLINICAL_RECORDS),
        Module("Appointments", "Schedule and view upcoming appointments", Routes.APPOINTMENTS, Permission.VIEW_APPOINTMENTS),
        Module("Visits", "Record and review patient visits", Routes.VISITS, Permission.VIEW_VISITS),
        Module("Staff", "Manage staff and accounts", Routes.STAFF, Permission.MANAGE_STAFF),
        Module("Audit log", "Review security-relevant activity", Routes.AUDIT, Permission.VIEW_AUDIT_LOG),
        Module("Change password", "Update your sign-in password", Routes.CHANGE_PASSWORD, null)
    ).filter { it.permission == null || Rbac.can(session.role, it.permission) }

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
        Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
        Text("Signed in as ${session.username} (${session.role.label})")
        Spacer(Modifier.height(16.dp))
        modules.forEach { m ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onNavigate(m.route) }) {
                Column(Modifier.padding(16.dp)) {
                    Text(m.title, style = MaterialTheme.typography.titleMedium)
                    Text(m.subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
    }
}
