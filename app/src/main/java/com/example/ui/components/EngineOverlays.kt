package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.NotificationEntity
import com.example.data.model.UserRole
import com.example.ui.NreRoutes
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreDanger
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationEntity>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NrePanel
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge, color = Color.White)
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = NreGoldSoft)
                }
            }
            if (notifications.isEmpty()) {
                Text("All caught up.", style = MaterialTheme.typography.bodyMedium, color = NreTextMuted)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(300.dp)
                ) {
                    items(notifications, key = { it.id }) { n ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (n.read) NrePanelSoft else NreCyan.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, if (n.read) NreBorder else NreCyan.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMarkRead(n.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    if (!n.read) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(NreCyan)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun RoleSwitcherDialog(
    role: UserRole,
    userDisplayName: String,
    userEmail: String,
    onSelectRole: (UserRole) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NrePanel,
        title = { Text("Workspace & Account", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NrePanelSoft,
                    border = BorderStroke(1.dp, NreBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = userDisplayName.ifBlank { "Signed-in Founder" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = NreCyan
                            )
                        }
                    }
                }
                UserRole.entries.forEach { itemRole ->
                    val selected = role == itemRole
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NreGold.copy(alpha = 0.16f) else NrePanelSoft,
                        border = BorderStroke(1.dp, if (selected) NreBorderGold else NreBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRole(itemRole) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(itemRole.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                when (itemRole) {
                                    UserRole.CLIENT -> "Founder view: Launch Road, Fixer, Builder, CRM & Requests"
                                    UserRole.ADMIN -> "Operator view: Approve reviews, verify manual orders, reply tickets"
                                    UserRole.SUPER_ADMIN -> "Full engine control & command queues"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = NreTextMuted
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                modifier = Modifier.testTag("sign_out_btn")
            ) {
                Text("Sign Out", color = NreDanger)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = NreGoldSoft) }
        }
    )
}

@Composable
fun CommandPaletteDialog(
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val targets = remember {
        listOf(
            "Command Overview" to NreRoutes.COMMAND,
            "Launch Road (7 Steps)" to NreRoutes.LAUNCH_ROAD,
            "Business Fixer (AI Diagnosis)" to NreRoutes.aiStudio(0),
            "Business Blueprint Builder" to NreRoutes.aiStudio(1),
            "AI Chat Studio (7 Modes)" to NreRoutes.aiStudio(2),
            "52 AI Modules Library" to NreRoutes.MODULES,
            "Run · Leads & Projects CRM" to NreRoutes.RUN_CRM,
            "Service Marketplace" to NreRoutes.MARKETPLACE,
            "Service Requests" to NreRoutes.requests(),
            "Manual Payment Checkout" to NreRoutes.payment(),
            "Support Center" to NreRoutes.SUPPORT,
            "Asset Vault" to NreRoutes.ASSETS,
            "Pricing Tiers" to NreRoutes.PRICING,
            "Admin Command Center" to NreRoutes.ADMIN
        )
    }
    val filtered = remember(query) {
        val routeMatches = targets.filter { query.isBlank() || it.first.contains(query, ignoreCase = true) }
        val modMatches = if (query.isBlank()) emptyList() else {
            CatalogData.moduleCatalog
                .filter { it.name.contains(query, ignoreCase = true) }
                .take(5)
                .map { "Module: ${it.name}" to NreRoutes.MODULES }
        }
        routeMatches + modMatches
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NrePanel,
        title = { Text("Engine Command Palette", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Jump to workspace or module...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered) { (label, dest) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NrePanelSoft,
                            border = BorderStroke(1.dp, NreBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onNavigate(dest)
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = NreGoldSoft) }
        }
    )
}
