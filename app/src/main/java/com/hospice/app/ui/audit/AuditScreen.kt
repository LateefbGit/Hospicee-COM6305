package com.hospice.app.ui.audit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hospice.app.data.ServiceLocator
import com.hospice.app.ui.common.AppScaffold
import com.hospice.app.ui.common.EmptyState
import com.hospice.app.ui.common.LoadingState
import com.hospice.app.util.TimeUtil

@Composable
fun AuditScreen(onBack: () -> Unit) {
    val entries by remember { ServiceLocator.audit.recent() }.collectAsState(initial = null)
    AppScaffold(title = "Audit log", onBack = onBack) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            val list = entries
            when {
                list == null -> LoadingState()
                list.isEmpty() -> EmptyState("No audit entries yet.")
                else -> LazyColumn {
                    items(list, key = { it.id }) { e ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Text(e.action, style = MaterialTheme.typography.titleSmall)
                                Text("${TimeUtil.prettyWithTime(e.timestampMillis)} | ${e.actor} | ${e.outcome}", style = MaterialTheme.typography.bodySmall)
                                if (e.targetType != null) {
                                    Text("Target: ${e.targetType}${e.targetId?.let { " #$it" } ?: ""}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
