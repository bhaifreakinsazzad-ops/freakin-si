package com.example.data.repository

import com.example.data.ai.FirebaseAiService
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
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
import com.example.data.model.ModuleRunEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.ServiceOrderEntity
import com.example.data.model.SupportMessageEntity
import com.example.data.model.SupportThreadEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.util.UUID

class EngineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val aiService: FirebaseAiService
) {
    private val seedMutex = Mutex()
    private val seededUids = mutableSetOf<String>()

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun stepsCol(uid: String) = userDoc(uid).collection("journey_steps")
    private fun assetsCol(uid: String) = userDoc(uid).collection("assets")
    private fun moduleRunsCol(uid: String) = userDoc(uid).collection("module_runs")
    private fun reviewsCol(uid: String) = userDoc(uid).collection("review_tickets")
    private fun threadsCol(uid: String) = userDoc(uid).collection("support_threads")
    private fun leadsCol(uid: String) = userDoc(uid).collection("crm_leads")
    private fun projectsCol(uid: String) = userDoc(uid).collection("crm_projects")
    private fun ordersCol(uid: String) = userDoc(uid).collection("service_orders")
    private fun notificationsCol(uid: String) = userDoc(uid).collection("notifications")
    private fun conversationsCol(uid: String) = userDoc(uid).collection("chat_conversations")
    private fun blueprintsCol(uid: String) = userDoc(uid).collection("blueprints")

    private inline fun <reified T : Any> observeCollection(
        uid: String,
        query: Query,
        path: String,
        crossinline transform: (DocumentSnapshot, T) -> T = { _, obj -> obj }
    ): Flow<List<T>> = query.snapshots()
        .map { snap ->
            snap.documents.mapNotNull { doc ->
                doc.toObject(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.let { transform(doc, it) }
            }
        }
        .catch { e ->
            if (e is CancellationException) throw e
            if (auth.currentUser?.uid == uid) {
                handleFirestoreError(e, OperationType.LIST, path, auth)
            }
            throw e
        }

    fun observeJourneySteps(uid: String): Flow<List<JourneyStepEntity>> =
        observeCollection(
            uid = uid,
            query = stepsCol(uid).orderBy("stepNumber", Query.Direction.ASCENDING),
            path = "users/$uid/journey_steps"
        )

    fun observeAssets(uid: String): Flow<List<AssetEntity>> =
        observeCollection(
            uid = uid,
            query = assetsCol(uid).orderBy("updatedAt", Query.Direction.DESCENDING),
            path = "users/$uid/assets"
        )

    fun observeModuleRuns(uid: String): Flow<List<ModuleRunEntity>> =
        observeCollection(
            uid = uid,
            query = moduleRunsCol(uid).orderBy("createdAt", Query.Direction.DESCENDING),
            path = "users/$uid/module_runs"
        )

    fun observeReviewTickets(uid: String): Flow<List<ReviewTicketEntity>> =
        observeCollection(
            uid = uid,
            query = reviewsCol(uid).orderBy("createdAt", Query.Direction.DESCENDING),
            path = "users/$uid/review_tickets"
        )

    fun observeSupportThreads(uid: String): Flow<List<SupportThreadEntity>> =
        observeCollection(
            uid = uid,
            query = threadsCol(uid).orderBy("updatedAt", Query.Direction.DESCENDING),
            path = "users/$uid/support_threads"
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllSupportMessages(uid: String): Flow<List<SupportMessageEntity>> =
        observeSupportThreads(uid).flatMapLatest { threads ->
            if (threads.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    threads.map { thread ->
                        observeCollection<SupportMessageEntity>(
                            uid = uid,
                            query = threadsCol(uid).document(thread.id)
                                .collection("messages")
                                .orderBy("createdAt", Query.Direction.ASCENDING),
                            path = "users/$uid/support_threads/${thread.id}/messages"
                        ) { _, msg -> msg.copy(threadId = thread.id) }
                    }
                ) { lists ->
                    lists.flatMap { it }
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
            }
        }

    fun observeCrmLeads(uid: String): Flow<List<CrmLeadEntity>> =
        observeCollection(
            uid = uid,
            query = leadsCol(uid).orderBy("updatedAt", Query.Direction.DESCENDING),
            path = "users/$uid/crm_leads"
        )

    fun observeCrmProjects(uid: String): Flow<List<CrmProjectEntity>> =
        observeCollection(
            uid = uid,
            query = projectsCol(uid).orderBy("updatedAt", Query.Direction.DESCENDING),
            path = "users/$uid/crm_projects"
        )

    fun observeServiceOrders(uid: String): Flow<List<ServiceOrderEntity>> =
        observeCollection(
            uid = uid,
            query = ordersCol(uid).orderBy("createdAt", Query.Direction.DESCENDING),
            path = "users/$uid/service_orders"
        )

    fun observeNotifications(uid: String): Flow<List<NotificationEntity>> =
        observeCollection(
            uid = uid,
            query = notificationsCol(uid).orderBy("createdAt", Query.Direction.DESCENDING),
            path = "users/$uid/notifications"
        )

    fun observeChatConversations(uid: String): Flow<List<ChatConversationEntity>> =
        observeCollection(
            uid = uid,
            query = conversationsCol(uid).orderBy("updatedAt", Query.Direction.DESCENDING),
            path = "users/$uid/chat_conversations"
        )

    fun observeChatMessages(uid: String, conversationId: String): Flow<List<ChatMessageEntity>> =
        observeCollection<ChatMessageEntity>(
            uid = uid,
            query = conversationsCol(uid).document(conversationId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING),
            path = "users/$uid/chat_conversations/$conversationId/messages"
        ) { _, msg -> msg.copy(conversationId = conversationId) }

    fun observeBlueprints(uid: String): Flow<List<BlueprintEntity>> =
        observeCollection(
            uid = uid,
            query = blueprintsCol(uid).orderBy("createdAt", Query.Direction.DESCENDING),
            path = "users/$uid/blueprints"
        )

    // ── Profile & Initial Workspace Seeding ──────────────────────────────────

    suspend fun ensureSeeded(uid: String): Result<Unit> {
        if (uid in seededUids) return Result.success(Unit)
        return seedMutex.withLock {
            if (uid in seededUids) return@withLock Result.success(Unit)
            try {
                upsertUserProfile(uid)

                val existingSteps = stepsCol(uid).limit(1).get().await()
                if (existingSteps.isEmpty) {
                    val batch = db.batch()
                    CatalogData.initialSteps.forEach { step ->
                        batch.set(stepsCol(uid).document(step.id), stepCreateMap(step))
                    }
                    CatalogData.initialAssets.forEach { asset ->
                        batch.set(assetsCol(uid).document(asset.id), assetCreateMap(asset.title, asset.type, asset.content, asset.status))
                    }
                    CatalogData.initialReviews.forEach { ticket ->
                        batch.set(reviewsCol(uid).document(ticket.id), reviewCreateMap(ticket.stepId, ticket.assetId, ticket.title, ticket.status, ticket.adminNote))
                    }
                    CatalogData.initialThreads.forEach { thread ->
                        batch.set(threadsCol(uid).document(thread.id), threadCreateMap(thread.subject, thread.category, thread.priority, thread.preferredContact, thread.status))
                    }
                    CatalogData.initialLeads.forEach { lead ->
                        batch.set(leadsCol(uid).document(lead.id), leadCreateMap(lead))
                    }
                    CatalogData.initialProjects.forEach { proj ->
                        batch.set(projectsCol(uid).document(proj.id), projectCreateMap(proj))
                    }
                    CatalogData.initialOrders.forEach { order ->
                        batch.set(ordersCol(uid).document(order.id), orderCreateMap(order))
                    }
                    CatalogData.initialNotifications.forEach { notif ->
                        batch.set(notificationsCol(uid).document(notif.id), notificationCreateMap(notif.title, notif.body, notif.read))
                    }
                    CatalogData.initialRuns.forEach { run ->
                        batch.set(moduleRunsCol(uid).document(run.id), moduleRunCreateMap(run.moduleId, run.moduleName, run.input, run.output))
                    }
                    batch.commit().await()

                    // Support messages require parent support_threads doc to exist() in rules
                    val msgBatch = db.batch()
                    CatalogData.initialMessages.forEach { msg ->
                        msgBatch.set(
                            threadsCol(uid).document(msg.threadId).collection("messages").document(msg.id),
                            supportMessageCreateMap(msg.senderRole, msg.body)
                        )
                    }
                    msgBatch.commit().await()
                }
                seededUids.add(uid)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "users/$uid", auth)
                Result.failure(e)
            }
        }
    }

    private suspend fun upsertUserProfile(uid: String) {
        val currentUser = auth.currentUser
        val displayName = currentUser?.displayName?.trim()?.take(120)?.ifBlank { "Founder" } ?: "Founder"
        val email = currentUser?.email?.trim()?.take(200)?.takeIf { it.isNotBlank() }
        val photoUrl = currentUser?.photoUrl?.toString()?.take(600)?.takeIf { it.isNotBlank() }
        val ref = userDoc(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val map = buildMap<String, Any> {
                put("userId", uid)
                put("displayName", displayName)
                if (email != null) put("email", email)
                if (photoUrl != null) put("photoUrl", photoUrl)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(map).await()
        } else {
            val update = buildMap<String, Any> {
                put("displayName", displayName)
                if (email != null) put("email", email)
                if (photoUrl != null) put("photoUrl", photoUrl)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(update).await()
        }
    }

    // ── Launch Road & Journey ────────────────────────────────────────────────

    suspend fun saveJourneyStepOutput(
        uid: String,
        stepNumber: Int,
        output: String,
        progressDelta: Int = 20
    ): Result<Unit> {
        val docId = stepNumber.toString()
        val path = "users/$uid/journey_steps/$docId"
        return try {
            val ref = stepsCol(uid).document(docId)
            val snap = ref.get().await()
            val current = snap.toObject(JourneyStepEntity::class.java)
                ?: return Result.success(Unit)
            val nextProgress = (current.progress + progressDelta).coerceIn(0, 100)
            val nextStatus = when {
                nextProgress >= 100 && current.reviewState == "approved" -> "approved"
                nextProgress >= 100 -> "review"
                nextProgress > 0 -> "in_progress"
                else -> "not_started"
            }
            ref.update(
                mapOf(
                    "progress" to nextProgress,
                    "status" to nextStatus,
                    "reviewState" to current.reviewState,
                    "lastOutput" to output.take(100_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun saveAssetDraft(
        uid: String,
        id: String,
        title: String,
        type: String,
        content: String
    ): Result<Unit> {
        val safeId = sanitizeId(id)
        val path = "users/$uid/assets/$safeId"
        return try {
            upsertAssetDoc(uid, safeId, title, type, content, status = "draft")
            addNotification(uid, "Asset Saved", "$title saved to your Asset Vault.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun submitStepForReview(
        uid: String,
        stepNumber: Int,
        title: String,
        content: String
    ): Result<Unit> {
        val stepDocId = stepNumber.toString()
        val assetId = "asset-$stepNumber"
        val ticketId = "REV-${UUID.randomUUID().toString().take(6).uppercase()}"
        return try {
            if (content.isNotBlank()) {
                upsertAssetDoc(
                    uid = uid,
                    id = assetId,
                    title = "$title Deliverable",
                    type = stepTypeFor(stepNumber),
                    content = content,
                    status = "in_review"
                )
            }
            val stepRef = stepsCol(uid).document(stepDocId)
            val stepSnap = stepRef.get().await()
            val current = stepSnap.toObject(JourneyStepEntity::class.java)
            if (current != null) {
                stepRef.update(
                    mapOf(
                        "progress" to 100,
                        "status" to "review",
                        "reviewState" to "submitted",
                        "lastOutput" to content.ifBlank { current.lastOutput }.take(100_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            reviewsCol(uid).document(ticketId).set(
                reviewCreateMap(
                    stepId = stepNumber,
                    assetId = assetId,
                    title = title,
                    status = "pending",
                    adminNote = ""
                )
            ).await()
            addNotification(uid, "Review Submitted", "$title sent to operator review queue ($ticketId).")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/review_tickets/$ticketId", auth)
            Result.failure(e)
        }
    }

    suspend fun submitAssetForReview(uid: String, asset: AssetEntity): Result<Unit> {
        val safeAssetId = sanitizeId(asset.id)
        val ticketId = "REV-${UUID.randomUUID().toString().take(6).uppercase()}"
        return try {
            upsertAssetDoc(uid, safeAssetId, asset.title, asset.type, asset.content, status = "in_review")
            reviewsCol(uid).document(ticketId).set(
                reviewCreateMap(
                    stepId = null,
                    assetId = safeAssetId,
                    title = asset.title,
                    status = "pending",
                    adminNote = ""
                )
            ).await()
            addNotification(uid, "Asset Review", "${asset.title} submitted for operator review.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/review_tickets/$ticketId", auth)
            Result.failure(e)
        }
    }

    suspend fun resolveReviewTicket(
        uid: String,
        ticketId: String,
        approved: Boolean,
        adminNote: String
    ): Result<Unit> {
        val safeId = sanitizeId(ticketId)
        val path = "users/$uid/review_tickets/$safeId"
        return try {
            val ticketRef = reviewsCol(uid).document(safeId)
            val snap = ticketRef.get().await()
            val ticket = snap.toObject(ReviewTicketEntity::class.java)
                ?: return Result.success(Unit)
            val newStatus = if (approved) "approved" else "rejected"
            val note = adminNote.ifBlank {
                if (approved) "Approved by operator" else "Needs revision"
            }.take(2000)

            ticketRef.update(
                mapOf(
                    "status" to newStatus,
                    "adminNote" to note,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            ticket.stepId?.let { stepNum ->
                val stepRef = stepsCol(uid).document(stepNum.toString())
                val step = stepRef.get().await().toObject(JourneyStepEntity::class.java)
                if (step != null) {
                    stepRef.update(
                        mapOf(
                            "status" to if (approved) "approved" else "in_progress",
                            "reviewState" to if (approved) "approved" else "changes_requested",
                            "progress" to if (approved) 100 else (step.progress - 20).coerceAtLeast(25),
                            "lastOutput" to step.lastOutput,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            addNotification(
                uid,
                if (approved) "Review Approved" else "Revision Requested",
                "${ticket.title} was $newStatus."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    private suspend fun upsertAssetDoc(
        uid: String,
        id: String,
        title: String,
        type: String,
        content: String,
        status: String
    ) {
        val ref = assetsCol(uid).document(id)
        val snap = ref.get().await()
        val safeTitle = title.trim().ifBlank { "Untitled Asset" }.take(200)
        val safeType = type.trim().ifBlank { "document" }.take(80)
        val safeContent = content.take(100_000)
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "title" to safeTitle,
                    "type" to safeType,
                    "content" to safeContent,
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(assetCreateMap(safeTitle, safeType, safeContent, status)).await()
        }
    }

    // ── AI Modules & Streams ─────────────────────────────────────────────────

    fun streamModule(moduleName: String, category: String, userContext: String): Flow<String> =
        aiService.streamModuleExecution(moduleName, category, userContext)

    suspend fun recordModuleRun(
        uid: String,
        moduleId: String,
        moduleName: String,
        input: String,
        output: String
    ): Result<Unit> {
        val runId = "run-${UUID.randomUUID().toString().take(8)}"
        val path = "users/$uid/module_runs/$runId"
        return try {
            moduleRunsCol(uid).document(runId)
                .set(moduleRunCreateMap(moduleId, moduleName, input, output))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            Result.failure(e)
        }
    }

    // ── Business Fixer ───────────────────────────────────────────────────────

    suspend fun diagnoseBusinessProblem(
        problemType: String,
        description: String,
        tried: String,
        goal: String,
        budget: String,
        country: String,
        timeline: String,
        bizLink: String
    ): FixerDiagnosisResult =
        aiService.diagnoseProblem(problemType, description, tried, goal, budget, country, timeline, bizLink)

    // ── Business Blueprint Creator ───────────────────────────────────────────

    suspend fun generateAndSaveBlueprint(
        uid: String,
        idea: String,
        niche: String,
        budget: String
    ): BusinessBlueprint {
        val (bp, rawJson) = aiService.generateBlueprint(idea, niche, budget)
        val id = "BP-${UUID.randomUUID().toString().take(6).uppercase()}"
        val path = "users/$uid/blueprints/$id"
        try {
            val map = buildMap<String, Any> {
                put("businessName", bp.businessName.ifBlank { "Untitled Business" }.take(200))
                put("tagline", bp.tagline.take(400))
                if (niche.isNotBlank()) put("niche", niche.take(120))
                if (budget.isNotBlank()) put("budget", budget.take(120))
                put("jsonPayload", rawJson.take(100_000))
                put("createdAt", FieldValue.serverTimestamp())
            }
            blueprintsCol(uid).document(id).set(map).await()
            saveAssetDraft(
                uid = uid,
                id = "asset-bp-$id",
                title = "${bp.businessName} Blueprint",
                type = "business_case",
                content = "${bp.businessName} — ${bp.tagline}\nOffer: ${bp.mainOffer} (${bp.pricePoint})\nUSP: ${bp.uniqueSellingProposition}\nNext Steps:\n${bp.nextSteps.joinToString("\n• ", prefix = "• ")}"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            throw e
        }
        return bp
    }

    fun parseSavedBlueprint(jsonPayload: String): BusinessBlueprint? =
        runCatching { aiService.parseBlueprintJson(jsonPayload) }.getOrNull()

    // ── AI Chat ──────────────────────────────────────────────────────────────

    suspend fun createConversation(
        uid: String,
        modeId: String,
        title: String = "New Strategy Session"
    ): Result<ChatConversationEntity> {
        val convId = "conv-${UUID.randomUUID().toString().take(8)}"
        val path = "users/$uid/chat_conversations/$convId"
        val safeTitle = title.trim().ifBlank { "New Strategy Session" }.take(160)
        val safeMode = modeId.trim().ifBlank { "chat" }.take(40)
        return try {
            conversationsCol(uid).document(convId).set(
                mapOf(
                    "title" to safeTitle,
                    "modeId" to safeMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ChatConversationEntity(id = convId, title = safeTitle, modeId = safeMode))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateConversationMode(
        uid: String,
        conv: ChatConversationEntity,
        newModeId: String
    ): Result<Unit> {
        val safeId = sanitizeId(conv.id)
        val path = "users/$uid/chat_conversations/$safeId"
        return try {
            conversationsCol(uid).document(safeId).update(
                mapOf(
                    "title" to conv.title.ifBlank { "Strategy Session" }.take(160),
                    "modeId" to newModeId.ifBlank { "chat" }.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(uid: String, id: String): Result<Unit> {
        val safeId = sanitizeId(id)
        val path = "users/$uid/chat_conversations/$safeId"
        return try {
            val convRef = conversationsCol(uid).document(safeId)
            val msgs = convRef.collection("messages").get().await()
            if (!msgs.isEmpty) {
                val batch = db.batch()
                msgs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun addUserChatMessage(
        uid: String,
        conversationId: String,
        content: String,
        modeId: String
    ): Result<Unit> {
        val safeConvId = sanitizeId(conversationId)
        val msgId = "msg-${UUID.randomUUID().toString().take(8)}"
        val convRef = conversationsCol(uid).document(safeConvId)
        val msgPath = "users/$uid/chat_conversations/$safeConvId/messages/$msgId"
        return try {
            convRef.collection("messages").document(msgId).set(
                mapOf(
                    "role" to "user",
                    "content" to content.take(100_000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val msgs = convRef.collection("messages").limit(2).get().await()
            if (msgs.size() <= 1) {
                val newTitle = content.trim().take(36).ifBlank { "Strategy Session" }
                convRef.update(
                    mapOf(
                        "title" to newTitle,
                        "modeId" to modeId.ifBlank { "chat" }.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                convRef.update("updatedAt", FieldValue.serverTimestamp()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgPath, auth)
            Result.failure(e)
        }
    }

    suspend fun addAssistantChatMessage(
        uid: String,
        conversationId: String,
        content: String,
        modelName: String
    ): Result<Unit> {
        val safeConvId = sanitizeId(conversationId)
        val msgId = "msg-${UUID.randomUUID().toString().take(8)}"
        val msgPath = "users/$uid/chat_conversations/$safeConvId/messages/$msgId"
        return try {
            val convRef = conversationsCol(uid).document(safeConvId)
            val map = buildMap<String, Any> {
                put("role", "assistant")
                put("content", content.take(100_000))
                if (modelName.isNotBlank()) put("modelName", modelName.take(80))
                put("createdAt", FieldValue.serverTimestamp())
            }
            convRef.collection("messages").document(msgId).set(map).await()
            convRef.update("updatedAt", FieldValue.serverTimestamp()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgPath, auth)
            Result.failure(e)
        }
    }

    suspend fun getChatHistorySnapshot(uid: String, conversationId: String): List<ChatMessageEntity> {
        val safeConvId = sanitizeId(conversationId)
        val path = "users/$uid/chat_conversations/$safeConvId/messages"
        return try {
            conversationsCol(uid).document(safeConvId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { doc ->
                    doc.toObject(ChatMessageEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(conversationId = safeConvId)
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path, auth)
            emptyList()
        }
    }

    fun streamChat(
        systemPrompt: String,
        history: List<ChatMessageEntity>,
        userMessage: String
    ): Flow<String> = aiService.streamChatReply(systemPrompt, history, userMessage)

    // ── CRM (Leads & Projects) ───────────────────────────────────────────────

    suspend fun upsertLead(uid: String, lead: CrmLeadEntity): Result<Unit> {
        val safeId = sanitizeId(lead.id.ifBlank { "lead-${UUID.randomUUID().toString().take(6)}" })
        val path = "users/$uid/crm_leads/$safeId"
        return try {
            val ref = leadsCol(uid).document(safeId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val update = buildMap<String, Any> {
                    put("name", lead.name.trim().ifBlank { "Contact" }.take(160))
                    put("business", lead.business.trim().ifBlank { "Business" }.take(200))
                    put("email", lead.email.trim().take(200))
                    put("phone", lead.phone.trim().take(60))
                    put("status", lead.status)
                    put("valueUsd", lead.valueUsd.coerceIn(0, 100_000_000))
                    put("source", lead.source.trim().ifBlank { "Direct" }.take(100))
                    put("notes", lead.notes.trim().take(10_000))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(update).await()
            } else {
                ref.set(leadCreateMap(lead)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteLead(uid: String, id: String): Result<Unit> {
        val safeId = sanitizeId(id)
        val path = "users/$uid/crm_leads/$safeId"
        return try {
            leadsCol(uid).document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun upsertProject(uid: String, project: CrmProjectEntity): Result<Unit> {
        val safeId = sanitizeId(project.id.ifBlank { "proj-${UUID.randomUUID().toString().take(6)}" })
        val path = "users/$uid/crm_projects/$safeId"
        return try {
            val ref = projectsCol(uid).document(safeId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "title" to project.title.trim().ifBlank { "Project" }.take(200),
                        "client" to project.client.trim().ifBlank { "Client" }.take(160),
                        "status" to project.status,
                        "priority" to project.priority,
                        "dueDate" to project.dueDate.trim().ifBlank { "2026-06-15" }.take(40),
                        "progress" to project.progress.coerceIn(0, 100),
                        "service" to project.service.trim().ifBlank { "Launch" }.take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(projectCreateMap(project)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(uid: String, id: String): Result<Unit> {
        val safeId = sanitizeId(id)
        val path = "users/$uid/crm_projects/$safeId"
        return try {
            projectsCol(uid).document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    // ── Marketplace, Service Requests & Manual Payment Orders ────────────────

    suspend fun createServiceOrder(
        uid: String,
        serviceId: String,
        serviceName: String,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        businessName: String,
        amountUsd: Int,
        paymentMethod: String,
        paymentReference: String,
        notes: String
    ): Result<ServiceOrderEntity> {
        val orderId = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}"
        val path = "users/$uid/service_orders/$orderId"
        val order = ServiceOrderEntity(
            id = orderId,
            serviceId = serviceId.take(80),
            serviceName = serviceName.take(200),
            customerName = customerName.take(160),
            customerEmail = customerEmail.take(200),
            customerPhone = customerPhone.take(60),
            businessName = businessName.take(200),
            amountUsd = amountUsd.coerceIn(0, 10_000_000),
            paymentMethod = paymentMethod,
            paymentReference = paymentReference.take(200),
            notes = notes.take(5000),
            status = "pending_review"
        )
        return try {
            ordersCol(uid).document(orderId).set(orderCreateMap(order)).await()
            addNotification(uid, "Order Received", "$serviceName ($orderId) is pending manual review.")
            Result.success(order)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(uid: String, orderId: String, newStatus: String): Result<Unit> {
        val safeId = sanitizeId(orderId)
        val path = "users/$uid/service_orders/$safeId"
        return try {
            val ref = ordersCol(uid).document(safeId)
            val order = ref.get().await().toObject(ServiceOrderEntity::class.java)
                ?: return Result.success(Unit)
            ref.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotification(uid, "Order Updated", "${order.serviceName} ($safeId) marked as $newStatus.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    // ── Support Tickets & Replies ────────────────────────────────────────────

    suspend fun createSupportThread(
        uid: String,
        subject: String,
        category: String,
        priority: String,
        preferredContact: String,
        initialMessage: String
    ): Result<SupportThreadEntity> {
        val threadId = "ENR-${UUID.randomUUID().toString().take(5).uppercase()}"
        val path = "users/$uid/support_threads/$threadId"
        val thread = SupportThreadEntity(
            id = threadId,
            subject = subject.trim().ifBlank { "Support Request" }.take(250),
            category = category.trim().ifBlank { "other" }.take(80),
            priority = priority,
            preferredContact = preferredContact.trim().ifBlank { "email" }.take(50),
            status = "open"
        )
        return try {
            val threadRef = threadsCol(uid).document(threadId)
            threadRef.set(
                threadCreateMap(
                    thread.subject,
                    thread.category,
                    thread.priority,
                    thread.preferredContact,
                    thread.status
                )
            ).await()

            val msgId = "msg-${UUID.randomUUID().toString().take(8)}"
            threadRef.collection("messages").document(msgId)
                .set(supportMessageCreateMap("client", initialMessage.trim()))
                .await()

            addNotification(uid, "Support Ticket Created", "${thread.subject} ($threadId)")
            Result.success(thread)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun addSupportReply(
        uid: String,
        threadId: String,
        senderRole: String,
        body: String
    ): Result<Unit> {
        val safeThreadId = sanitizeId(threadId)
        val path = "users/$uid/support_threads/$safeThreadId"
        return try {
            val threadRef = threadsCol(uid).document(safeThreadId)
            val thread = threadRef.get().await().toObject(SupportThreadEntity::class.java)
                ?: return Result.success(Unit)
            val msgId = "msg-${UUID.randomUUID().toString().take(8)}"
            threadRef.collection("messages").document(msgId)
                .set(supportMessageCreateMap(senderRole, body.trim()))
                .await()
            val nextStatus = if (senderRole == "admin") "in_progress" else thread.status
            threadRef.update(
                mapOf(
                    "status" to nextStatus,
                    "priority" to thread.priority,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (senderRole == "admin") {
                addNotification(uid, "Support Reply", "Operator replied to \"${thread.subject}\".")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun resolveSupportThread(uid: String, threadId: String): Result<Unit> {
        val safeThreadId = sanitizeId(threadId)
        val path = "users/$uid/support_threads/$safeThreadId"
        return try {
            val threadRef = threadsCol(uid).document(safeThreadId)
            val thread = threadRef.get().await().toObject(SupportThreadEntity::class.java)
                ?: return Result.success(Unit)
            threadRef.update(
                mapOf(
                    "status" to "resolved",
                    "priority" to thread.priority,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    // ── Notifications ────────────────────────────────────────────────────────

    suspend fun addNotification(uid: String, title: String, body: String): Result<Unit> {
        val notifId = "notif-${UUID.randomUUID().toString().take(8)}"
        val path = "users/$uid/notifications/$notifId"
        return try {
            notificationsCol(uid).document(notifId)
                .set(notificationCreateMap(title, body, read = false))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(uid: String, id: String): Result<Unit> {
        val safeId = sanitizeId(id)
        val path = "users/$uid/notifications/$safeId"
        return try {
            notificationsCol(uid).document(safeId).update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(uid: String): Result<Unit> {
        val path = "users/$uid/notifications"
        return try {
            val unread = notificationsCol(uid).whereEqualTo("read", false).get().await()
            if (!unread.isEmpty) {
                val batch = db.batch()
                unread.documents.forEach { doc ->
                    batch.update(
                        doc.reference,
                        mapOf(
                            "read" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    // ── Map Builders (strictly aligned with firestore.rules) ─────────────────

    private fun stepCreateMap(step: JourneyStepEntity): Map<String, Any> = buildMap {
        put("stepNumber", step.stepNumber)
        put("stepKey", step.stepKey.take(50))
        put("title", step.title.take(160))
        put("description", step.description.take(500))
        put("progress", step.progress.coerceIn(0, 100))
        put("status", step.status)
        put("reviewState", step.reviewState)
        if (step.lastOutput.isNotEmpty()) put("lastOutput", step.lastOutput.take(100_000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun assetCreateMap(title: String, type: String, content: String, status: String): Map<String, Any> = mapOf(
        "title" to title.ifBlank { "Asset" }.take(200),
        "type" to type.ifBlank { "document" }.take(80),
        "content" to content.take(100_000),
        "status" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun moduleRunCreateMap(moduleId: String, moduleName: String, input: String, output: String): Map<String, Any> = mapOf(
        "moduleId" to moduleId.ifBlank { "1" }.take(50),
        "moduleName" to moduleName.ifBlank { "Module" }.take(160),
        "input" to input.take(10_000),
        "output" to output.take(100_000),
        "createdAt" to FieldValue.serverTimestamp()
    )

    private fun reviewCreateMap(
        stepId: Int?,
        assetId: String?,
        title: String,
        status: String,
        adminNote: String
    ): Map<String, Any> = buildMap {
        if (stepId != null) put("stepId", stepId)
        if (!assetId.isNullOrBlank()) put("assetId", assetId.take(128))
        put("title", title.ifBlank { "Deliverable Review" }.take(200))
        put("status", status)
        if (adminNote.isNotBlank()) put("adminNote", adminNote.take(2000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun threadCreateMap(
        subject: String,
        category: String,
        priority: String,
        preferredContact: String,
        status: String
    ): Map<String, Any> = mapOf(
        "subject" to subject.ifBlank { "Support Request" }.take(250),
        "category" to category.ifBlank { "other" }.take(80),
        "priority" to priority,
        "preferredContact" to preferredContact.ifBlank { "email" }.take(50),
        "status" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun supportMessageCreateMap(senderRole: String, body: String): Map<String, Any> = mapOf(
        "senderRole" to senderRole,
        "body" to body.ifBlank { "Message" }.take(10_000),
        "createdAt" to FieldValue.serverTimestamp()
    )

    private fun leadCreateMap(lead: CrmLeadEntity): Map<String, Any> = buildMap {
        put("name", lead.name.trim().ifBlank { "Contact" }.take(160))
        put("business", lead.business.trim().ifBlank { "Business" }.take(200))
        if (lead.email.isNotBlank()) put("email", lead.email.trim().take(200))
        if (lead.phone.isNotBlank()) put("phone", lead.phone.trim().take(60))
        put("status", lead.status)
        put("valueUsd", lead.valueUsd.coerceIn(0, 100_000_000))
        put("source", lead.source.trim().ifBlank { "Direct" }.take(100))
        if (lead.notes.isNotBlank()) put("notes", lead.notes.trim().take(10_000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun projectCreateMap(project: CrmProjectEntity): Map<String, Any> = mapOf(
        "title" to project.title.trim().ifBlank { "Project" }.take(200),
        "client" to project.client.trim().ifBlank { "Client" }.take(160),
        "status" to project.status,
        "priority" to project.priority,
        "dueDate" to project.dueDate.trim().ifBlank { "2026-06-15" }.take(40),
        "progress" to project.progress.coerceIn(0, 100),
        "service" to project.service.trim().ifBlank { "Launch" }.take(100),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun orderCreateMap(order: ServiceOrderEntity): Map<String, Any> = buildMap {
        put("serviceId", order.serviceId.ifBlank { "custom" }.take(80))
        put("serviceName", order.serviceName.ifBlank { "Service Pack" }.take(200))
        put("customerName", order.customerName.ifBlank { "Founder" }.take(160))
        put("customerEmail", order.customerEmail.ifBlank { "founder@example.com" }.take(200))
        if (order.customerPhone.isNotBlank()) put("customerPhone", order.customerPhone.take(60))
        if (order.businessName.isNotBlank()) put("businessName", order.businessName.take(200))
        put("amountUsd", order.amountUsd.coerceIn(0, 10_000_000))
        put("paymentMethod", order.paymentMethod)
        if (order.paymentReference.isNotBlank()) put("paymentReference", order.paymentReference.take(200))
        if (order.notes.isNotBlank()) put("notes", order.notes.take(5000))
        put("status", order.status)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun notificationCreateMap(title: String, body: String, read: Boolean): Map<String, Any> = mapOf(
        "title" to title.ifBlank { "Update" }.take(160),
        "body" to body.ifBlank { "Workspace updated." }.take(1000),
        "read" to read,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { UUID.randomUUID().toString() }.take(128)

    private fun stepTypeFor(stepNumber: Int): String = when (stepNumber) {
        2 -> "brand"
        3 -> "business_case"
        4 -> "website"
        5 -> "setup"
        6 -> "funding"
        7 -> "launch"
        else -> "document"
    }
}
