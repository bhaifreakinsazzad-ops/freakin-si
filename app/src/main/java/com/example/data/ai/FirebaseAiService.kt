package com.example.data.ai

import android.util.Log
import com.example.data.model.BlueprintPhase
import com.example.data.model.BusinessBlueprint
import com.example.data.model.ChatMessageEntity
import com.example.data.model.FixerDiagnosisResult
import com.example.data.model.LandingFeature
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FirebaseAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class FirebaseAiService {

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // ── General & Module Streaming Model ─────────────────────────────────────

    private val primaryTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    fun streamModuleExecution(
        moduleName: String,
        moduleCategory: String,
        userContext: String
    ): Flow<String> = flow {
        val prompt = """
            You are Not Real Engine's Business Operating AI running the module "$moduleName" (Category: $moduleCategory).
            
            User Project Context:
            $userContext
            
            Provide a structured, immediately actionable output for this business owner with:
            1. Executive Summary
            2. Tailored Strategy & Deliverables
            3. Top 3 Immediate Action Steps
            Keep it direct, concrete, and tailored to the user's context.
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }
    }

    fun streamChatReply(
        systemPrompt: String,
        history: List<ChatMessageEntity>,
        userMessage: String
    ): Flow<String> = flow {
        val primaryChatModel = Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
        val fallbackChatModel = Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )

        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            content(role = if (msg.role == "user") "user" else "model") {
                text(msg.content)
            }
        }

        val accumulated = StringBuilder()
        runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            accumulated.clear()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI returned an empty reply.")
        }
    }

    // ── Business Fixer Structured Diagnosis ──────────────────────────────────

    private val fixerSchema = Schema.obj(
        properties = mapOf(
            "diagnosis" to Schema.string(description = "Clear statement of the core business problem"),
            "rootCause" to Schema.string(description = "Underlying structural or strategic root cause"),
            "fixStrategy" to Schema.array(
                items = Schema.string(),
                description = "5 to 7 specific, actionable steps to resolve the issue"
            ),
            "priorityActions" to Schema.array(
                items = Schema.string(),
                description = "Top 3 immediate actions to take this week"
            ),
            "recommendedTools" to Schema.array(
                items = Schema.string(),
                description = "Specific tools or platforms that help execute the fix"
            ),
            "executionPlan" to Schema.string(description = "Week-by-week 30-day execution plan"),
            "estimatedTimeline" to Schema.string(description = "Realistic timeline to see measurable results")
        )
    )

    private fun fixerConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = fixerSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryFixerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = content {
                text("You are Not Real Engine's Business Fixer AI. Diagnose real business bottlenecks directly and practically with zero generic fluff.")
            },
            generationConfig = fixerConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackFixerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = content {
                text("You are Not Real Engine's Business Fixer AI. Diagnose real business bottlenecks directly and practically with zero generic fluff.")
            },
            generationConfig = fixerConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun diagnoseProblem(
        problemType: String,
        description: String,
        tried: String,
        goal: String,
        budget: String,
        country: String,
        timeline: String,
        bizLink: String
    ): FixerDiagnosisResult {
        val prompt = """
            Business Problem Submission:
            Problem Type: $problemType
            Description: $description
            Already Tried: ${tried.ifBlank { "Not specified" }}
            Goal: ${goal.ifBlank { "Not specified" }}
            Budget: ${budget.ifBlank { "Not specified" }}
            Market / Country: ${country.ifBlank { "United States" }}
            Timeline: ${timeline.ifBlank { "Not specified" }}
            Business Link / Context: ${bizLink.ifBlank { "Not specified" }}
        """.trimIndent()

        val jsonString = runWithFallback(primaryFixerModel, fallbackFixerModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Fixer returned an empty diagnosis.")
        }

        val json = JSONObject(jsonString)
        return FixerDiagnosisResult(
            diagnosis = json.getString("diagnosis"),
            rootCause = json.getString("rootCause"),
            fixStrategy = json.getJSONArray("fixStrategy").toStringList(),
            priorityActions = json.getJSONArray("priorityActions").toStringList(),
            recommendedTools = json.getJSONArray("recommendedTools").toStringList(),
            executionPlan = json.getString("executionPlan"),
            estimatedTimeline = json.getString("estimatedTimeline")
        )
    }

    // ── Business Blueprint Structured Generator ──────────────────────────────

    private val blueprintSchema = Schema.obj(
        properties = mapOf(
            "businessName" to Schema.string(),
            "tagline" to Schema.string(),
            "modelType" to Schema.string(),
            "modelDescription" to Schema.string(),
            "revenueStreams" to Schema.array(items = Schema.string()),
            "estimatedMonthlyRevenue" to Schema.string(),
            "timeToFirstRevenue" to Schema.string(),
            "positioning" to Schema.string(),
            "tone" to Schema.string(),
            "colorPalette" to Schema.array(items = Schema.string()),
            "uniqueSellingProposition" to Schema.string(),
            "mainOffer" to Schema.string(),
            "pricePoint" to Schema.string(),
            "upsells" to Schema.array(items = Schema.string()),
            "guaranteeOrHook" to Schema.string(),
            "landingHeadline" to Schema.string(),
            "landingSubheadline" to Schema.string(),
            "landingHeroDescription" to Schema.string(),
            "landingFeatures" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(),
                        "description" to Schema.string()
                    )
                )
            ),
            "landingCta" to Schema.string(),
            "landingSocialProof" to Schema.string(),
            "adHooks" to Schema.array(items = Schema.string()),
            "adCopy" to Schema.string(),
            "adTargeting" to Schema.string(),
            "estimatedCpc" to Schema.string(),
            "phase1" to Schema.obj(
                properties = mapOf(
                    "timeline" to Schema.string(),
                    "action" to Schema.string(),
                    "expectedRevenue" to Schema.string()
                )
            ),
            "phase2" to Schema.obj(
                properties = mapOf(
                    "timeline" to Schema.string(),
                    "action" to Schema.string(),
                    "expectedRevenue" to Schema.string()
                )
            ),
            "phase3" to Schema.obj(
                properties = mapOf(
                    "timeline" to Schema.string(),
                    "action" to Schema.string(),
                    "expectedRevenue" to Schema.string()
                )
            ),
            "marketSize" to Schema.string(),
            "competition" to Schema.string(),
            "trend" to Schema.string(),
            "keyCompetitors" to Schema.array(items = Schema.string()),
            "nextSteps" to Schema.array(items = Schema.string())
        )
    )

    private fun blueprintConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = blueprintSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBlueprintModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = content {
                text("You are Not Real Engine's Elite Business Architect. Create hyper-specific, execution-ready business blueprints tailored to the user's exact idea, niche, and budget.")
            },
            generationConfig = blueprintConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackBlueprintModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = content {
                text("You are Not Real Engine's Elite Business Architect. Create hyper-specific, execution-ready business blueprints tailored to the user's exact idea, niche, and budget.")
            },
            generationConfig = blueprintConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun generateBlueprint(
        idea: String,
        niche: String,
        budget: String
    ): Pair<BusinessBlueprint, String> {
        val prompt = """
            Generate a complete, actionable business blueprint for:
            Business Idea: $idea
            Niche / Category: ${niche.ifBlank { "General Digital / Service Business" }}
            Startup Budget: ${budget.ifBlank { "Bootstrap / Under $500" }}
            Market: United States & Global Remote
        """.trimIndent()

        val jsonString = runWithFallback(primaryBlueprintModel, fallbackBlueprintModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Blueprint generator returned an empty response.")
        }

        return parseBlueprintJson(jsonString) to jsonString
    }

    fun parseBlueprintJson(jsonString: String): BusinessBlueprint {
        val json = JSONObject(jsonString)
        fun parsePhase(key: String): BlueprintPhase {
            val obj = json.getJSONObject(key)
            return BlueprintPhase(
                timeline = obj.optString("timeline"),
                action = obj.optString("action"),
                expectedRevenue = obj.optString("expectedRevenue")
            )
        }
        val featuresArr = json.getJSONArray("landingFeatures")
        val features = (0 until featuresArr.length()).map { idx ->
            val f = featuresArr.getJSONObject(idx)
            LandingFeature(f.optString("title"), f.optString("description"))
        }

        return BusinessBlueprint(
            businessName = json.optString("businessName"),
            tagline = json.optString("tagline"),
            modelType = json.optString("modelType"),
            modelDescription = json.optString("modelDescription"),
            revenueStreams = json.getJSONArray("revenueStreams").toStringList(),
            estimatedMonthlyRevenue = json.optString("estimatedMonthlyRevenue"),
            timeToFirstRevenue = json.optString("timeToFirstRevenue"),
            positioning = json.optString("positioning"),
            tone = json.optString("tone"),
            colorPalette = json.getJSONArray("colorPalette").toStringList(),
            uniqueSellingProposition = json.optString("uniqueSellingProposition"),
            mainOffer = json.optString("mainOffer"),
            pricePoint = json.optString("pricePoint"),
            upsells = json.getJSONArray("upsells").toStringList(),
            guaranteeOrHook = json.optString("guaranteeOrHook"),
            landingHeadline = json.optString("landingHeadline"),
            landingSubheadline = json.optString("landingSubheadline"),
            landingHeroDescription = json.optString("landingHeroDescription"),
            landingFeatures = features,
            landingCta = json.optString("landingCta"),
            landingSocialProof = json.optString("landingSocialProof"),
            adHooks = json.getJSONArray("adHooks").toStringList(),
            adCopy = json.optString("adCopy"),
            adTargeting = json.optString("adTargeting"),
            estimatedCpc = json.optString("estimatedCpc"),
            phase1 = parsePhase("phase1"),
            phase2 = parsePhase("phase2"),
            phase3 = parsePhase("phase3"),
            marketSize = json.optString("marketSize"),
            competition = json.optString("competition"),
            trend = json.optString("trend"),
            keyCompetitors = json.getJSONArray("keyCompetitors").toStringList(),
            nextSteps = json.getJSONArray("nextSteps").toStringList()
        )
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { optString(it) }
}
