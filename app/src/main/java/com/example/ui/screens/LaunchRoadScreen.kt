package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.AssetEntity
import com.example.data.model.JourneyStepEntity
import com.example.data.model.LaunchZone
import com.example.data.model.ModuleDefinition
import com.example.data.model.ModuleRunEntity
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.SupportThreadEntity
import com.example.ui.ModuleRunUiState
import com.example.ui.components.CopyIconButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.MetricPill
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBlack
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCrimson
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextDim
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchRoadScreen(
    steps: List<JourneyStepEntity>,
    assets: List<AssetEntity>,
    reviews: List<ReviewTicketEntity>,
    runs: List<ModuleRunEntity>,
    supportThreads: List<SupportThreadEntity>,
    moduleRunState: ModuleRunUiState,
    onRunZoneModule: (ModuleDefinition, String, Int?) -> Unit,
    onSaveAssetDraft: (String, String, String, String) -> Unit,
    onSubmitStepForReview: (Int, String, String) -> Unit,
    onResetModuleOutput: () -> Unit,
    onOpenModulesLibrary: () -> Unit,
    onOpenAssetVault: () -> Unit,
    onOpenMarketplace: () -> Unit,
    onRequestPowerUp: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedZone by remember { mutableStateOf<LaunchZone?>(null) }

    val progressPct = if (steps.isEmpty()) 0 else steps.sumOf { it.progress } / steps.size
    val readinessPct = (progressPct * 0.62f + assets.size * 5f + runs.size * 1.2f)
        .toInt()
        .coerceIn(0, 100)
    val activeStep = steps.firstOrNull { it.status == "in_progress" || it.status == "review" }
        ?: steps.firstOrNull { it.progress < 100 }
        ?: steps.lastOrNull()
    val activeZoneId = activeStep?.stepNumber ?: 1
    val activeZone = CatalogData.launchZones.find { it.id == activeZoneId } ?: CatalogData.launchZones.first()
    val pendingReviews = reviews.count { it.status == "pending" }
    val openSupport = supportThreads.count { it.status != "resolved" }

    val contextualPowerUp = remember(activeZoneId) {
        CatalogData.marketplaceListings.find { it.category == activeZone.listingCategory }
            ?: CatalogData.marketplaceListings.first()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Cockpit
        item {
            NrePanelCard(accentBorder = NreCrimson.copy(alpha = 0.45f)) {
                Text(
                    text = "NOT REAL ENGINE LAUNCH ROAD",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Founder Launch World",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Navigate from Raw Idea to Growth Command Center with AI checkpoints, drafts, and review gates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill("Launch", "$progressPct%", NreGoldSoft, Modifier.weight(1f))
                    MetricPill("Ready", "$readinessPct%", NreCyan, Modifier.weight(1f))
                    MetricPill("Zone", "$activeZoneId / 8", NreSuccess, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NrePrimaryButton(
                        text = "Continue Mission",
                        onClick = { selectedZone = activeZone },
                        modifier = Modifier.weight(1f),
                        useCrimson = true,
                        testTag = "continue_mission_btn"
                    )
                    NreOutlinedButton(
                        text = "52 Modules",
                        onClick = onOpenModulesLibrary,
                        modifier = Modifier.weight(1f),
                        testTag = "open_modules_btn"
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NreOutlinedButton(
                        text = "Asset Vault (${assets.size})",
                        onClick = onOpenAssetVault,
                        modifier = Modifier.weight(1f)
                    )
                    NreOutlinedButton(
                        text = "Power-Ups",
                        onClick = onOpenMarketplace,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Current Mission Panel
        item {
            NrePanelCard(accentBorder = NreBorderGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CURRENT MISSION · ZONE ${activeZone.id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NreGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = activeZone.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    NreStatusBadge(
                        label = if (pendingReviews > 0) "$pendingReviews REVIEW PENDING" else "$openSupport SUPPORT OPEN",
                        color = if (pendingReviews > 0) NreWarning else NreCyan
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = activeZone.mission,
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (activeStep?.progress ?: 0) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = NreGold,
                    trackColor = NrePanelSoft
                )
            }
        }

        // 8-Zone Interactive Road Map
        item {
            NrePanelCard {
                Text(
                    text = "8-ZONE LAUNCH ROADMAP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreCyan
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap any zone station to open its AI Workspace",
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
                Spacer(Modifier.height(12.dp))

                CatalogData.launchZones.forEachIndexed { index, zone ->
                    val step = zone.stepId?.let { num -> steps.find { it.stepNumber == num } }
                    val zoneStatus = when {
                        step == null -> if (steps.isNotEmpty() && steps.all { it.progress >= 100 }) "active" else "locked"
                        step.progress >= 100 || step.status == "approved" -> "complete"
                        step.progress > 0 || step.status == "in_progress" || step.status == "review" -> "active"
                        else -> "locked"
                    }
                    val isLast = index == CatalogData.launchZones.lastIndex
                    LaunchZoneNodeRow(
                        zone = zone,
                        step = step,
                        zoneStatus = zoneStatus,
                        isLast = isLast,
                        onClick = { selectedZone = zone }
                    )
                }
            }
        }

        // Reward Assets Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REWARD ASSETS",
                        style = MaterialTheme.typography.labelSmall,
                        color = NreGold
                    )
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium,
                        color = NreCyan,
                        modifier = Modifier.clickable(onClick = onOpenAssetVault)
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(assets, key = { it.id }) { asset ->
                        Surface(
                            modifier = Modifier
                                .width(210.dp)
                                .clickable(onClick = onOpenAssetVault),
                            shape = RoundedCornerShape(14.dp),
                            color = NrePanel,
                            border = BorderStroke(1.dp, NreBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = NreGoldSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    NreStatusBadge(label = asset.status)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = asset.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = asset.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NreTextMuted,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Contextual Power-Up Card
        item {
            NrePanelCard(accentBorder = NreGold.copy(alpha = 0.4f)) {
                Text(
                    text = "CONTEXTUAL POWER-UP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreGold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contextualPowerUp.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = contextualPowerUp.priceLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = NreGoldSoft
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = contextualPowerUp.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
                Spacer(Modifier.height(10.dp))
                NrePrimaryButton(
                    text = "Request Power-Up for ${activeZone.label}",
                    onClick = {
                        onRequestPowerUp(
                            contextualPowerUp.id,
                            "Requested from ${activeZone.label} (${contextualPowerUp.priceLabel})."
                        )
                    }
                )
            }
        }
    }

    // Zone Workspace Drawer (ModalBottomSheet)
    selectedZone?.let { zone ->
        val step = zone.stepId?.let { num -> steps.find { it.stepNumber == num } }
        val suggestedModule = CatalogData.moduleCatalog.firstOrNull { it.category == zone.category }
            ?: CatalogData.moduleCatalog.first()
        ZoneWorkspaceSheet(
            zone = zone,
            step = step,
            suggestedModule = suggestedModule,
            moduleRunState = moduleRunState,
            onDismiss = {
                selectedZone = null
                onResetModuleOutput()
            },
            onRun = { contextText ->
                onRunZoneModule(suggestedModule, contextText, zone.stepId)
            },
            onSaveDraft = { content ->
                zone.stepId?.let { sid ->
                    onSaveAssetDraft(
                        "asset-$sid",
                        "${zone.label} Deliverable",
                        zone.category.lowercase().replace(' ', '_'),
                        content
                    )
                }
            },
            onSubmitReview = { content ->
                zone.stepId?.let { sid ->
                    onSubmitStepForReview(sid, zone.label, content)
                }
            }
        )
    }
}

@Composable
private fun LaunchZoneNodeRow(
    zone: LaunchZone,
    step: JourneyStepEntity?,
    zoneStatus: String,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val nodeColor = when (zoneStatus) {
        "complete" -> NreSuccess
        "active" -> NreGold
        else -> NreTextDim
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(nodeColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                when (zoneStatus) {
                    "complete" -> Icon(Icons.Default.Check, contentDescription = "Complete", tint = NreSuccess, modifier = Modifier.size(16.dp))
                    "active" -> Icon(Icons.Default.PlayArrow, contentDescription = "Active", tint = NreGoldSoft, modifier = Modifier.size(16.dp))
                    else -> Icon(Icons.Default.Lock, contentDescription = "Next zone", tint = NreTextDim, modifier = Modifier.size(14.dp))
                }
            }
            if (!isLast) {
                Canvas(
                    modifier = Modifier
                        .width(2.dp)
                        .height(34.dp)
                ) {
                    drawLine(
                        color = nodeColor.copy(alpha = 0.45f),
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, size.height),
                        strokeWidth = 4f,
                        pathEffect = if (zoneStatus == "locked") PathEffect.dashPathEffect(floatArrayOf(8f, 8f)) else null,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 8.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (zoneStatus == "active") NreGold.copy(alpha = 0.08f) else NrePanelSoft,
            border = BorderStroke(1.dp, if (zoneStatus == "active") NreBorderGold else NreBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${zone.id}. ${zone.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = step?.let { "${it.progress}%" } ?: zone.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = nodeColor
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = zone.mission,
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZoneWorkspaceSheet(
    zone: LaunchZone,
    step: JourneyStepEntity?,
    suggestedModule: ModuleDefinition,
    moduleRunState: ModuleRunUiState,
    onDismiss: () -> Unit,
    onRun: (String) -> Unit,
    onSaveDraft: (String) -> Unit,
    onSubmitReview: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var promptInput by remember(zone.id) { mutableStateOf("") }
    var outputText by remember(zone.id) { mutableStateOf(step?.lastOutput.orEmpty()) }

    LaunchedEffect(moduleRunState) {
        when (moduleRunState) {
            is ModuleRunUiState.Streaming -> outputText = moduleRunState.text
            is ModuleRunUiState.Success -> outputText = moduleRunState.text
            else -> Unit
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NrePanel,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ZONE ${zone.id} WORKSPACE · ${suggestedModule.name.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NreGold
                    )
                    Text(
                        text = zone.label,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close workspace", tint = NreTextMuted)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricPill("Progress", "${step?.progress ?: 0}%", NreGoldSoft, Modifier.weight(1f))
                MetricPill("Status", (step?.status ?: "locked").replace('_', ' '), NreCyan, Modifier.weight(1f))
                MetricPill("Review", (step?.reviewState ?: "none").replace('_', ' '), NreSuccess, Modifier.weight(1f))
            }

            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                label = { Text("Mission context & goals") },
                placeholder = { Text("Describe your business, offer, target market, or constraints...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            val isLoading = moduleRunState is ModuleRunUiState.Loading
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NrePrimaryButton(
                    text = if (isLoading) "Generating..." else "Generate with Gemini",
                    onClick = {
                        val ctx = promptInput.ifBlank { "Generate ${zone.label} deliverables (${suggestedModule.name}) for my business." }
                        onRun(ctx)
                    },
                    enabled = !isLoading,
                    useCrimson = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NreGold, strokeWidth = 2.dp)
                    Text("Streaming AI strategy...", style = MaterialTheme.typography.bodySmall, color = NreGoldSoft)
                }
            }

            if (moduleRunState is ModuleRunUiState.Error) {
                ErrorBanner(message = moduleRunState.message)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NreBlack,
                border = BorderStroke(1.dp, NreBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI OUTPUT", style = MaterialTheme.typography.labelSmall, color = NreCyan)
                        if (outputText.isNotBlank()) {
                            CopyIconButton(context, "Zone Output", outputText)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = outputText.ifBlank { "Run Gemini AI above to generate deliverables for ${zone.label}." },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (outputText.isBlank()) NreTextMuted else Color.White
                    )
                }
            }

            if (zone.stepId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NreOutlinedButton(
                        text = "Save Draft",
                        onClick = { onSaveDraft(outputText.ifBlank { promptInput }) },
                        enabled = (outputText.isNotBlank() || promptInput.isNotBlank()),
                        modifier = Modifier.weight(1f)
                    )
                    NreOutlinedButton(
                        text = "Submit Review",
                        onClick = { onSubmitReview(outputText.ifBlank { promptInput }) },
                        enabled = (outputText.isNotBlank() || promptInput.isNotBlank()),
                        accent = NreGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
