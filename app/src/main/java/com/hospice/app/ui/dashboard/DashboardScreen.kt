package com.hospice.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hospice.app.navigation.Routes
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import com.hospice.app.security.Session

private data class Module(
    val title: String, val subtitle: String, val route: String, val permission: Permission?, val icon: ImageVector
)

/** Dashboard tiles are shown only if the signed-in role holds the matching permission. */
@Composable
fun DashboardScreen(session: Session, onNavigate: (String) -> Unit, onLogout: () -> Unit) {
    val modules = listOf(
        Module("Patients", "Register, search and view patients", Routes.PATIENTS, Permission.VIEW_PATIENT_DEMOGRAPHICS, Icons.Filled.People),
        Module("My patients", "Patients on my care list", Routes.MY_PATIENTS, Permission.VIEW_CLINICAL_RECORDS, Icons.Filled.MedicalServices),
        Module("Appointments", "Schedule and view appointments", Routes.APPOINTMENTS, Permission.VIEW_APPOINTMENTS, Icons.Filled.Event),
        Module("Visits", "Record and review patient visits", Routes.VISITS, Permission.VIEW_VISITS, Icons.Filled.Groups),
        Module("Staff", "Manage staff and accounts", Routes.STAFF, Permission.MANAGE_STAFF, Icons.Filled.ManageAccounts),
        Module("Audit log", "Review security-relevant activity", Routes.AUDIT, Permission.VIEW_AUDIT_LOG, Icons.Filled.Security),
        Module("Change password", "Update your sign-in password", Routes.CHANGE_PASSWORD, null, Icons.Filled.Lock)
    ).filter { it.permission == null || Rbac.can(session.role, it.permission) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Header band
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text("Secure Hospice", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                "${session.username} · ${session.role.label}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("What would you like to do?", style = MaterialTheme.typography.titleMedium)
            modules.forEach { m ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(m.route) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Icon(m.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                            Text(m.title, style = MaterialTheme.typography.titleMedium)
                            Text(m.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
            if (!Rbac.can(session.role, Permission.VIEW_PATIENT_DEMOGRAPHICS)) {
                Text(
                    "Your role (least privilege) has no access to patient or clinical data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Log out")
            }
        }
    }
}
