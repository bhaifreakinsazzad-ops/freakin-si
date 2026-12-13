package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val label: String) {
    CLIENT("Client / Owner"),
    ADMIN("Admin / Operator"),
    SUPER_ADMIN("Super Admin")
}

@Keep
@IgnoreExtraProperties
data class UserProfileEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JourneyStepEntity(
    @DocumentId val id: String = "",
    val stepNumber: Int = 1,
    val stepKey: String = "",
    val title: String = "",
    val description: String = "",
    val progress: Int = 0,
    val status: String = "not_started", // not_started, in_progress, review, approved
    val reviewState: String = "none", // none, submitted, changes_requested, approved
    val lastOutput: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssetEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val type: String = "", // brand, business_case, website, setup, funding, launch, document
    val content: String = "",
    val status: String = "draft", // draft, in_review, approved
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModuleRunEntity(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val moduleName: String = "",
    val input: String = "",
    val output: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReviewTicketEntity(
    @DocumentId val id: String = "",
    val stepId: Int? = null,
    val assetId: String? = null,
    val title: String = "",
    val status: String = "pending", // pending, approved, rejected
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportThreadEntity(
    @DocumentId val id: String = "",
    val subject: String = "",
    val category: String = "",
    val priority: String = "medium", // low, medium, high, urgent
    val preferredContact: String = "email",
    val status: String = "open", // open, in_progress, resolved
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportMessageEntity(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val senderRole: String = "client", // client, admin
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CrmLeadEntity(
    @DocumentId val id: String = "",
    val name: String = "",
    val business: String = "",
    val email: String = "",
    val phone: String = "",
    val status: String = "active", // active, pending, completed, paused
    val valueUsd: Int = 0,
    val source: String = "Direct",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CrmProjectEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val client: String = "",
    val status: String = "active", // active, pending, completed, paused
    val priority: String = "medium", // high, medium, low
    val dueDate: String = "",
    val progress: Int = 0,
    val service: String = "Launch",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceOrderEntity(
    @DocumentId val id: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val businessName: String = "",
    val amountUsd: Int = 0,
    val paymentMethod: String = "manual", // manual, bkash, nagad, bank_transfer
    val paymentReference: String = "",
    val notes: String = "",
    val status: String = "pending_review", // pending_review, approved, in_progress, completed
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatConversationEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val modeId: String = "chat",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageEntity(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val role: String = "user", // user, assistant
    val content: String = "",
    val modelName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlueprintEntity(
    @DocumentId val id: String = "",
    val businessName: String = "",
    val tagline: String = "",
    val niche: String = "",
    val budget: String = "",
    val jsonPayload: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class ModuleDefinition(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val status: String = "ready",
    val defaultUsageCount: Int = 1
)

data class LaunchZone(
    val id: Int,
    val label: String,
    val subtitle: String,
    val mission: String,
    val stepId: Int?,
    val category: String,
    val listingCategory: String
)

data class MarketplaceListing(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val priceLabel: String,
    val amountUsd: Int,
    val bestFor: String = ""
)

data class PricingPlan(
    val id: String,
    val name: String,
    val price: String,
    val highlighted: Boolean,
    val features: List<String>
)

data class ChatMode(
    val id: String,
    val label: String,
    val colorHex: Long,
    val systemPrompt: String
)

data class FixerDiagnosisResult(
    val diagnosis: String,
    val rootCause: String,
    val fixStrategy: List<String>,
    val priorityActions: List<String>,
    val recommendedTools: List<String>,
    val executionPlan: String,
    val estimatedTimeline: String
)

data class BlueprintPhase(
    val timeline: String,
    val action: String,
    val expectedRevenue: String
)

data class LandingFeature(
    val title: String,
    val description: String
)

data class BusinessBlueprint(
    val businessName: String,
    val tagline: String,
    val modelType: String,
    val modelDescription: String,
    val revenueStreams: List<String>,
    val estimatedMonthlyRevenue: String,
    val timeToFirstRevenue: String,
    val positioning: String,
    val tone: String,
    val colorPalette: List<String>,
    val uniqueSellingProposition: String,
    val mainOffer: String,
    val pricePoint: String,
    val upsells: List<String>,
    val guaranteeOrHook: String,
    val landingHeadline: String,
    val landingSubheadline: String,
    val landingHeroDescription: String,
    val landingFeatures: List<LandingFeature>,
    val landingCta: String,
    val landingSocialProof: String,
    val adHooks: List<String>,
    val adCopy: String,
    val adTargeting: String,
    val estimatedCpc: String,
    val phase1: BlueprintPhase,
    val phase2: BlueprintPhase,
    val phase3: BlueprintPhase,
    val marketSize: String,
    val competition: String,
    val trend: String,
    val keyCompetitors: List<String>,
    val nextSteps: List<String>
)
