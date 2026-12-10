package com.hospice.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hospice.app.data.ServiceLocator
import com.hospice.app.security.AuditLogger
import com.hospice.app.security.SessionManager
import com.hospice.app.ui.appointments.AppointmentFormScreen
import com.hospice.app.ui.appointments.AppointmentListScreen
import com.hospice.app.ui.audit.AuditScreen
import com.hospice.app.ui.auth.ChangePasswordScreen
import com.hospice.app.ui.auth.LoginScreen
import com.hospice.app.ui.care_records.CareRecordsScreen
import com.hospice.app.ui.dashboard.DashboardScreen
import com.hospice.app.ui.patients.PatientExtras
import com.hospice.app.ui.patients.PatientFormScreen
import com.hospice.app.ui.patients.PatientListScreen
import com.hospice.app.ui.patients.PatientProfileScreen
import com.hospice.app.ui.staff.StaffFormScreen
import com.hospice.app.ui.staff.StaffListScreen
import com.hospice.app.ui.visits.VisitFormScreen
import com.hospice.app.ui.visits.VisitListScreen
import kotlinx.coroutines.delay

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val PATIENTS = "patients"
    const val MY_PATIENTS = "myPatients"
    const val CARE = "care/{id}"
    const val PATIENT = "patient/{id}"
    const val PATIENT_FORM = "patientForm/{id}"
    const val STAFF = "staff"
    const val STAFF_FORM = "staffForm"
    const val APPOINTMENTS = "appointments"
    const val APPOINTMENT_FORM = "appointmentForm/{id}"
    const val VISITS = "visits"
    const val VISIT_FORM = "visitForm"
    const val AUDIT = "audit"
    const val CHANGE_PASSWORD = "changePassword"

    fun patient(id: Long) = "patient/$id"
    fun care(id: Long) = "care/$id"
    fun patientForm(id: Long) = "patientForm/$id"
    fun appointmentForm(id: Long) = "appointmentForm/$id"
}

private fun NavBackStackEntry.longArg(name: String): Long = arguments?.getLong(name) ?: 0L
private val idArg = listOf(navArgument("id") { type = NavType.LongType })

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val session by SessionManager.session.collectAsState()

    // Any route other than login needs a live session: expiry or logout sends the user back to login.
    LaunchedEffect(session) {
        if (session == null && nav.currentDestination?.route != Routes.LOGIN) {
            nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
        }
    }
    // Idle-timeout check even when the user is not touching the screen.
    LaunchedEffect(Unit) {
        while (true) { delay(15_000); SessionManager.validate() }
    }

    val back: () -> Unit = { nav.popBackStack() }

    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(ServiceLocator.auth) {
                nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        }
        composable(Routes.DASHBOARD) {
            session?.let { s ->
                DashboardScreen(s, onNavigate = { nav.navigate(it) }, onLogout = { AuditLogger.log("LOGOUT"); SessionManager.end() })
            }
        }
        composable(Routes.PATIENTS) {
            session?.let { s ->
                PatientListScreen(s, onBack = back, onOpen = { nav.navigate(Routes.patient(it)) }, onAdd = { nav.navigate(Routes.patientForm(0)) })
            }
        }
        composable(Routes.PATIENT, arguments = idArg) { entry ->
            val id = entry.longArg("id")
            session?.let { s ->
                PatientProfileScreen(s, id, onBack = back, onEdit = { nav.navigate(Routes.patientForm(id)) }) {
                    PatientExtras(s, id, onOpenCare = { nav.navigate(Routes.care(id)) })
                }
            }
        }
        composable(Routes.MY_PATIENTS) {
            session?.let { s ->
                PatientListScreen(s, onBack = back, onOpen = { nav.navigate(Routes.patient(it)) }, onAdd = {}, assignedOnly = true)
            }
        }
        composable(Routes.CARE, arguments = idArg) { entry ->
            session?.let { s -> CareRecordsScreen(s, entry.longArg("id"), onBack = back) }
        }
        composable(Routes.PATIENT_FORM, arguments = idArg) { entry ->
            PatientFormScreen(entry.longArg("id"), onDone = back, onBack = back)
        }
        composable(Routes.STAFF) { StaffListScreen(onBack = back, onAdd = { nav.navigate(Routes.STAFF_FORM) }) }
        composable(Routes.STAFF_FORM) { StaffFormScreen(onDone = back, onBack = back) }
        composable(Routes.APPOINTMENTS) {
            session?.let { s ->
                AppointmentListScreen(s, onBack = back, onAdd = { nav.navigate(Routes.appointmentForm(0)) }, onEdit = { nav.navigate(Routes.appointmentForm(it)) })
            }
        }
        composable(Routes.APPOINTMENT_FORM, arguments = idArg) { entry ->
            AppointmentFormScreen(entry.longArg("id"), onDone = back, onBack = back)
        }
        composable(Routes.VISITS) {
            session?.let { s -> VisitListScreen(s, onBack = back, onAdd = { nav.navigate(Routes.VISIT_FORM) }) }
        }
        composable(Routes.VISIT_FORM) { VisitFormScreen(onDone = back, onBack = back) }
        composable(Routes.AUDIT) { AuditScreen(onBack = back) }
        composable(Routes.CHANGE_PASSWORD) { ChangePasswordScreen(onBack = back) }
    }
}
