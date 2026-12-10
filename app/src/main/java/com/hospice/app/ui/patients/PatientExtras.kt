package com.hospice.app.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hospice.app.data.ServiceLocator
import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.entities.RoleName
import com.hospice.app.data.entities.VisitStatus
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import com.hospice.app.security.Session
import com.hospice.app.ui.common.ChoiceField
import com.hospice.app.ui.common.ErrorText
import com.hospice.app.util.TimeUtil
import kotlinx.coroutines.launch

/** Care team, appointment history, visit history and the entry point to clinical records. */
@Composable
fun PatientExtras(session: Session, patientId: Long, onOpenCare: () -> Unit) {
    val role = session.role
    Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
        if (Rbac.can(role, Permission.VIEW_CLINICAL_RECORDS)) {
            Button(onClick = onOpenCare, modifier = Modifier.fillMaxWidth()) { Text("Open care records") }
            Spacer(Modifier.height(8.dp))
        }
        CareTeamSection(session, patientId)
        if (Rbac.can(role, Permission.VIEW_APPOINTMENTS)) AppointmentHistory(patientId)
        if (Rbac.can(role, Permission.VIEW_VISITS)) VisitHistory(patientId)
    }
}

@Composable
private fun CareTeamSection(session: Session, patientId: Long) {
    val team by remember(patientId) { ServiceLocator.clinical.careTeam(patientId) }.collectAsState(initial = emptyList())
    val canAssign = Rbac.can(session.role, Permission.ASSIGN_CARE_TEAM)
    val scope = rememberCoroutineScope()
    var candidates by remember { mutableStateOf<List<StaffRow>>(emptyList()) }
    var chosen by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(canAssign) {
        if (canAssign) candidates = runCatching { ServiceLocator.clinical.assignableStaff() }.getOrDefault(emptyList())
    }
    fun label(s: StaffRow) = "${s.fullName} (${RoleName.valueOf(s.role).label})"

    Text("Care team", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
    if (team.isEmpty()) Text("No staff assigned.", style = MaterialTheme.typography.bodySmall)
    team.forEach { s ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label(s))
            if (canAssign) {
                OutlinedButton(onClick = {
                    scope.launch { ServiceLocator.clinical.unassign(patientId, s.staffId).onFailure { error = it.message } }
                }) { Text("Remove") }
            }
        }
    }
    if (canAssign) {
        ChoiceField("Add to care team", candidates.map(::label), chosen) { chosen = it }
        ErrorText(error)
        OutlinedButton(onClick = {
            val staff = candidates.firstOrNull { label(it) == chosen }
            if (staff == null) { error = "Select a staff member."; return@OutlinedButton }
            scope.launch {
                ServiceLocator.clinical.assign(patientId, staff.staffId).onSuccess { chosen = ""; error = null }.onFailure { error = it.message }
            }
        }) { Text("Assign") }
    }
}

@Composable
private fun AppointmentHistory(patientId: Long) {
    val rows by remember(patientId) { ServiceLocator.appointments.forPatient(patientId) }.collectAsState(initial = emptyList())
    Text("Appointment history", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    if (rows.isEmpty()) Text("No appointments.", style = MaterialTheme.typography.bodySmall)
    rows.forEach { a ->
        val cancelled = a.statusId == com.hospice.app.data.entities.AppointmentStatus.CANCELLED.id
        Text(
            "${TimeUtil.prettyWithTime(a.startMillis)} - ${a.clinicianName}: ${a.purpose}" + if (cancelled) " (cancelled)" else "",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun VisitHistory(patientId: Long) {
    val rows by remember(patientId) { ServiceLocator.visits.forPatient(patientId) }.collectAsState(initial = emptyList())
    Text("Visit history", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    if (rows.isEmpty()) Text("No visits.", style = MaterialTheme.typography.bodySmall)
    rows.forEach { v ->
        Text(
            "${TimeUtil.prettyWithTime(v.visitDateMillis)} - ${VisitStatus.valueOf(v.status).label} (${v.staffNames ?: "no staff"})",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}
