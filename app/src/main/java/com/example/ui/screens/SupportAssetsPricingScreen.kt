package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.AssetEntity
import com.example.data.model.PricingPlan
import com.example.data.model.SupportMessageEntity
import com.example.data.model.SupportThreadEntity
import com.example.ui.components.CopyIconButton
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreSectionHeader
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportCenterScreen(
    threads: List<SupportThreadEntity>,
    messages: List<SupportMessageEntity>,
    onSubmitTicket: (String, String, String, String, String, (SupportThreadEntity) -> Unit) -> Unit,
    onReplyThread: (String, String, String) -> Unit,
    onResolveThread: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subject by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("business-problem") }
    var priority by rememberSaveable { mutableStateOf("medium") }
    var preferredContact by rememberSaveable { mutableStateOf("email") }
    var message by rememberSaveable { mutableStateOf("") }
    var expandedThreadId by rememberSaveable { mutableStateOf<String?>(threads.firstOrNull()?.id) }
    var replyDraft by rememberSaveable { mutableStateOf("") }
    var createdNotice by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "business-problem", "technical", "billing", "service-request",
        "account", "growth", "ai-module", "other"
    )
    val priorities = listOf("low", "medium", "high", "urgent")
    val contacts = listOf("email", "whatsapp", "phone", "in-app")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Support Center",
                title = "Operator Support & Tickets",
                subtitle = "Submit structured requests, track priority status, and message operators directly."
            )
        }

        if (!createdNotice.isNullOrBlank()) {
            item {
                NrePanelCard(accentBorder = NreSuccess.copy(alpha = 0.6f)) {
                    Text(createdNotice!!, style = MaterialTheme.typography.bodyMedium, color = NreSuccess)
                }
            }
        }

        item {
            NrePanelCard {
                Text("New Support Ticket", style = MaterialTheme.typography.titleMedium, color = NreGoldSoft)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Category", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.replace('-', ' ')) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Priority", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    priorities.forEach { pri ->
                        FilterChip(
                            selected = priority == pri,
                            onClick = { priority = pri },
                            label = { Text(pri.uppercase()) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Preferred Contact", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    contacts.forEach { c ->
                        FilterChip(
                            selected = preferredContact == c,
                            onClick = { preferredContact = c },
                            label = { Text(c) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Describe what you need *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                NrePrimaryButton(
                    text = "Create Ticket",
                    enabled = subject.isNotBlank() && message.isNotBlank(),
                    onClick = {
                        onSubmitTicket(
                            subject.trim(),
                            category,
                            priority,
                            preferredContact,
                            message.trim()
                        ) { created ->
                            createdNotice = "Ticket ${created.id} submitted."
                            expandedThreadId = created.id
                            subject = ""
                            message = ""
                        }
                    },
                    testTag = "support_submit_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text("Ticket Threads (${threads.size})", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        items(threads, key = { it.id }) { thread ->
            val threadMsgs = remember(messages, thread.id) {
                messages.filter { it.threadId == thread.id }
            }
            val isExpanded = expandedThreadId == thread.id

            NrePanelCard(
                accentBorder = if (isExpanded) NreBorderGold else NreBorder,
                onClick = { expandedThreadId = if (isExpanded) null else thread.id }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(thread.subject, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${thread.id} · ${thread.category} · ${thread.priority.uppercase()}", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = thread.status)
                }

                if (isExpanded) {
                    Spacer(Modifier.height(10.dp))
                    threadMsgs.forEach { msg ->
                        val isAdmin = msg.senderRole == "admin"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isAdmin) NreCyan.copy(alpha = 0.1f) else NrePanelSoft,
                            border = BorderStroke(1.dp, if (isAdmin) NreCyan.copy(alpha = 0.3f) else NreBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    if (isAdmin) "OPERATOR" else "YOU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAdmin) NreCyan else NreGoldSoft
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(msg.body, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                        }
                    }
                    if (thread.status != "resolved") {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = replyDraft,
                                onValueChange = { replyDraft = it },
                                label = { Text("Add reply...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            NreOutlinedButton(
                                text = "Send",
                                enabled = replyDraft.isNotBlank(),
                                onClick = {
                                    onReplyThread(thread.id, "client", replyDraft.trim())
                                    replyDraft = ""
                                }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = { onResolveThread(thread.id) }) {
                            Text("Mark Resolved", color = NreSuccess)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssetsVaultScreen(
    assets: List<AssetEntity>,
    onSubmitForReview: (AssetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Assets & Deliverables",
                title = "Engine Asset Vault",
                subtitle = "Brand kits, blueprints, launch deliverables, and saved AI outputs."
            )
        }

        if (assets.isEmpty()) {
            item {
                NrePanelCard {
                    Text("No saved assets yet.", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("Save outputs from Launch Road, 52 AI Modules, or Business Builder.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                }
            }
        } else {
            items(assets, key = { it.id }) { asset ->
                NrePanelCard(accentBorder = NreBorderGold.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.type.replace('_', ' ').uppercase(), style = MaterialTheme.typography.labelSmall, color = NreGold)
                            Spacer(Modifier.height(2.dp))
                            Text(asset.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        NreStatusBadge(label = asset.status)
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NrePanelSoft,
                        border = BorderStroke(1.dp, NreBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = asset.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            CopyIconButton(context = context, label = asset.title, text = asset.content)
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, asset.title)
                                        putExtra(Intent.EXTRA_TEXT, "${asset.title}\n\n${asset.content}")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export ${asset.title}"))
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share ${asset.title}", tint = NreCyan)
                            }
                        }
                        if (asset.status == "draft") {
                            NreOutlinedButton(
                                text = "Submit Review",
                                onClick = { onSubmitForReview(asset) },
                                testTag = "asset_review_${asset.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PricingScreen(
    onRequestUpgrade: (PricingPlan) -> Unit,
    onGoManualPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPlan by remember { mutableStateOf<PricingPlan?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Operating Plans",
                title = "Not Real Engine Tiers",
                subtitle = "Choose a tier to request beta activation. Manual review applies to all plan upgrades."
            )
        }

        items(CatalogData.pricingPlans, key = { it.id }) { plan ->
            NrePanelCard(
                accentBorder = if (plan.highlighted) NreGold else NreBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (plan.highlighted) {
                            Text("MOST POPULAR", style = MaterialTheme.typography.labelSmall, color = NreGold)
                        }
                        Text(plan.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                    Text(plan.price, style = MaterialTheme.typography.headlineSmall, color = NreGoldSoft, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                plan.features.forEach { feat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NreSuccess, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(feat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (plan.highlighted) {
                    NrePrimaryButton(
                        text = "Request ${plan.name} Plan",
                        onClick = { selectedPlan = plan },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "plan_select_${plan.id}"
                    )
                } else {
                    NreOutlinedButton(
                        text = "Select ${plan.name}",
                        onClick = { selectedPlan = plan },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "plan_select_${plan.id}"
                    )
                }
            }
        }

        item {
            NrePanelCard(accentBorder = NreCyan.copy(alpha = 0.3f)) {
                Text("Need custom pack checkout instead of a monthly tier?", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                NreOutlinedButton(
                    text = "Open Manual Order Checkout",
                    onClick = onGoManualPayment,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (selectedPlan != null) {
        val plan = selectedPlan!!
        AlertDialog(
            onDismissRequest = { selectedPlan = null },
            containerColor = NrePanel,
            title = { Text("Request ${plan.name} (${plan.price})", color = Color.White) },
            text = {
                Text(
                    "Send an upgrade request into the operator support & billing queue? You will receive manual activation details with zero automatic card charges.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NreTextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRequestUpgrade(plan)
                        selectedPlan = null
                    }
                ) {
                    Text("Send Request", color = NreGoldSoft)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlan = null }) {
                    Text("Cancel", color = NreTextMuted)
                }
            }
        )
    }
}
