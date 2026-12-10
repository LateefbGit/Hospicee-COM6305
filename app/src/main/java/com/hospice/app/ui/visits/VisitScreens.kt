package com.hospice.app.ui.visits

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.hospice.app.data.entities.PatientEntity
import com.hospice.app.data.entities.VisitStatus
import com.hospice.app.security.Permission
import com.hospice.app.security.Rbac
import com.hospice.app.security.Session
import com.hospice.app.security.Validators
import com.hospice.app.ui.common.AppScaffold
import com.hospice.app.ui.common.ChoiceField
import com.hospice.app.ui.common.EmptyState
import com.hospice.app.ui.common.ErrorText
import com.hospice.app.ui.common.FormField
import com.hospice.app.ui.common.LoadingState
import com.hospice.app.util.TimeUtil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun VisitListScreen(session: Session, onBack: () -> Unit, onAdd: () -> Unit) {
    val rows by remember { ServiceLocator.visits.visits() }.collectAsState(initial = null)
    val canManage = Rbac.can(session.role, Permission.MANAGE_VISITS)
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold(
        title = "Visits", onBack = onBack,
        fab = { if (canManage) FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Record visit") } }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            ErrorText(error)
            val list = rows
            when {
                list == null -> LoadingState()
                list.isEmpty() -> EmptyState("No visits recorded yet.")
                else -> LazyColumn {
                    items(list, key = { it.id }) { v ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(TimeUtil.prettyWithTime(v.visitDateMillis), style = MaterialTheme.typography.titleSmall)
                                Text("${v.patientName} (${v.patientNumber})", style = MaterialTheme.typography.bodyLarge)
                                Text("Staff: ${v.staffNames ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${VisitStatus.valueOf(v.status).label}", style = MaterialTheme.typography.bodySmall)
                                if (canManage && v.status == VisitStatus.PLANNED.name) {
                                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            scope.launch { ServiceLocator.visits.setStatus(v.id, VisitStatus.COMPLETED).onFailure { error = it.message } }
                                        }) { Text("Mark completed") }
                                        OutlinedButton(onClick = {
                                            scope.launch { ServiceLocator.visits.setStatus(v.id, VisitStatus.MISSED).onFailure { error = it.message } }
                                        }) { Text("Mark missed") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisitFormScreen(onDone: () -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var patients by remember { mutableStateOf<List<PatientEntity>>(emptyList()) }
    var staff by remember { mutableStateOf<List<StaffRow>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var patientLabel by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var time by remember { mutableStateOf("09:00") }
    var status by remember { mutableStateOf(VisitStatus.PLANNED.label) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    fun patientLabelOf(p: PatientEntity) = "${p.patientNumber} - ${p.fullName}"

    LaunchedEffect(Unit) {
        runCatching {
            patients = ServiceLocator.patients.patients("").first()
            staff = ServiceLocator.visits.assignableStaff()
        }
        loaded = true
    }

    AppScaffold(title = "Record visit", onBack = onBack) { pad ->
        if (!loaded) { LoadingState(); return@AppScaffold }
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            ChoiceField("Patient", patients.map(::patientLabelOf), patientLabel) { patientLabel = it }
            FormField("Visit date (yyyy-MM-dd)", date, { date = it }, maxLength = 10)
            FormField("Visit time (HH:mm)", time, { time = it }, maxLength = 5)
            ChoiceField("Status", VisitStatus.entries.map { it.label }, status) { status = it }
            Text("Assigned staff", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            staff.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = s.staffId in selected,
                        onCheckedChange = { on -> selected = if (on) selected + s.staffId else selected - s.staffId }
                    )
                    Text("${s.fullName} (${s.jobTitle})")
                }
            }
            ErrorText(error)
            Button(
                enabled = !saving, modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val patient = patients.firstOrNull { patientLabelOf(it) == patientLabel }
                    val problem = Validators.firstError(
                        if (patient == null) "Select a patient." else null,
                        Validators.date(date, "Visit date"), Validators.time(time, "Visit time")
                    )
                    if (problem != null || patient == null) { error = problem; return@Button }
                    val visitStatus = VisitStatus.entries.first { it.label == status }
                    saving = true; error = null
                    scope.launch {
                        ServiceLocator.visits.record(patient.id, TimeUtil.toMillis(date, time), visitStatus, selected.toList())
                            .onSuccess { onDone() }.onFailure { error = it.message }
                        saving = false
                    }
                }
            ) { Text(if (saving) "Saving…" else "Save visit") }
            Spacer(Modifier.height(24.dp))
        }
    }
}
