package com.hospice.app.ui.patients

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hospice.app.data.ServiceLocator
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
import com.hospice.app.ui.common.LabelValue
import com.hospice.app.ui.common.LoadingState
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PatientListScreen(
    session: Session, onBack: () -> Unit, onOpen: (Long) -> Unit, onAdd: () -> Unit, assignedOnly: Boolean = false
) {
    var query by remember { mutableStateOf("") }
    val patients by remember(query, assignedOnly) {
        if (assignedOnly) {
            ServiceLocator.clinical.myPatients().map { list ->
                list.filter { query.isBlank() || it.fullName.contains(query.trim(), ignoreCase = true) || it.patientNumber.contains(query.trim(), ignoreCase = true) }
            }
        } else ServiceLocator.patients.patients(query)
    }.collectAsState(initial = null)

    AppScaffold(
        title = if (assignedOnly) "My patients" else "Patients",
        onBack = onBack,
        fab = {
            if (!assignedOnly && Rbac.can(session.role, Permission.REGISTER_PATIENT)) {
                FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Register patient") }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it.take(50) },
                label = { Text("Search by name or patient ID") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            val list = patients
            when {
                list == null -> LoadingState()
                list.isEmpty() -> EmptyState(if (query.isBlank()) "No patients registered yet." else "No patients match \"$query\".")
                else -> LazyColumn {
                    items(list, key = { it.id }) { p ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onOpen(p.id) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(p.fullName, style = MaterialTheme.typography.titleMedium)
                                Text("${p.patientNumber}  |  DOB ${p.dateOfBirth}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientFormScreen(patientId: Long, onDone: () -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var loaded by remember { mutableStateOf(patientId == 0L) }
    var original by remember { mutableStateOf<PatientEntity?>(null) }
    var number by remember { mutableStateOf("") }
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nokName by remember { mutableStateOf("") }
    var nokPhone by remember { mutableStateOf("") }
    var admitted by remember { mutableStateOf(LocalDate.now().toString()) }
    var team by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(patientId) {
        if (patientId != 0L) {
            ServiceLocator.patients.get(patientId)?.let { p ->
                original = p; number = p.patientNumber; first = p.firstName; last = p.surname; dob = p.dateOfBirth
                gender = p.gender; phone = p.phone; nokName = p.nextOfKinName; nokPhone = p.nextOfKinPhone
                admitted = p.admissionDate; team = p.careTeam
            }
            loaded = true
        }
    }

    AppScaffold(title = if (patientId == 0L) "Register patient" else "Edit patient", onBack = onBack) { pad ->
        if (!loaded) { LoadingState(); return@AppScaffold }
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            FormField("Patient ID (e.g. P-1006)", number, { number = it }, maxLength = 20)
            FormField("First name", first, { first = it }, maxLength = 50)
            FormField("Surname", last, { last = it }, maxLength = 50)
            FormField("Date of birth (yyyy-MM-dd)", dob, { dob = it }, maxLength = 10)
            ChoiceField("Gender", Validators.GENDERS, gender) { gender = it }
            FormField("Phone", phone, { phone = it }, keyboard = KeyboardType.Phone, maxLength = 16)
            FormField("Next of kin name", nokName, { nokName = it }, maxLength = 50)
            FormField("Next of kin phone", nokPhone, { nokPhone = it }, keyboard = KeyboardType.Phone, maxLength = 16)
            FormField("Referral/admission date (yyyy-MM-dd)", admitted, { admitted = it }, maxLength = 10)
            FormField("Assigned care team (e.g. Team A)", team, { team = it }, maxLength = 50)
            ErrorText(error)
            Button(
                enabled = !saving, modifier = Modifier.fillMaxWidth(),
                onClick = {
                    saving = true; error = null
                    val entity = PatientEntity(
                        id = original?.id ?: 0, patientNumber = number, firstName = first, surname = last,
                        dateOfBirth = dob, gender = gender, phone = phone, nextOfKinName = nokName,
                        nextOfKinPhone = nokPhone, admissionDate = admitted, careTeam = team,
                        createdAtMillis = original?.createdAtMillis ?: System.currentTimeMillis()
                    )
                    scope.launch {
                        val result = if (original == null) ServiceLocator.patients.register(entity).map { }
                        else ServiceLocator.patients.update(entity)
                        result.onSuccess { onDone() }.onFailure { error = it.message }
                        saving = false
                    }
                }
            ) { Text(if (saving) "Saving…" else "Save") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun PatientProfileScreen(session: Session, patientId: Long, onBack: () -> Unit, onEdit: () -> Unit, extra: @Composable () -> Unit = {}) {
    var patient by remember { mutableStateOf<PatientEntity?>(null) }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(patientId) {
        patient = runCatching { ServiceLocator.patients.get(patientId) }.getOrNull()
        loaded = true
    }
    AppScaffold(title = "Patient profile", onBack = onBack) { pad ->
        val p = patient
        when {
            !loaded -> LoadingState()
            p == null -> EmptyState("Patient not found or access denied.")
            else -> Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
                Text(p.fullName, style = MaterialTheme.typography.headlineSmall)
                LabelValue("Patient ID", p.patientNumber)
                LabelValue("Date of birth", p.dateOfBirth)
                LabelValue("Gender", p.gender)
                LabelValue("Phone", p.phone)
                LabelValue("Next of kin", "${p.nextOfKinName} (${p.nextOfKinPhone})")
                LabelValue("Referral/admission date", p.admissionDate)
                LabelValue("Assigned care team", p.careTeam)
                if (Rbac.can(session.role, Permission.REGISTER_PATIENT)) {
                    Button(onClick = onEdit, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Edit details") }
                }
                extra()
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
