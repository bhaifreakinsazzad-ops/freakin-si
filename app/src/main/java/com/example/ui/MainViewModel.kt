package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CatalogData
import com.example.data.model.AssetEntity
import com.example.data.model.BlueprintEntity
import com.example.data.model.BusinessBlueprint
import com.example.data.model.ChatConversationEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CrmLeadEntity
import com.example.data.model.CrmProjectEntity
import com.example.data.model.FixerDiagnosisResult
import com.example.data.model.JourneyStepEntity
import com.example.data.model.ModuleDefinition
import com.example.data.model.ModuleRunEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.ServiceOrderEntity
import com.example.data.model.SupportMessageEntity
import com.example.data.model.SupportThreadEntity
import com.example.data.model.UserRole
import com.example.data.repository.EngineRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface FixerUiState {
    data object Idle : FixerUiState
    data object Loading : FixerUiState
    data class Success(val result: FixerDiagnosisResult) : FixerUiState
    data class Error(val message: String) : FixerUiState
}

sealed interface BlueprintUiState {
    data object Idle : BlueprintUiState
    data object Loading : BlueprintUiState
    data class Success(val blueprint: BusinessBlueprint) : BlueprintUiState
    data class Error(val message: String) : BlueprintUiState
}

sealed interface ModuleRunUiState {
    data object Idle : ModuleRunUiState
    data object Loading : ModuleRunUiState
    data class Streaming(val text: String) : ModuleRunUiState
    data class Success(val text: String) : ModuleRunUiState
    data class Error(val message: String) : ModuleRunUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: EngineRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _role = MutableStateFlow(UserRole.CLIENT)
    val role: StateFlow<UserRole> = _role.asStateFlow()

    private val _workspaceError = MutableStateFlow<String?>(null)
    val workspaceError: StateFlow<String?> = _workspaceError.asStateFlow()

