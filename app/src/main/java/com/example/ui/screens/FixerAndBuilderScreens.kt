package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.BlueprintEntity
import com.example.data.model.BusinessBlueprint
import com.example.data.model.FixerDiagnosisResult
import com.example.ui.BlueprintUiState
import com.example.ui.FixerUiState
import com.example.ui.components.CopyIconButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreSectionHeader
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreDanger
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NreIndigo
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessFixerScreen(
    fixerState: FixerUiState,
    onDiagnose: (
        problemType: String,
        description: String,
        tried: String,
        goal: String,
        budget: String,
        country: String,
        timeline: String,
        bizLink: String
    ) -> Unit,
    onReset: () -> Unit,
    onRequestService: () -> Unit,
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var problemType by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("United States") }
    var timeline by rememberSaveable { mutableStateOf("") }
    var bizLink by rememberSaveable { mutableStateOf("") }

    val budgets = listOf("Under $500", "$500–$2K", "$2K–$10K", "$10K+", "No budget yet")
    val canSubmit = problemType.isNotBlank() && description.trim().length >= 20

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NreIndigo.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NreIndigo.copy(alpha = 0.35f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Business Fixer",
                        tint = NreIndigo,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column {
                    Text("Business Fixer", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("Bring the problem. Leave with a Gemini-powered fix plan.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                }
            }
        }

        if (fixerState is FixerUiState.Success) {
            val res: FixerDiagnosisResult = fixerState.result
            item {
                NrePanelCard(accentBorder = NreWarning.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = NreWarning, modifier = Modifier.size(18.dp))
                        Text("DIAGNOSIS", style = MaterialTheme.typography.labelLarge, color = NreWarning)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(res.diagnosis, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }

            item {
                NrePanelCard(accentBorder = NreDanger.copy(alpha = 0.45f)) {
                    Text("ROOT CAUSE", style = MaterialTheme.typography.labelLarge, color = NreDanger)
                    Spacer(Modifier.height(8.dp))
                    Text(res.rootCause, style = MaterialTheme.typography.bodyMedium, color = NreTextMuted)
                }
            }

            item {
                NrePanelCard(accentBorder = NreIndigo.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FIX STRATEGY", style = MaterialTheme.typography.labelLarge, color = NreIndigo)
                        CopyIconButton(context, "Fix Strategy", res.fixStrategy.joinToString("\n"))
                    }
                    Spacer(Modifier.height(8.dp))
                    res.fixStrategy.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(NreIndigo.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = NreIndigo)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(step, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                }
            }

            item {
                NrePanelCard(accentBorder = NreSuccess.copy(alpha = 0.45f)) {
                    Text("PRIORITY ACTIONS (DO FIRST)", style = MaterialTheme.typography.labelLarge, color = NreSuccess)
                    Spacer(Modifier.height(8.dp))
                    res.priorityActions.forEach { action ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NreSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(action, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                }
            }

            item {
                NrePanelCard(accentBorder = NreCyan.copy(alpha = 0.4f)) {
                    Text("EXECUTION TIMELINE · ${res.estimatedTimeline}", style = MaterialTheme.typography.labelLarge, color = NreCyan)
                    Spacer(Modifier.height(6.dp))
                    Text(res.executionPlan, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Text("RECOMMENDED TOOLS", style = MaterialTheme.typography.labelSmall, color = NreGold)
                    Spacer(Modifier.height(4.dp))
                    res.recommendedTools.forEach { tool ->
                        Text("• $tool", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NrePrimaryButton(text = "Request Expert Service for This Fix", onClick = onRequestService)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NreOutlinedButton(text = "Open Support", onClick = onOpenSupport, modifier = Modifier.weight(1f))
                        NreOutlinedButton(text = "Fix Another", onClick = onReset, modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            item {
                NrePanelCard {
                    Text("1. Problem Category *", style = MaterialTheme.typography.titleSmall, color = NreGoldSoft)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CatalogData.fixerProblemTypes.forEach { (id, label) ->
                            FilterChip(
                                selected = problemType == id,
                                onClick = { problemType = id },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }

            item {
                NrePanelCard {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe your business problem * (min 20 chars)") },
                        placeholder = { Text("What is going wrong, who are your customers, and where is it breaking?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fixer_description_input"),
                        minLines = 4,
                        maxLines = 6
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tried,
                        onValueChange = { tried = it },
                        label = { Text("What have you already tried?") },
                        placeholder = { Text("e.g. Facebook ads, cold email, changed pricing...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = goal,
                            onValueChange = { goal = it },
                            label = { Text("Primary goal") },
                            placeholder = { Text("e.g. 15 booked calls/mo") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = timeline,
                            onValueChange = { timeline = it },
                            label = { Text("Timeline") },
                            placeholder = { Text("e.g. 30 days") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = country,
                            onValueChange = { country = it },
                            label = { Text("Market / Country") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bizLink,
                            onValueChange = { bizLink = it },
                            label = { Text("Website / Context") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Budget to fix", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(budgets) { b ->
                            FilterChip(
                                selected = budget == b,
                                onClick = { budget = b },
                                label = { Text(b) }
                            )
                        }
                    }
                }
            }

            if (fixerState is FixerUiState.Error) {
                item {
                    ErrorBanner(
                        message = fixerState.message,
                        onRetry = {
                            if (canSubmit) {
                                onDiagnose(problemType, description, tried, goal, budget, country, timeline, bizLink)
                            }
                        }
                    )
                }
            }

            item {
                val isLoading = fixerState is FixerUiState.Loading
                NrePrimaryButton(
                    text = if (isLoading) "Diagnosing with Gemini AI..." else "Run Business Fixer",
                    onClick = {
                        onDiagnose(problemType, description, tried, goal, budget, country, timeline, bizLink)
                    },
                    enabled = canSubmit && !isLoading,
                    useCrimson = true,
                    testTag = "run_fixer_submit_btn"
                )
                if (isLoading) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NreGold, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Analyzing bottlenecks and root cause...", style = MaterialTheme.typography.bodySmall, color = NreGoldSoft)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintBuilderScreen(
    blueprintState: BlueprintUiState,
    savedBlueprints: List<BlueprintEntity>,
    onGenerateBlueprint: (idea: String, niche: String, budget: String) -> Unit,
    onLoadSavedBlueprint: (BlueprintEntity) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var idea by rememberSaveable { mutableStateOf("") }
    var niche by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }

    val niches = listOf("SaaS", "E-commerce", "Digital Product", "Coaching/Consulting", "Agency", "Local Service", "Content Creator", "Mobile App")
    val budgets = listOf("Under $500", "$500 – $2K", "$2K – $10K", "$10K+")
    val canGenerate = idea.trim().length >= 10

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NreGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NreBorderGold)
                ) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = "Business Blueprint Builder",
                        tint = NreGoldSoft,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column {
                    Text("Business Builder · Uncover My Gold", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("Generate an execution-ready brand, offer, landing page & monetization plan.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                }
            }
        }

        if (blueprintState is BlueprintUiState.Success) {
            val bp: BusinessBlueprint = blueprintState.blueprint
            item {
                NrePanelCard(accentBorder = NreBorderGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GENERATED BLUEPRINT", style = MaterialTheme.typography.labelSmall, color = NreGold)
                            Text(bp.businessName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text(bp.tagline, style = MaterialTheme.typography.bodyMedium, color = NreGoldSoft)
                        }
                        IconButton(onClick = onReset, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Default.Refresh, contentDescription = "Create new blueprint", tint = NreTextMuted)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("${bp.modelType} · Est. ${bp.estimatedMonthlyRevenue}/mo · First revenue: ${bp.timeToFirstRevenue}", style = MaterialTheme.typography.labelMedium, color = NreCyan)
                    Spacer(Modifier.height(6.dp))
                    Text(bp.modelDescription, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                }
            }

            item {
                NrePanelCard {
                    Text("BRAND & OFFER ARCHITECTURE", style = MaterialTheme.typography.labelSmall, color = NreGold)
                    Spacer(Modifier.height(8.dp))
                    BlueprintRow("Main Offer", "${bp.mainOffer} (${bp.pricePoint})")
                    BlueprintRow("Positioning", bp.positioning)
                    BlueprintRow("Tone", bp.tone)
                    BlueprintRow("USP", bp.uniqueSellingProposition)
                    BlueprintRow("Guarantee / Hook", bp.guaranteeOrHook)
                }
            }

            item {
                NrePanelCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LANDING PAGE & AD CREATIVES", style = MaterialTheme.typography.labelSmall, color = NreCyan)
                        CopyIconButton(context, "Landing Headline", "${bp.landingHeadline}\n${bp.landingSubheadline}\n\nAd Copy:\n${bp.adCopy}")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(bp.landingHeadline, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(bp.landingSubheadline, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    Spacer(Modifier.height(8.dp))
                    bp.landingFeatures.forEach { feat ->
                        Text("• ${feat.title}: ${feat.description}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("AD HOOKS (${bp.estimatedCpc} est. CPC)", style = MaterialTheme.typography.labelSmall, color = NreGold)
                    bp.adHooks.forEach { hook ->
                        Text("• $hook", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(bp.adCopy, style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }

            item {
                NrePanelCard {
                    Text("3-PHASE MONETIZATION ROADMAP", style = MaterialTheme.typography.labelSmall, color = NreSuccess)
                    Spacer(Modifier.height(8.dp))
                    listOf(bp.phase1, bp.phase2, bp.phase3).forEach { phase ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = NrePanelSoft,
                            border = BorderStroke(1.dp, NreBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(phase.timeline, style = MaterialTheme.typography.labelLarge, color = NreGoldSoft)
                                    Text(phase.expectedRevenue, style = MaterialTheme.typography.labelLarge, color = NreSuccess)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(phase.action, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                        }
                    }
                }
            }

            item {
                NrePanelCard {
                    Text("MARKET & NEXT STEPS", style = MaterialTheme.typography.labelSmall, color = NreIndigo)
                    Spacer(Modifier.height(6.dp))
                    Text("Market: ${bp.marketSize} · Competition: ${bp.competition}", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    Text("Trend: ${bp.trend}", style = MaterialTheme.typography.bodySmall, color = NreCyan)
                    Spacer(Modifier.height(8.dp))
                    bp.nextSteps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
        } else {
            item {
                NrePanelCard {
                    OutlinedTextField(
                        value = idea,
                        onValueChange = { idea = it },
                        label = { Text("What business do you want to build? *") },
                        placeholder = { Text("e.g. AI-powered follow-up & booking engine for local home service contractors") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("builder_idea_input"),
                        minLines = 3,
                        maxLines = 5
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Niche / Category", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        niches.forEach { itemNiche ->
                            FilterChip(
                                selected = niche == itemNiche,
                                onClick = { niche = itemNiche },
                                label = { Text(itemNiche) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Startup Budget", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(budgets) { b ->
                            FilterChip(
                                selected = budget == b,
                                onClick = { budget = b },
                                label = { Text(b) }
                            )
                        }
                    }
                }
            }

            if (blueprintState is BlueprintUiState.Error) {
                item {
                    ErrorBanner(
                        message = blueprintState.message,
                        onRetry = { if (canGenerate) onGenerateBlueprint(idea, niche, budget) }
                    )
                }
            }

            item {
                val isLoading = blueprintState is BlueprintUiState.Loading
                NrePrimaryButton(
                    text = if (isLoading) "Generating Blueprint with Gemini..." else "Generate Business Blueprint",
                    onClick = { onGenerateBlueprint(idea, niche, budget) },
                    enabled = canGenerate && !isLoading,
                    testTag = "generate_blueprint_btn"
                )
                if (isLoading) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NreGold, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Building model, brand, copy & roadmap...", style = MaterialTheme.typography.bodySmall, color = NreGoldSoft)
                    }
                }
            }

            if (savedBlueprints.isNotEmpty()) {
                item {
                    NreSectionHeader(
                        eyebrow = "Saved Blueprints",
                        title = "Previously generated plans"
                    )
                }
                items(savedBlueprints, key = { it.id }) { saved ->
                    NrePanelCard(onClick = { onLoadSavedBlueprint(saved) }) {
                        Text(saved.businessName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(saved.tagline, style = MaterialTheme.typography.bodySmall, color = NreGoldSoft)
                        Text("${saved.niche.ifBlank { "General" }} · ${saved.budget.ifBlank { "Bootstrap" }}", style = MaterialTheme.typography.labelSmall, color = NreTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlueprintRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = NreTextMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Medium)
    }
}
