package com.hospice.app.ui.care_records

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.hospice.app.security.ObservationTypes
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
import kotlinx.coroutines.launch

private enum class Section(val label: String) { RECORDS("Care notes"), SYMPTOMS("Symptoms"), OBSERVATIONS("Observations"), PLAN("Care plan") }

@Composable
fun CareRecordsScreen(session: Session, patientId: Long, onBack: () -> Unit) {
    var access by remember { mutableStateOf<Result<Unit>?>(null) }
    var patientName by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(Section.RECORDS) }

    LaunchedEffect(patientId) {
        access = ServiceLocator.clinical.checkAccess(patientId)
        patientName = runCatching { ServiceLocator.patients.get(patientId)?.let { "${it.fullName} (${it.patientNumber})" } }.getOrNull().orEmpty()
    }

    AppScaffold(title = "Care records", onBack = onBack) { pad ->
        val a = access
        when {
            a == null -> LoadingState()
            a.isFailure -> EmptyState("Access denied. ${a.exceptionOrNull()?.message.orEmpty()}")
            else -> Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize()) {
                Text(patientName, style = MaterialTheme.typography.titleMedium)
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Section.entries.forEach { s ->
                        if (s == section) Button(onClick = { section = s }) { Text(s.label) }
                        else OutlinedButton(onClick = { section = s }) { Text(s.label) }
                    }
                }
                when (section) {
                    Section.RECORDS -> RecordsSection(session, patientId)
                    Section.SYMPTOMS -> SymptomsSection(session, patientId)
                    Section.OBSERVATIONS -> ObservationsSection(session, patientId)
                    Section.PLAN -> PlanSection(session, patientId)
                }
            }
        }
    }
}