    private fun <T> Flow<List<T>>.observeListState(): StateFlow<List<T>> =
        this.catch { cause ->
            val unwrapped = if (cause is CancellationException) cause.cause else cause
            if (unwrapped is FirebaseFirestoreException) {
                Log.e(TAG, "Firestore listener error", unwrapped)
                _workspaceError.value = unwrapped.localizedMessage ?: "Failed to sync cloud workspace."
                emit(emptyList())
            } else if (cause is CancellationException) {
                throw cause
            } else {
                Log.e(TAG, "Stream error", cause)
                _workspaceError.value = cause.localizedMessage ?: "Failed to load workspace data."
                emit(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journeySteps: StateFlow<List<JourneyStepEntity>> =
        repository.observeJourneySteps(currentUserId).observeListState()

    val assets: StateFlow<List<AssetEntity>> =
        repository.observeAssets(currentUserId).observeListState()

    val moduleRuns: StateFlow<List<ModuleRunEntity>> =
        repository.observeModuleRuns(currentUserId).observeListState()

    val reviewTickets: StateFlow<List<ReviewTicketEntity>> =
        repository.observeReviewTickets(currentUserId).observeListState()

    val supportThreads: StateFlow<List<SupportThreadEntity>> =
        repository.observeSupportThreads(currentUserId).observeListState()

    val supportMessages: StateFlow<List<SupportMessageEntity>> =
        repository.observeAllSupportMessages(currentUserId).observeListState()

    val crmLeads: StateFlow<List<CrmLeadEntity>> =
        repository.observeCrmLeads(currentUserId).observeListState()

    val crmProjects: StateFlow<List<CrmProjectEntity>> =
        repository.observeCrmProjects(currentUserId).observeListState()

    val serviceOrders: StateFlow<List<ServiceOrderEntity>> =
        repository.observeServiceOrders(currentUserId).observeListState()

    val notifications: StateFlow<List<NotificationEntity>> =
        repository.observeNotifications(currentUserId).observeListState()

    val blueprints: StateFlow<List<BlueprintEntity>> =
        repository.observeBlueprints(currentUserId).observeListState()

    val chatConversations: StateFlow<List<ChatConversationEntity>> =
        repository.observeChatConversations(currentUserId).observeListState()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessageEntity>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId == null) flowOf(emptyList())
            else repository.observeChatMessages(currentUserId, convId)
        }
        .observeListState()

    private val _chatStreamingText = MutableStateFlow("")
    val chatStreamingText: StateFlow<String> = _chatStreamingText.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _fixerState = MutableStateFlow<FixerUiState>(FixerUiState.Idle)
    val fixerState: StateFlow<FixerUiState> = _fixerState.asStateFlow()

    private val _blueprintState = MutableStateFlow<BlueprintUiState>(BlueprintUiState.Idle)
    val blueprintState: StateFlow<BlueprintUiState> = _blueprintState.asStateFlow()

    private val _moduleRunState = MutableStateFlow<ModuleRunUiState>(ModuleRunUiState.Idle)
    val moduleRunState: StateFlow<ModuleRunUiState> = _moduleRunState.asStateFlow()

    private var activeChatJob: Job? = null
    private var activeModuleJob: Job? = null

    init {
        retryWorkspaceSeed()
    }

    fun retryWorkspaceSeed() {
        viewModelScope.launch {
            _workspaceError.value = null
            repository.ensureSeeded(currentUserId).onFailure { err ->
                _workspaceError.value = err.localizedMessage ?: "Could not initialize cloud workspace."
            }
        }
    }

    fun clearWorkspaceError() {
        _workspaceError.value = null
    }

    fun setRole(newRole: UserRole) {
        _role.value = newRole
    }

    private fun handleMutationResult(result: Result<*>) {
        result.onFailure { err ->
            _workspaceError.value = err.localizedMessage ?: "Failed to save workspace change."
        }
    }

    // ── Launch Road & Journey ────────────────────────────────────────────────

    fun runZoneOrModule(
        module: ModuleDefinition,
        userContext: String,
        stepNumber: Int? = null
    ) {
        activeModuleJob?.cancel()
        activeModuleJob = viewModelScope.launch {
            _moduleRunState.value = ModuleRunUiState.Loading
            var finalOutput = ""
            try {
                repository.streamModule(module.name, module.category, userContext).collect { accumulated ->
                    finalOutput = accumulated
                    _moduleRunState.value = ModuleRunUiState.Streaming(accumulated)
                }
                if (finalOutput.isNotBlank()) {
                    _moduleRunState.value = ModuleRunUiState.Success(finalOutput)
                    handleMutationResult(
                        repository.recordModuleRun(currentUserId, module.id, module.name, userContext, finalOutput)
                    )
                    if (stepNumber != null) {
                        handleMutationResult(
                            repository.saveJourneyStepOutput(currentUserId, stepNumber, finalOutput, progressDelta = 20)
                        )
                    }
                } else {
                    _moduleRunState.value = ModuleRunUiState.Error("AI returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Module generation timed out", e)
                _moduleRunState.value = ModuleRunUiState.Error("AI generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Module generation failed", e)
                _moduleRunState.value = ModuleRunUiState.Error(
                    e.localizedMessage ?: "AI generation failed."
                )
            }
        }
    }

    fun resetModuleOutput() {
        _moduleRunState.value = ModuleRunUiState.Idle
    }

    fun saveAssetDraft(id: String, title: String, type: String, content: String) {
        viewModelScope.launch {
            handleMutationResult(repository.saveAssetDraft(currentUserId, id, title, type, content))
        }
    }

    fun submitStepForReview(stepNumber: Int, title: String, content: String) {
        viewModelScope.launch {
            handleMutationResult(repository.submitStepForReview(currentUserId, stepNumber, title, content))
        }
    }

    fun submitAssetForReview(asset: AssetEntity) {
        viewModelScope.launch {
            handleMutationResult(repository.submitAssetForReview(currentUserId, asset))
        }
    }

    fun resolveReviewTicket(ticketId: String, approved: Boolean, note: String) {
        viewModelScope.launch {
            handleMutationResult(repository.resolveReviewTicket(currentUserId, ticketId, approved, note))
        }
    }

    // ── Business Fixer ───────────────────────────────────────────────────────

    fun diagnoseProblem(
        problemType: String,
        description: String,
        tried: String,
        goal: String,
        budget: String,
        country: String,
        timeline: String,
        bizLink: String
    ) {
        viewModelScope.launch {
            _fixerState.value = FixerUiState.Loading
            try {
                val result = repository.diagnoseBusinessProblem(
                    problemType, description, tried, goal, budget, country, timeline, bizLink
                )
                _fixerState.value = FixerUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Fixer timed out", e)
                _fixerState.value = FixerUiState.Error("Diagnosis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fixer failed", e)
                _fixerState.value = FixerUiState.Error(
                    e.localizedMessage ?: "Business diagnosis failed."
                )
            }
        }
    }

    fun resetFixer() {
        _fixerState.value = FixerUiState.Idle
    }

    // ── Business Blueprint Creator ───────────────────────────────────────────

    fun generateBlueprint(idea: String, niche: String, budget: String) {
        viewModelScope.launch {
            _blueprintState.value = BlueprintUiState.Loading
            try {
                val bp = repository.generateAndSaveBlueprint(currentUserId, idea, niche, budget)
                _blueprintState.value = BlueprintUiState.Success(bp)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Blueprint timed out", e)
                _blueprintState.value = BlueprintUiState.Error("Blueprint generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Blueprint generation failed", e)
                _blueprintState.value = BlueprintUiState.Error(
                    e.localizedMessage ?: "Blueprint generation failed."
                )
            }
        }
    }

    fun loadSavedBlueprint(entity: BlueprintEntity) {
        val parsed = repository.parseSavedBlueprint(entity.jsonPayload)
        if (parsed != null) {
            _blueprintState.value = BlueprintUiState.Success(parsed)
        }
    }

    fun resetBlueprint() {
        _blueprintState.value = BlueprintUiState.Idle
    }

    // ── AI Chat ──────────────────────────────────────────────────────────────

    fun selectConversation(id: String?) {
        _activeConversationId.value = id
        _chatError.value = null
    }

    fun createNewConversation(modeId: String) {
        viewModelScope.launch {
            repository.createConversation(currentUserId, modeId)
                .onSuccess { conv ->
                    _activeConversationId.value = conv.id
                    _chatError.value = null
                }
                .onFailure { err ->
                    _chatError.value = err.localizedMessage ?: "Failed to create conversation."
                }
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            handleMutationResult(repository.deleteConversation(currentUserId, id))
            if (_activeConversationId.value == id) {
                _activeConversationId.value = null
            }
        }
    }

    fun sendChatMessage(modeId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isChatStreaming.value) return

        activeChatJob?.cancel()
        activeChatJob = viewModelScope.launch {
            _chatError.value = null
            _isChatStreaming.value = true
            _chatStreamingText.value = ""

            try {
                var convId = _activeConversationId.value
                if (convId == null) {
                    val created = repository.createConversation(currentUserId, modeId, trimmed.take(36))
                        .getOrThrow()
                    convId = created.id
                    _activeConversationId.value = convId
                } else {
                    val existing = chatConversations.value.find { it.id == convId }
                    if (existing != null && existing.modeId != modeId) {
                        repository.updateConversationMode(currentUserId, existing, modeId).getOrThrow()
                    }
                }

                val priorHistory = repository.getChatHistorySnapshot(currentUserId, convId)
                repository.addUserChatMessage(currentUserId, convId, trimmed, modeId).getOrThrow()

                val mode = CatalogData.chatModes.find { it.id == modeId } ?: CatalogData.chatModes.first()
                var fullReply = ""
                repository.streamChat(mode.systemPrompt, priorHistory, trimmed).collect { accumulated ->
                    fullReply = accumulated
                    _chatStreamingText.value = accumulated
                }

                if (fullReply.isNotBlank()) {
                    repository.addAssistantChatMessage(currentUserId, convId, fullReply, "Gemini 4").getOrThrow()
                } else {
                    _chatError.value = "AI returned an empty response."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _chatError.value = "Response timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                _chatError.value = e.localizedMessage ?: "Failed to generate reply."
            } finally {
                _chatStreamingText.value = ""
                _isChatStreaming.value = false
            }
        }
    }

    fun cancelChatStream() {
        activeChatJob?.cancel()
        _isChatStreaming.value = false
        _chatStreamingText.value = ""
    }

    // ── CRM ──────────────────────────────────────────────────────────────────

    fun saveLead(lead: CrmLeadEntity) {
        viewModelScope.launch { handleMutationResult(repository.upsertLead(currentUserId, lead)) }
    }

    fun deleteLead(id: String) {
        viewModelScope.launch { handleMutationResult(repository.deleteLead(currentUserId, id)) }
    }

    fun saveProject(project: CrmProjectEntity) {
        viewModelScope.launch { handleMutationResult(repository.upsertProject(currentUserId, project)) }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch { handleMutationResult(repository.deleteProject(currentUserId, id)) }
    }

    // ── Orders, Marketplace & Support ────────────────────────────────────────

    fun createOrder(
        serviceId: String,
        serviceName: String,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        businessName: String,
        amountUsd: Int,
        paymentMethod: String,
        paymentReference: String,
        notes: String,
        onComplete: (ServiceOrderEntity) -> Unit
    ) {
        viewModelScope.launch {
            repository.createServiceOrder(
                currentUserId, serviceId, serviceName, customerName, customerEmail, customerPhone,
                businessName, amountUsd, paymentMethod, paymentReference, notes
            ).onSuccess(onComplete).onFailure { err ->
                _workspaceError.value = err.localizedMessage ?: "Could not submit order."
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch { handleMutationResult(repository.updateOrderStatus(currentUserId, orderId, status)) }
    }

    fun submitSupportTicket(
        subject: String,
        category: String,
        priority: String,
        preferredContact: String,
        message: String,
        onComplete: (SupportThreadEntity) -> Unit
    ) {
        viewModelScope.launch {
            repository.createSupportThread(
                currentUserId, subject, category, priority, preferredContact, message
            ).onSuccess(onComplete).onFailure { err ->
                _workspaceError.value = err.localizedMessage ?: "Could not create support ticket."
            }
        }
    }

    fun replySupportThread(threadId: String, senderRole: String, body: String) {
        viewModelScope.launch { handleMutationResult(repository.addSupportReply(currentUserId, threadId, senderRole, body)) }
    }

    fun resolveSupportThread(threadId: String) {
        viewModelScope.launch { handleMutationResult(repository.resolveSupportThread(currentUserId, threadId)) }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { handleMutationResult(repository.markNotificationRead(currentUserId, id)) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { handleMutationResult(repository.markAllNotificationsRead(currentUserId)) }
    }

    class Factory(
        private val repository: EngineRepository,
        private val currentUserId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, currentUserId) as T
        }
    }
}
