package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.ChatConversationEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.ModuleDefinition
import com.example.data.model.ModuleRunEntity
import com.example.ui.ModuleRunUiState
import com.example.ui.components.CopyIconButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBlack
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreDanger
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreTextMuted

@Composable
fun AiChatScreen(
    conversations: List<ChatConversationEntity>,
    activeConversationId: String?,
    messages: List<ChatMessageEntity>,
    streamingText: String,
    isStreaming: Boolean,
    chatError: String?,
    onSelectConversation: (String?) -> Unit,
    onNewConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onCancelStream: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeModeId by rememberSaveable { mutableStateOf("chat") }
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val activeMode = CatalogData.chatModes.find { it.id == activeModeId } ?: CatalogData.chatModes.first()

    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + if (streamingText.isNotBlank()) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Conversation Pills + New Chat
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NreGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NreBorderGold),
                    modifier = Modifier.clickable { onNewConversation(activeModeId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Chat", tint = NreGoldSoft, modifier = Modifier.size(16.dp))
                        Text("New Chat", style = MaterialTheme.typography.labelMedium, color = NreGoldSoft)
                    }
                }
            }
            items(conversations, key = { it.id }) { conv ->
                val selected = conv.id == activeConversationId
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) NreCyan.copy(alpha = 0.16f) else NrePanelSoft,
                    border = BorderStroke(1.dp, if (selected) NreCyan else NreBorder),
                    modifier = Modifier.clickable {
                        onSelectConversation(conv.id)
                        activeModeId = conv.modeId
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conv.title.take(20),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) NreCyan else Color.White
                        )
                        IconButton(
                            onClick = { onDeleteConversation(conv.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete chat", tint = NreTextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Mode Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CatalogData.chatModes, key = { it.id }) { mode ->
                val modeColor = Color(mode.colorHex)
                FilterChip(
                    selected = activeModeId == mode.id,
                    onClick = { activeModeId = mode.id },
                    label = {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activeModeId == mode.id) modeColor else NreTextMuted
                        )
                    }
                )
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !isStreaming) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(activeMode.colorHex).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(activeMode.colorHex).copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = activeMode.label,
                                tint = Color(activeMode.colorHex),
                                modifier = Modifier
                                    .padding(14.dp)
                                    .size(28.dp)
                            )
                        }
                        Text("${activeMode.label} Mode", style = MaterialTheme.typography.titleLarge, color = Color(activeMode.colorHex))
                        Text("Ask anything about your offer, marketing, operations, or strategy.", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                        val starterPrompts = listOf(
                            "Rewrite my core offer into a clear 1-sentence pitch",
                            "Give me 5 high-converting hooks for my local service ads",
                            "Build a 14-day outreach plan to close 5 clients",
                            "Audit my pricing tiers for better recurring margins"
                        )
                        starterPrompts.forEach { starter ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inputText = starter },
                                shape = RoundedCornerShape(12.dp),
                                color = NrePanel,
                                border = BorderStroke(1.dp, NreBorder)
                            ) {
                                Text(
                                    text = starter,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 320.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUser) NreGold.copy(alpha = 0.16f) else NrePanel,
                        border = BorderStroke(1.dp, if (isUser) NreBorderGold else NreBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            if (!isUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(msg.modelName.ifBlank { "Gemini" }, style = MaterialTheme.typography.labelSmall, color = NreCyan)
                                    CopyIconButton(context, "Reply", msg.content)
                                }
                            }
                        }
                    }
                }
            }

            if (isStreaming) {
                item {
                    Surface(
                        modifier = Modifier.widthIn(max = 320.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = NrePanel,
                        border = BorderStroke(1.dp, NreCyan.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (streamingText.isBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NreCyan, strokeWidth = 2.dp)
                                    Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = NreCyan)
                                }
                            } else {
                                Text(streamingText, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            }
                        }
                    }
                }
            }

            if (!chatError.isNullOrBlank()) {
                item {
                    ErrorBanner(message = chatError)
                }
            }
        }

        // Input Bar
        Surface(
            color = NrePanel,
            border = BorderStroke(1.dp, NreBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask ${activeMode.label}...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                    maxLines = 4
                )
                if (isStreaming) {
                    IconButton(
                        onClick = onCancelStream,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(NreDanger.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop stream", tint = NreDanger)
                    }
                } else {
                    IconButton(
                        onClick = {
                            val prompt = inputText.trim()
                            if (prompt.isNotEmpty()) {
                                inputText = ""
                                onSendMessage(activeModeId, prompt)
                            }
                        },
                        enabled = inputText.isNotBlank(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_send_btn")
                            .background(
                                if (inputText.isNotBlank()) NreGold else NrePanelSoft,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (inputText.isNotBlank()) NreBlack else NreTextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleLibraryScreen(
    runs: List<ModuleRunEntity>,
    moduleRunState: ModuleRunUiState,
    onRunModule: (ModuleDefinition, String, Int?) -> Unit,
    onSaveAssetDraft: (String, String, String, String) -> Unit,
    onSubmitForReview: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var selectedModuleId by rememberSaveable { mutableStateOf("1") }
    var moduleContextInput by rememberSaveable { mutableStateOf("") }

    val categories = remember { listOf("All") + CatalogData.moduleCatalog.map { it.category }.distinct() }
    val filteredModules = remember(searchQuery, selectedCategory) {
        CatalogData.moduleCatalog.filter { mod ->
            val okCat = selectedCategory == "All" || mod.category == selectedCategory
            val okQuery = searchQuery.isBlank() ||
                mod.name.contains(searchQuery, ignoreCase = true) ||
                mod.category.contains(searchQuery, ignoreCase = true)
            okCat && okQuery
        }
    }
    val activeModule = CatalogData.moduleCatalog.find { it.id == selectedModuleId } ?: CatalogData.moduleCatalog.first()
    val stepForModule = remember(activeModule.id) {
        val idNum = activeModule.id.toIntOrNull() ?: 1
        when {
            idNum > 45 -> 7
            idNum > 38 -> 6
            idNum > 30 -> 5
            idNum > 21 -> 4
            idNum > 14 -> 3
            idNum > 7 -> 2
            else -> 1
        }
    }
    val outputText = when (moduleRunState) {
        is ModuleRunUiState.Streaming -> moduleRunState.text
        is ModuleRunUiState.Success -> moduleRunState.text
        else -> ""
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search 52 AI Modules") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        // Active Module Workspace
        item {
            NrePanelCard(accentBorder = NreBorderGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ACTIVE MODULE #${activeModule.id}", style = MaterialTheme.typography.labelSmall, color = NreGold)
                        Text(activeModule.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(activeModule.category, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = activeModule.status)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = moduleContextInput,
                    onValueChange = { moduleContextInput = it },
                    label = { Text("Project context & instructions") },
                    placeholder = { Text("Describe your business, audience, or offer...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
                Spacer(Modifier.height(10.dp))
                val isLoading = moduleRunState is ModuleRunUiState.Loading
                NrePrimaryButton(
                    text = if (isLoading) "Running ${activeModule.name}..." else "Run Module with Gemini",
                    onClick = {
                        val ctx = moduleContextInput.ifBlank { "Generate ${activeModule.name} deliverables for my business." }
                        onRunModule(activeModule, ctx, stepForModule)
                    },
                    enabled = !isLoading,
                    useCrimson = true
                )
                if (moduleRunState is ModuleRunUiState.Error) {
                    Spacer(Modifier.height(8.dp))
                    ErrorBanner(message = moduleRunState.message)
                }
                if (outputText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NreBlack,
                        border = BorderStroke(1.dp, NreBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("OUTPUT", style = MaterialTheme.typography.labelSmall, color = NreCyan)
                                CopyIconButton(context, activeModule.name, outputText)
                            }
                            Text(outputText, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NreOutlinedButton(
                            text = "Save Asset",
                            onClick = {
                                onSaveAssetDraft(
                                    "asset-mod-${activeModule.id}",
                                    activeModule.name,
                                    activeModule.category.lowercase().replace(' ', '_'),
                                    outputText
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        NreOutlinedButton(
                            text = "Send Review",
                            onClick = {
                                onSubmitForReview(stepForModule, activeModule.name, outputText)
                            },
                            accent = NreGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Catalog Grid List
        items(filteredModules, key = { it.id }) { mod ->
            val selected = mod.id == selectedModuleId
            NrePanelCard(
                accentBorder = if (selected) NreGold else NreBorder,
                onClick = { selectedModuleId = mod.id }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${mod.id}. ${mod.name}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(mod.category, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = mod.status)
                }
            }
        }

        if (runs.isNotEmpty()) {
            item {
                Text("RECENT MODULE RUNS", style = MaterialTheme.typography.labelSmall, color = NreCyan)
            }
            items(runs.take(5), key = { it.id }) { run ->
                NrePanelCard {
                    Text(run.moduleName, style = MaterialTheme.typography.titleSmall, color = NreGoldSoft)
                    Spacer(Modifier.height(4.dp))
                    Text(run.output, style = MaterialTheme.typography.bodySmall, color = NreTextMuted, maxLines = 3)
                }
            }
        }
    }
}
