package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CrmLeadEntity
import com.example.data.model.CrmProjectEntity
import com.example.ui.components.MetricPill
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NreSectionHeader
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBlack
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreDanger
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NreIndigo
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted
import java.util.UUID

@Composable
fun RunCrmScreen(
    leads: List<CrmLeadEntity>,
    projects: List<CrmProjectEntity>,
    onSaveLead: (CrmLeadEntity) -> Unit,
    onDeleteLead: (String) -> Unit,
    onSaveProject: (CrmProjectEntity) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("all") }

    var editingLead by remember { mutableStateOf<CrmLeadEntity?>(null) }
    var showLeadDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<CrmProjectEntity?>(null) }
    var showProjectDialog by remember { mutableStateOf(false) }

    val activeLeadCount = leads.count { it.status == "active" }
    val pipelineValue = leads.filter { it.status != "completed" }.sumOf { it.valueUsd }
    val activeProjectCount = projects.count { it.status == "active" }
    val completedCount = leads.count { it.status == "completed" } + projects.count { it.status == "completed" }

    val filteredLeads = remember(leads, searchQuery, statusFilter) {
        leads.filter { lead ->
            val okStatus = statusFilter == "all" || lead.status == statusFilter
            val okQuery = searchQuery.isBlank() ||
                lead.name.contains(searchQuery, ignoreCase = true) ||
                lead.business.contains(searchQuery, ignoreCase = true) ||
                lead.source.contains(searchQuery, ignoreCase = true)
            okStatus && okQuery
        }
    }

    val filteredProjects = remember(projects, searchQuery, statusFilter) {
        projects.filter { proj ->
            val okStatus = statusFilter == "all" || proj.status == statusFilter
            val okQuery = searchQuery.isBlank() ||
                proj.title.contains(searchQuery, ignoreCase = true) ||
                proj.client.contains(searchQuery, ignoreCase = true) ||
                proj.service.contains(searchQuery, ignoreCase = true)
            okStatus && okQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (activeTab == 0) {
                        editingLead = null
                        showLeadDialog = true
                    } else {
                        editingProject = null
                        showProjectDialog = true
                    }
                },
                containerColor = NreGold,
                contentColor = NreBlack,
                modifier = Modifier.testTag("crm_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = if (activeTab == 0) "Add Lead" else "Add Project")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NreSectionHeader(
                    eyebrow = "Run · Operations CRM",
                    title = "Leads & Delivery Pipeline",
                    subtitle = "Track client deals, service delivery progress, and pipeline value."
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill("Active Leads", "$activeLeadCount", NreCyan, Modifier.weight(1f))
                    MetricPill("Pipeline", "$$pipelineValue", NreGoldSoft, Modifier.weight(1f))
                    MetricPill("Projects", "$activeProjectCount", NreIndigo, Modifier.weight(1f))
                    MetricPill("Done", "$completedCount", NreSuccess, Modifier.weight(1f))
                }
            }

            item {
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = NrePanel,
                    contentColor = NreGoldSoft
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Leads (${leads.size})") },
                        modifier = Modifier.testTag("crm_tab_leads")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("Projects (${projects.size})") },
                        modifier = Modifier.testTag("crm_tab_projects")
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NreTextMuted) },
                    label = { Text(if (activeTab == 0) "Search leads or source" else "Search projects or client") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crm_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all", "active", "pending", "completed", "paused").forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }

            if (activeTab == 0) {
                if (filteredLeads.isEmpty()) {
                    item {
                        NrePanelCard {
                            Text("No leads match this filter.", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            Text("Tap + to capture a new client lead.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                        }
                    }
                } else {
                    items(filteredLeads, key = { it.id }) { lead ->
                        NrePanelCard(accentBorder = NreBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lead.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("${lead.business} · ${lead.source}", style = MaterialTheme.typography.bodySmall, color = NreGoldSoft)
                                }
                                NreStatusBadge(label = lead.status)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$${lead.valueUsd} est. · ${lead.email.ifBlank { lead.phone }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NreCyan
                                )
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingLead = lead
                                            showLeadDialog = true
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit ${lead.name}", tint = NreGoldSoft)
                                    }
                                    IconButton(
                                        onClick = { onDeleteLead(lead.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete ${lead.name}", tint = NreDanger)
                                    }
                                }
                            }
                            if (lead.notes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(lead.notes, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                            }
                        }
                    }
                }
            } else {
                if (filteredProjects.isEmpty()) {
                    item {
                        NrePanelCard {
                            Text("No projects match this filter.", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            Text("Tap + to create a delivery project.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                        }
                    }
                } else {
                    items(filteredProjects, key = { it.id }) { proj ->
                        NrePanelCard(accentBorder = NreBorderGold.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${proj.client} · ${proj.service} · Due ${proj.dueDate}", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                                }
                                NreStatusBadge(label = proj.status)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Priority: ${proj.priority.uppercase()}", style = MaterialTheme.typography.labelSmall, color = NreGold)
                                Text("${proj.progress}%", style = MaterialTheme.typography.labelLarge, color = NreCyan, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (proj.progress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = NreCyan,
                                trackColor = NrePanelSoft
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = {
                                        editingProject = proj
                                        showProjectDialog = true
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit ${proj.title}", tint = NreGoldSoft)
                                }
                                IconButton(
                                    onClick = { onDeleteProject(proj.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete ${proj.title}", tint = NreDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLeadDialog) {
        LeadEditDialog(
            initial = editingLead,
            onDismiss = { showLeadDialog = false },
            onSave = {
                onSaveLead(it)
                showLeadDialog = false
            }
        )
    }

    if (showProjectDialog) {
        ProjectEditDialog(
            initial = editingProject,
            onDismiss = { showProjectDialog = false },
            onSave = {
                onSaveProject(it)
                showProjectDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeadEditDialog(
    initial: CrmLeadEntity?,
    onDismiss: () -> Unit,
    onSave: (CrmLeadEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var business by remember { mutableStateOf(initial?.business ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var valueText by remember { mutableStateOf(initial?.valueUsd?.toString() ?: "500") }
    var source by remember { mutableStateOf(initial?.source ?: "Direct") }
    var status by remember { mutableStateOf(initial?.status ?: "active") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NrePanel,
        title = { Text(if (initial == null) "New Lead" else "Edit Lead", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Contact Name") }, singleLine = true)
                OutlinedTextField(value = business, onValueChange = { business = it }, label = { Text("Business Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = valueText, onValueChange = { valueText = it.filter(Char::isDigit) }, label = { Text("Value ($)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("active", "pending", "completed", "paused").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, maxLines = 3)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && business.isNotBlank(),
                onClick = {
                    onSave(
                        CrmLeadEntity(
                            id = initial?.id ?: "lead-${UUID.randomUUID().toString().take(6)}",
                            name = name.trim(),
                            business = business.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            status = status,
                            valueUsd = valueText.toIntOrNull() ?: 0,
                            source = source.trim().ifBlank { "Direct" },
                            notes = notes.trim()
                        )
                    )
                }
            ) {
                Text("Save", color = NreGoldSoft)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = NreTextMuted) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectEditDialog(
    initial: CrmProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (CrmProjectEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var client by remember { mutableStateOf(initial?.client ?: "") }
    var service by remember { mutableStateOf(initial?.service ?: "Launch") }
    var dueDate by remember { mutableStateOf(initial?.dueDate ?: "2026-06-15") }
    var status by remember { mutableStateOf(initial?.status ?: "active") }
    var priority by remember { mutableStateOf(initial?.priority ?: "medium") }
    var progress by remember { mutableStateOf((initial?.progress ?: 20).toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NrePanel,
        title = { Text(if (initial == null) "New Project" else "Edit Project", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, singleLine = true)
                OutlinedTextField(value = client, onValueChange = { client = it }, label = { Text("Client") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text("Service") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("active", "pending", "completed", "paused").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("high", "medium", "low").forEach { pr ->
                        FilterChip(selected = priority == pr, onClick = { priority = pr }, label = { Text("Pri: $pr") })
                    }
                }
                Text("Progress: ${progress.toInt()}%", style = MaterialTheme.typography.labelMedium, color = NreCyan)
                Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && client.isNotBlank(),
                onClick = {
                    onSave(
                        CrmProjectEntity(
                            id = initial?.id ?: "proj-${UUID.randomUUID().toString().take(6)}",
                            title = title.trim(),
                            client = client.trim(),
                            status = status,
                            priority = priority,
                            dueDate = dueDate.trim().ifBlank { "2026-06-15" },
                            progress = progress.toInt().coerceIn(0, 100),
                            service = service.trim().ifBlank { "Launch" }
                        )
                    )
                }
            ) {
                Text("Save", color = NreGoldSoft)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = NreTextMuted) }
        }
    )
}
