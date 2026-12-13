package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CrmProjectEntity
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.ServiceOrderEntity
import com.example.data.model.SupportThreadEntity
import com.example.data.model.UserRole
import com.example.ui.components.MetricPill
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreSectionHeader
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCrimson
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreDanger
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NreIndigo
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreWarning

@Composable
fun OpsHubScreen(
    role: UserRole,
    pendingReviewsCount: Int,
    openSupportCount: Int,
    pendingOrdersCount: Int,
    assetsCount: Int,
    onOpenMarketplace: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenPayment: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAssets: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenModules: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Operations Hub",
                title = "Services, Vault & Admin",
                subtitle = "Signed in as ${role.label}. Access every service workflow and queue."
            )
        }

        item {
            val entries = listOf(
                HubEntry("Service Marketplace", "Browse 9 structured growth & execution packs", Icons.Default.Storefront, NreGoldSoft, "hub_market", onOpenMarketplace),
                HubEntry("Service Requests", "Request custom work or scoped deliverables", Icons.Default.RequestQuote, NreCyan, "hub_requests", onOpenRequests),
                HubEntry("Manual Checkout", "$pendingOrdersCount pending review · Beta billing honesty", Icons.Default.CreditCard, NreCrimson, "hub_payment", onOpenPayment),
                HubEntry("Support Desk", "$openSupportCount active threads · Operator replies", Icons.Default.SupportAgent, NreIndigo, "hub_support", onOpenSupport),
                HubEntry("Asset Vault", "$assetsCount saved brand kits, docs & blueprints", Icons.Default.FolderOpen, NreSuccess, "hub_assets", onOpenAssets),
                HubEntry("Operating Plans", "Starter $49 to Elite $999/mo tiers", Icons.Default.Payments, NreGold, "hub_pricing", onOpenPricing),
                HubEntry("52 AI Modules", "Browse full categorized AI tool catalog", Icons.Default.Hub, NreCyan, "hub_modules", onOpenModules),
                HubEntry("Admin Command Center", "$pendingReviewsCount reviews · $pendingOrdersCount orders · Role ops", Icons.Default.AdminPanelSettings, NreWarning, "hub_admin", onOpenAdmin)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                entries.forEach { entry ->
                    NrePanelCard(
                        modifier = Modifier.testTag(entry.tag),
                        accentBorder = entry.accent.copy(alpha = 0.35f),
                        onClick = entry.onClick
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = entry.accent.copy(alpha = 0.16f)
                                ) {
                                    Icon(
                                        imageVector = entry.icon,
                                        contentDescription = entry.title,
                                        tint = entry.accent,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(22.dp)
                                    )
                                }
                                Column {
                                    Text(entry.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = NreTextMuted)
                        }
                    }
                }
            }
        }
    }
}

private data class HubEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun AdminCommandCenterScreen(
    role: UserRole,
    onSwitchRole: (UserRole) -> Unit,
    projects: List<CrmProjectEntity>,
    reviews: List<ReviewTicketEntity>,
    threads: List<SupportThreadEntity>,
    orders: List<ServiceOrderEntity>,
    onResolveReview: (ticketId: String, approved: Boolean, note: String) -> Unit,
    onReplySupport: (threadId: String, senderRole: String, body: String) -> Unit,
    onResolveSupport: (threadId: String) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var reviewNotes by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var supportReplies by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val pendingReviews = reviews.filter { it.status == "pending" }
    val openThreads = threads.filter { it.status != "resolved" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Operator Console",
                title = "Admin Command Center",
                subtitle = "Approve Launch Road deliverables, verify manual orders, and reply to support tickets."
            )
        }

        item {
            NrePanelCard(accentBorder = NreBorderGold) {
                Text("Active Workspace Role", style = MaterialTheme.typography.labelSmall, color = NreGold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { itemRole ->
                        val active = role == itemRole
                        if (active) {
                            NrePrimaryButton(
                                text = itemRole.name.replace('_', ' '),
                                onClick = { onSwitchRole(itemRole) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_role_${itemRole.name}"
                            )
                        } else {
                            NreOutlinedButton(
                                text = itemRole.name.replace('_', ' '),
                                onClick = { onSwitchRole(itemRole) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_role_${itemRole.name}"
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricPill("Projects", "${projects.size}", NreGoldSoft, Modifier.weight(1f))
                MetricPill("Reviews", "${pendingReviews.size}", NreWarning, Modifier.weight(1f))
                MetricPill("Support", "${openThreads.size}", NreCyan, Modifier.weight(1f))
                MetricPill("Orders", "${orders.size}", NreSuccess, Modifier.weight(1f))
            }
        }

        // Review Queue
        item {
            Text("Review Queue (${reviews.size})", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        items(reviews, key = { it.id }) { ticket ->
            val note = reviewNotes[ticket.id] ?: ""
            NrePanelCard(accentBorder = if (ticket.status == "pending") NreWarning.copy(alpha = 0.5f) else NreBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ticket.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${ticket.id} · Step ${ticket.stepId ?: "Asset"}", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = ticket.status)
                }
                if (ticket.adminNote.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Operator note: ${ticket.adminNote}", style = MaterialTheme.typography.bodySmall, color = NreCyan)
                }
                if (ticket.status == "pending") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { reviewNotes = reviewNotes + (ticket.id to it) },
                        label = { Text("Operator note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NrePrimaryButton(
                            text = "Approve",
                            onClick = { onResolveReview(ticket.id, true, note) },
                            modifier = Modifier.weight(1f),
                            testTag = "approve_review_${ticket.id}"
                        )
                        NreOutlinedButton(
                            text = "Request Fix",
                            onClick = { onResolveReview(ticket.id, false, note) },
                            accent = NreDanger.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f),
                            testTag = "reject_review_${ticket.id}"
                        )
                    }
                }
            }
        }

        // Manual Order Verification Queue
        item {
            Text("Manual Orders Queue (${orders.size})", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        items(orders, key = { it.id }) { order ->
            NrePanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${order.serviceName} · $${order.amountUsd}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${order.id} · ${order.customerName} (${order.paymentMethod})", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                        if (order.paymentReference.isNotBlank()) {
                            Text("Ref: ${order.paymentReference}", style = MaterialTheme.typography.labelMedium, color = NreCyan)
                        }
                    }
                    NreStatusBadge(label = order.status)
                }
                if (order.status != "completed") {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("approved", "in_progress", "completed").forEach { nextStatus ->
                            NreOutlinedButton(
                                text = nextStatus.replace('_', ' '),
                                onClick = { onUpdateOrderStatus(order.id, nextStatus) },
                                modifier = Modifier.weight(1f),
                                testTag = "order_status_${order.id}_$nextStatus"
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Order completed and archived.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NreSuccess
                    )
                }
            }
        }

        // Support Queue
        item {
            Text("Support Queue (${threads.size})", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        items(threads, key = { it.id }) { thread ->
            val reply = supportReplies[thread.id] ?: ""
            NrePanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(thread.subject, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${thread.id} · ${thread.category} · ${thread.priority}", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = thread.status)
                }
                if (thread.status != "resolved") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reply,
                        onValueChange = { supportReplies = supportReplies + (thread.id to it) },
                        label = { Text("Operator reply") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NrePrimaryButton(
                            text = "Send Reply",
                            enabled = reply.isNotBlank(),
                            onClick = {
                                onReplySupport(thread.id, "admin", reply.trim())
                                supportReplies = supportReplies - thread.id
                            },
                            modifier = Modifier.weight(1f)
                        )
                        NreOutlinedButton(
                            text = "Resolve",
                            onClick = { onResolveSupport(thread.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
