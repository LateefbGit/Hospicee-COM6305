package com.hospice.app.ui.appointments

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hospice.app.data.ServiceLocator
import com.hospice.app.data.dao.AppointmentRow
import com.hospice.app.data.dao.StaffRow
import com.hospice.app.data.entities.AppointmentEntity
import com.hospice.app.data.entities.PatientEntity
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
fun AppointmentListScreen(session: Session, onBack: () -> Unit, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    val rows by remember { ServiceLocator.appointments.upcoming() }.collectAsState(initial = null)
    val canManage = Rbac.can(session.role, Permission.MANAGE_APPOINTMENTS)
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold(
        title = "Upcoming appointments", onBack = onBack,
        fab = {
            if (canManage) FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Schedule appointment") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            ErrorText(error)
            val list = rows
            when {
                list == null -> LoadingState()
                list.isEmpty() -> EmptyState("No upcoming appointments.")
                else -> {
                    // Calendar-style view: appointments grouped by day.
                    val byDay = list.groupBy { TimeUtil.pretty(it.startMillis) }
                    LazyColumn {
                        byDay.forEach { (day, dayRows) ->
                            item(key = "day-$day") {
                                Text(day, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                            }
                            items(dayRows, key = { it.id }) { a ->
                                AppointmentCard(a, canManage, onEdit = { onEdit(a.id) }, onCancel = {
                                    scope.launch { ServiceLocator.appointments.cancel(a.id).onFailure { error = it.message } }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppointmentCard(a: AppointmentRow, canManage: Boolean, onEdit: () -> Unit, onCancel: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("${TimeUtil.timeOf(a.startMillis)} - ${TimeUtil.timeOf(a.endMillis)}", style = MaterialTheme.typography.titleSmall)
            Text("${a.patientName} (${a.patientNumber})", style = MaterialTheme.typography.bodyLarge)
            Text("With ${a.clinicianName}", style = MaterialTheme.typography.bodySmall)
            Text(a.purpose, style = MaterialTheme.typography.bodySmall)
            if (canManage) {
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit) { Text("Edit") }
                    OutlinedButton(onClick = onCancel) { Text("Cancel appointment") }
                }
            }
        }
    }
}

private val DURATIONS = listOf("15", "30", "45", "60", "90", "120")

@Composable
fun AppointmentFormScreen(appointmentId: Long, onDone: () -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var patients by remember { mutableStateOf<List<PatientEntity>>(emptyList()) }
    var clinicians by remember { mutableStateOf<List<StaffRow>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var existing by remember { mutableStateOf<AppointmentEntity?>(null) }

    var patientLabel by remember { mutableStateOf("") }
    var clinicianLabel by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var time by remember { mutableStateOf("10:00") }
    var duration by remember { mutableStateOf("30") }
    var purpose by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    fun patientLabelOf(p: PatientEntity) = "${p.patientNumber} - ${p.fullName}"
    fun clinicianLabelOf(s: StaffRow) = "${s.fullName} (${s.jobTitle})"

    LaunchedEffect(appointmentId) {
        runCatching {
            patients = ServiceLocator.patients.patients("").first()
            clinicians = ServiceLocator.appointments.clinicians()
            if (appointmentId != 0L) {
                ServiceLocator.appointments.get(appointmentId)?.let { a ->
                    existing = a
                    patients.firstOrNull { it.id == a.patientId }?.let { patientLabel = patientLabelOf(it) }
                    clinicians.firstOrNull { it.staffId == a.clinicianId }?.let { clinicianLabel = clinicianLabelOf(it) }
                    date = TimeUtil.dateOf(a.startMillis); time = TimeUtil.timeOf(a.startMillis)
                    duration = ((a.endMillis - a.startMillis) / 60_000).toString().let { if (it in DURATIONS) it else "30" }
                    purpose = a.purpose
                }
            }
        }
        loaded = true
    }

    AppScaffold(title = if (appointmentId == 0L) "Schedule appointment" else "Edit appointment", onBack = onBack) { pad ->
        if (!loaded) { LoadingState(); return@AppScaffold }
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            ChoiceField("Patient", patients.map(::patientLabelOf), patientLabel) { patientLabel = it }
            ChoiceField("Clinician", clinicians.map(::clinicianLabelOf), clinicianLabel) { clinicianLabel = it }
            FormField("Date (yyyy-MM-dd)", date, { date = it }, maxLength = 10)
            FormField("Start time (HH:mm)", time, { time = it }, maxLength = 5)
            ChoiceField("Duration (minutes)", DURATIONS, duration) { duration = it }
            FormField("Purpose of appointment", purpose, { purpose = it }, maxLength = 200)
            ErrorText(error)
            Button(
                enabled = !saving, modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val patient = patients.firstOrNull { patientLabelOf(it) == patientLabel }
                    val clinician = clinicians.firstOrNull { clinicianLabelOf(it) == clinicianLabel }
                    val problem = Validators.firstError(
                        if (patient == null) "Select a patient." else null,
                        if (clinician == null) "Select a clinician." else null,
                        Validators.date(date, "Date"), Validators.time(time, "Start time")
                    )
                    if (problem != null || patient == null || clinician == null) { error = problem; return@Button }
                    val start = TimeUtil.toMillis(date, time)
                    val entity = AppointmentEntity(
                        id = existing?.id ?: 0, patientId = patient.id, clinicianId = clinician.staffId,
                        startMillis = start, endMillis = start + duration.toLong() * 60_000, purpose = purpose.trim()
                    )
                    saving = true; error = null
                    scope.launch {
                        val result = if (existing == null) ServiceLocator.appointments.schedule(entity).map { }
                        else ServiceLocator.appointments.update(entity)
                        result.onSuccess { onDone() }.onFailure { error = it.message }
                        saving = false
                    }
                }
            ) { Text(if (saving) "Saving…" else "Save appointment") }
            Spacer(Modifier.height(24.dp))
        }
    }
}