@Composable
private fun RecordsSection(session: Session, patientId: Long) {
    val records by remember(patientId) { ServiceLocator.clinical.careRecords(patientId) }.collectAsState(initial = null)
    val canWrite = Rbac.can(session.role, Permission.WRITE_CLINICAL_RECORDS)
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf(Validators.RECORD_TYPES.first()) }
    var content by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var search by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("All") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (canWrite) {
            Text(if (editingId == null) "Add care note" else "Edit care note", style = MaterialTheme.typography.titleSmall)
            if (editingId == null) ChoiceField("Type", Validators.RECORD_TYPES, type) { type = it }
            FormField("Note", content, { content = it }, maxLength = 2000, singleLine = false)
            ErrorText(error)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        val id = editingId
                        val r = if (id == null) ServiceLocator.clinical.addCareRecord(patientId, type, content).map { }
                        else ServiceLocator.clinical.updateCareRecord(id, content)
                        r.onSuccess { content = ""; editingId = null; error = null }.onFailure { error = it.message }
                    }
                }) { Text(if (editingId == null) "Save note" else "Save changes") }
                if (editingId != null) OutlinedButton(onClick = { editingId = null; content = "" }) { Text("Cancel edit") }
            }
            Spacer(Modifier.height(8.dp))
        }
        Text("Search and filter", style = MaterialTheme.typography.titleSmall)
        FormField("Search notes", search, { search = it }, maxLength = 50)
        ChoiceField("Filter by type", listOf("All") + Validators.RECORD_TYPES, filterType) { filterType = it }

        val list = records
        when {
            list == null -> LoadingState()
            else -> {
                val shown = list.filter {
                    (filterType == "All" || it.type == filterType) &&
                        (search.isBlank() || it.content.contains(search.trim(), ignoreCase = true))
                }
                if (shown.isEmpty()) Text("No care notes to show.", modifier = Modifier.padding(vertical = 16.dp))
                shown.forEach { r ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("${r.type} - ${TimeUtil.prettyWithTime(r.createdAt)}", style = MaterialTheme.typography.titleSmall)
                            Text("By ${r.author}" + if (r.updatedAt > r.createdAt) " (updated ${TimeUtil.prettyWithTime(r.updatedAt)})" else "", style = MaterialTheme.typography.bodySmall)
                            Text(r.content, modifier = Modifier.padding(top = 4.dp))
                            if (canWrite) {
                                OutlinedButton(onClick = { editingId = r.id; content = r.content }, modifier = Modifier.padding(top = 8.dp)) { Text("Edit") }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SymptomsSection(session: Session, patientId: Long) {
    val items by remember(patientId) { ServiceLocator.clinical.symptoms(patientId) }.collectAsState(initial = null)
    val canRecord = Rbac.can(session.role, Permission.RECORD_OBSERVATIONS)
    val scope = rememberCoroutineScope()
    var description by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("3") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (canRecord) {
            Text("Record symptom", style = MaterialTheme.typography.titleSmall)
            FormField("Description", description, { description = it }, maxLength = 500, singleLine = false)
            ChoiceField("Severity (1 mild - 5 severe)", listOf("1", "2", "3", "4", "5"), severity) { severity = it }
            ErrorText(error)
            Button(onClick = {
                scope.launch {
                    ServiceLocator.clinical.addSymptom(patientId, description, severity.toInt())
                        .onSuccess { description = ""; error = null }.onFailure { error = it.message }
                }
            }) { Text("Save symptom") }
        }
        val list = items
        when {
            list == null -> LoadingState()
            list.isEmpty() -> Text("No symptoms recorded.", modifier = Modifier.padding(vertical = 16.dp))
            else -> list.forEach { s ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Severity ${s.severity}/5 - ${TimeUtil.prettyWithTime(s.recordedAt)}", style = MaterialTheme.typography.titleSmall)
                        Text(s.description)
                        Text("Recorded by ${s.author}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ObservationsSection(session: Session, patientId: Long) {
    val items by remember(patientId) { ServiceLocator.clinical.observations(patientId) }.collectAsState(initial = null)
    val canRecord = Rbac.can(session.role, Permission.RECORD_OBSERVATIONS)
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf(ObservationTypes.ALL.first()) }
    var value by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (canRecord) {
            Text("Record observation", style = MaterialTheme.typography.titleSmall)
            ChoiceField("Type", ObservationTypes.ALL, type) { type = it }
            FormField("Value", value, { value = it }, maxLength = 10)
            ErrorText(error)
            Button(onClick = {
                scope.launch {
                    ServiceLocator.clinical.addObservation(patientId, type, value)
                        .onSuccess { value = ""; error = null }.onFailure { error = it.message }
                }
            }) { Text("Save observation") }
        }
        val list = items
        when {
            list == null -> LoadingState()
            list.isEmpty() -> Text("No observations recorded.", modifier = Modifier.padding(vertical = 16.dp))
            else -> list.forEach { o ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${o.type}: ${o.value}", style = MaterialTheme.typography.titleSmall)
                        Text("${TimeUtil.prettyWithTime(o.recordedAt)} - ${o.author}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PlanSection(session: Session, patientId: Long) {
    val plans by remember(patientId) { ServiceLocator.clinical.carePlans(patientId) }.collectAsState(initial = null)
    val canWrite = Rbac.can(session.role, Permission.WRITE_CLINICAL_RECORDS)
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val list = plans
        if (list == null) { LoadingState(); return@Column }
        val current = list.firstOrNull()
        Text("Current care plan", style = MaterialTheme.typography.titleSmall)
        Text(if (current == null) "No care plan has been written yet." else "Version ${current.version} - ${TimeUtil.prettyWithTime(current.updatedAt)} by ${current.author}", style = MaterialTheme.typography.bodySmall)
        if (current != null) Text(current.plan, modifier = Modifier.padding(vertical = 8.dp))
        if (canWrite) {
            FormField("New care plan version", draft, { draft = it }, maxLength = 4000, singleLine = false)
            ErrorText(error)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        ServiceLocator.clinical.updateCarePlan(patientId, draft)
                            .onSuccess { draft = ""; error = null }.onFailure { error = it.message }
                    }
                }) { Text("Save as new version") }
                if (current != null) OutlinedButton(onClick = { draft = current.plan }) { Text("Start from current") }
            }
        }
        if (list.size > 1) {
            Text("Previous versions", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
            list.drop(1).forEach { p ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Version ${p.version} - ${TimeUtil.prettyWithTime(p.updatedAt)} by ${p.author}", style = MaterialTheme.typography.titleSmall)
                        Text(p.plan)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
