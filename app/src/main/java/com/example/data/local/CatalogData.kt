package com.example.data.local

import com.example.data.model.AssetEntity
import com.example.data.model.ChatMode
import com.example.data.model.CrmLeadEntity
import com.example.data.model.CrmProjectEntity
import com.example.data.model.JourneyStepEntity
import com.example.data.model.LaunchZone
import com.example.data.model.MarketplaceListing
import com.example.data.model.ModuleDefinition
import com.example.data.model.ModuleRunEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PricingPlan
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.ServiceOrderEntity
import com.example.data.model.SupportMessageEntity
import com.example.data.model.SupportThreadEntity

object CatalogData {

    val launchZones: List<LaunchZone> = listOf(
        LaunchZone(1, "Idea Valley", "Raw Idea", "Turn your raw concept into a clear business direction.", 1, "Business Creation", "Consulting"),
        LaunchZone(2, "Brand Forge", "Identity & Voice", "Craft naming, tone, positioning, and visuals.", 2, "Brand", "Branding"),
        LaunchZone(3, "Business Case Bridge", "Strategy", "Define pricing, economics, and competitive plan.", 3, "Strategy", "Consulting"),
        LaunchZone(4, "Preview Studio", "Live Preview", "Generate the first customer-facing experience.", 4, "Website & Content", "Website"),
        LaunchZone(5, "U.S. Setup Gate", "Compliance", "Complete setup checklist and readiness verification.", 5, "Setup & Operations", "Business Setup"),
        LaunchZone(6, "Funding Mountain", "Capital Prep", "Build funding story, assumptions, and doc pack.", 6, "Funding", "Funding Prep"),
        LaunchZone(7, "Launch City", "Go Live", "Execute launch board, CRM, and service operations.", 7, "Launch & Management", "Launch Support"),
        LaunchZone(8, "Growth Command Center", "Scale", "Track KPI rhythm and optimize for recurring growth.", null, "Launch & Management", "Done-for-You Packages")
    )

    val moduleCatalog: List<ModuleDefinition> = listOf(
        Triple(1, "Idea Refiner", "Business Creation"),
        Triple(2, "Niche Finder", "Business Creation"),
        Triple(3, "Audience Builder", "Business Creation"),
        Triple(4, "Problem/Solution Mapper", "Business Creation"),
        Triple(5, "Offer Generator", "Business Creation"),
        Triple(6, "Business Model Builder", "Business Creation"),
        Triple(7, "Startup Roadmap Builder", "Business Creation"),
        Triple(8, "Name Generator", "Brand"),
        Triple(9, "Tagline Generator", "Brand"),
        Triple(10, "Brand Voice Builder", "Brand"),
        Triple(11, "Logo Concept Generator", "Brand"),
        Triple(12, "Color Palette Builder", "Brand"),
        Triple(13, "Social Bio Generator", "Brand"),
        Triple(14, "Brand Story Builder", "Brand"),
        Triple(15, "Business Case Generator", "Strategy"),
        Triple(16, "SWOT Analyzer", "Strategy"),
        Triple(17, "Competitor Mapper", "Strategy"),
        Triple(18, "Pricing Strategy Builder", "Strategy"),
        Triple(19, "Revenue Stream Builder", "Strategy"),
        Triple(20, "Risk Analyzer", "Strategy"),
        Triple(21, "Growth Roadmap Builder", "Strategy"),
        Triple(22, "Landing Page Copy Builder", "Website & Content"),
        Triple(23, "Website Section Generator", "Website & Content"),
        Triple(24, "Service Page Builder", "Website & Content"),
        Triple(25, "FAQ Generator", "Website & Content"),
        Triple(26, "Contact Form Builder", "Website & Content"),
        Triple(27, "Blog Idea Generator", "Website & Content"),
        Triple(28, "7-Day Content Planner", "Website & Content"),
        Triple(29, "Ad Copy Generator", "Website & Content"),
        Triple(30, "Email Sequence Builder", "Website & Content"),
        Triple(31, "LLC Checklist Builder", "Setup & Operations"),
        Triple(32, "EIN Checklist Builder", "Setup & Operations"),
        Triple(33, "License/Permit Checklist Builder", "Setup & Operations"),
        Triple(34, "Business Bank Setup Guide", "Setup & Operations"),
        Triple(35, "Bookkeeping Setup Checklist", "Setup & Operations"),
        Triple(36, "Operations SOP Builder", "Setup & Operations"),
        Triple(37, "Task Planner", "Setup & Operations"),
        Triple(38, "Document Checklist Builder", "Setup & Operations"),
        Triple(39, "Funding Readiness Scorer", "Funding"),
        Triple(40, "Startup Cost Calculator", "Funding"),
        Triple(41, "Use-of-Funds Builder", "Funding"),
        Triple(42, "Pitch Summary Generator", "Funding"),
        Triple(43, "Lender Summary Builder", "Funding"),
        Triple(44, "Projection Table Builder", "Funding"),
        Triple(45, "Funding Document Builder", "Funding"),
        Triple(46, "Launch Checklist Builder", "Launch & Management"),
        Triple(47, "Lead Tracker", "Launch & Management"),
        Triple(48, "CRM Note Assistant", "Launch & Management"),
        Triple(49, "Service Request Builder", "Launch & Management"),
        Triple(50, "Monthly Improvement Planner", "Launch & Management"),
        Triple(51, "KPI Dashboard Assistant", "Launch & Management"),
        Triple(52, "Client Update Generator", "Launch & Management")
    ).mapIndexed { idx, (id, name, cat) ->
        ModuleDefinition(
            id = id.toString(),
            name = name,
            category = cat,
            description = "$name for Not Real Engine operating system workflows.",
            status = if (idx % 8 == 0) "beta" else "ready",
            defaultUsageCount = (idx % 7) + 1
        )
    }

    val marketplaceListings: List<MarketplaceListing> = listOf(
        MarketplaceListing("growth-engine", "Starter Growth Engine", "Done-for-You Packages", "A simple launch plan with offer clarity, positioning, and 30-day execution roadmap.", "$199", 199, "New founders who need structure fast."),
        MarketplaceListing("messenger-sales", "Messenger Sales Machine", "Marketing", "Lead capture and WhatsApp/Messenger follow-up system with proven closing scripts.", "$299", 299, "Teams that need more qualified leads."),
        MarketplaceListing("booked-calls", "Booked Calls Funnel", "Launch Support", "Booking path with lead qualification, pipeline setup, and handoff steps for sales calls.", "$399", 399, "Service businesses that close on calls."),
        MarketplaceListing("creative-sprint", "Creative Sprint Pack", "Branding", "Fast copy, ad hooks, and creative direction bundle for launch or campaign support.", "$149", 149, "Founders who need assets without delay."),
        MarketplaceListing("ai-sales", "AI Sales Assistant", "Consulting", "AI-assisted follow-up and lead qualification workflow for sales support.", "$249", 249, "Businesses wanting a cleaner sales process."),
        MarketplaceListing("l1", "Done-For-You Launch Blueprint", "Done-for-You Packages", "Operator team builds and launches complete funnel, offer, and CRM pipeline.", "$1,999", 1999, "Operators wanting turnkey execution."),
        MarketplaceListing("l2", "Funding Prep Intensive", "Funding Prep", "Readiness audit, startup cost breakdown, and lender pack support.", "$599", 599, "Founders preparing capital requests."),
        MarketplaceListing("l3", "Brand Sprint", "Branding", "Name, positioning, brand voice, and visual direction delivered in 72h.", "$399", 399, "Founders launching a new brand."),
        MarketplaceListing("l4", "Website Launch Pack", "Website", "Conversion-focused landing page copy, CTA structure, and analytics setup.", "$799", 799, "Businesses needing a high-converting site.")
    )

    val pricingPlans: List<PricingPlan> = listOf(
        PricingPlan("starter", "Starter", "$49/mo", false, listOf("Idea Generator", "Brand Builder", "Basic AI Modules", "Client Dashboard")),
        PricingPlan("growth", "Growth", "$149/mo", false, listOf("Business Case", "Website Preview", "All 52 AI Modules", "Support Requests", "Asset Vault")),
        PricingPlan("pro", "Pro", "$299/mo", true, listOf("U.S. Setup Guidance", "Funding Prep", "Launch Management", "Priority Admin Review", "Full AI Operating Engine")),
        PricingPlan("elite", "Elite / Done-For-You", "$999/mo", false, listOf("Dedicated Operator Support", "Priority Review", "Custom Build Support", "Hands-On Launch Assistance"))
    )

    val chatModes: List<ChatMode> = listOf(
        ChatMode("chat", "General Chat", 0xFFFFB628, "You are Not Real Engine AI, a helpful and direct business operating assistant. Give clear, actionable guidance tailored to founders and business owners."),
        ChatMode("strategist", "Strategist", 0xFF22D3EE, "You are Not Real Engine's Chief Business Strategist. Help founders clarify offers, pricing, go-to-market funnels, and operational bottlenecks with crisp structured advice."),
        ChatMode("code", "Code", 0xFF8B5CF6, "You are Not Real Engine in Code Mode. Write clean, efficient, well-commented code and explain architecture clearly."),
        ChatMode("creative", "Creative", 0xFFEC4899, "You are Not Real Engine in Creative Mode. Craft compelling ad hooks, brand stories, headlines, and campaign angles."),
        ChatMode("math", "Math & Finance", 0xFF10B981, "You are Not Real Engine in Math & Finance Mode. Break down unit economics, margins, pricing models, and financial projections step-by-step."),
        ChatMode("translate", "Translate", 0xFF3B82F6, "You are Not Real Engine in Translate Mode. Provide natural, accurate translations and explain cultural or business nuances."),
        ChatMode("write", "Write", 0xFFF59E0B, "You are Not Real Engine in Write Mode. Help draft persuasive emails, landing pages, SOPs, and executive summaries.")
    )

    val fixerProblemTypes: List<Pair<String, String>> = listOf(
        "no_sales" to "No Sales / Low Revenue",
        "no_traffic" to "No Traffic / Visibility",
        "operations" to "Operations / Workflow",
        "product" to "Product / Service Issues",
        "team" to "Team / Hiring Problems",
        "funding" to "Funding / Capital",
        "branding" to "Brand / Positioning",
        "tech" to "Tech / Systems",
        "other" to "Something Else"
    )

    val initialSteps: List<JourneyStepEntity> = listOf(
        JourneyStepEntity(id = "1", stepNumber = 1, stepKey = "idea", title = "Idea Generator", description = "Refine raw idea into business direction.", progress = 100, status = "approved", reviewState = "approved", lastOutput = "Core offer validated: Guided AI business launch operating system for SMB owners."),
        JourneyStepEntity(id = "2", stepNumber = 2, stepKey = "brand", title = "Brand Builder", description = "Name, voice, palette and positioning.", progress = 78, status = "review", reviewState = "submitted", lastOutput = "Positioning: Direct, execution-first operating engine with obsidian, crimson, and gold brand language."),
        JourneyStepEntity(id = "3", stepNumber = 3, stepKey = "case", title = "Business Case", description = "Offer, pricing, SWOT and roadmap.", progress = 46, status = "in_progress", reviewState = "none", lastOutput = "Drafted tiered service packs ($149 - $1,999) + recurring operating subscriptions."),
        JourneyStepEntity(id = "4", stepNumber = 4, stepKey = "preview", title = "Live Preview", description = "Website and content preview.", progress = 12, status = "in_progress", reviewState = "none"),
        JourneyStepEntity(id = "5", stepNumber = 5, stepKey = "setup", title = "U.S. Setup", description = "Checklist and compliance readiness.", progress = 0, status = "not_started", reviewState = "none"),
        JourneyStepEntity(id = "6", stepNumber = 6, stepKey = "funding", title = "Funding Prep", description = "Readiness, assumptions and funding docs.", progress = 0, status = "not_started", reviewState = "none"),
        JourneyStepEntity(id = "7", stepNumber = 7, stepKey = "launch", title = "Launch & Manage", description = "Launch board, CRM, KPI, support.", progress = 0, status = "not_started", reviewState = "none")
    )

    val initialAssets: List<AssetEntity> = listOf(
        AssetEntity(id = "a1", title = "Brand Kit v2", type = "brand", content = "Brand voice: Direct, practical, no fluff.\nPalette: Obsidian #08080B, Crimson #B5121B, Gold #C9A449.\nPositioning: Build. Fix. Run. Grow. One Engine.", status = "approved"),
        AssetEntity(id = "a2", title = "Business Case Draft", type = "business_case", content = "Core Offer: Starter Growth Engine ($199) + Booked Calls Funnel ($399).\nTarget: American small business owners, agencies, and local service operators.\n90-Day Goal: 25 active beta clients.", status = "in_review"),
        AssetEntity(id = "a3", title = "Funding Snapshot", type = "funding", content = "Readiness Score: 61/100.\nBootstrapped MVP with manual order review active before automated billing rollout.", status = "draft")
    )

    val initialReviews: List<ReviewTicketEntity> = listOf(
        ReviewTicketEntity(id = "r1", stepId = 2, assetId = "a2", title = "Brand Builder & Business Case Draft", status = "pending")
    )

    val initialThreads: List<SupportThreadEntity> = listOf(
        SupportThreadEntity(id = "s1", subject = "Need help choosing setup state", category = "business-problem", priority = "high", preferredContact = "email", status = "in_progress")
    )

    val initialMessages: List<SupportMessageEntity> = listOf(
        SupportMessageEntity(id = "m1", threadId = "s1", senderRole = "client", body = "Which state is better for launching our service-led LLC?"),
        SupportMessageEntity(id = "m2", threadId = "s1", senderRole = "admin", body = "We added a state comparison checklist inside your U.S. Setup step (Step 5).")
    )

    val initialLeads: List<CrmLeadEntity> = listOf(
        CrmLeadEntity(id = "lead-1", name = "Sarah M.", business = "Bloom Candles", email = "sarah@bloomco.com", phone = "+1 555 0101", status = "active", valueUsd = 2400, source = "Referral", notes = "Needs brand kit + website"),
        CrmLeadEntity(id = "lead-2", name = "Rahim A.", business = "SwiftDelivery BD", email = "rahim@swift.com.bd", phone = "+880 171 0001", status = "pending", valueUsd = 800, source = "Marketplace", notes = "Interested in ads package"),
        CrmLeadEntity(id = "lead-3", name = "Marcus J.", business = "FitPro Studio", email = "marcus@fitpro.io", phone = "+1 555 0202", status = "completed", valueUsd = 5000, source = "Direct", notes = "Full launch done — follow up Q2"),
        CrmLeadEntity(id = "lead-4", name = "Nadia K.", business = "LegalEase", email = "nadia@legalease.co", phone = "+44 7700 0001", status = "active", valueUsd = 3200, source = "Instagram", notes = "Phase 2 scope in discussion")
    )

    val initialProjects: List<CrmProjectEntity> = listOf(
        CrmProjectEntity(id = "proj-crm-1", title = "Brand Identity — Bloom Candles", client = "Sarah M.", status = "active", priority = "high", dueDate = "2026-05-25", progress = 65, service = "Design"),
        CrmProjectEntity(id = "proj-crm-2", title = "Facebook Ad Campaign", client = "Rahim A.", status = "pending", priority = "medium", dueDate = "2026-06-01", progress = 10, service = "Ads"),
        CrmProjectEntity(id = "proj-crm-3", title = "Website + SEO", client = "Nadia K.", status = "active", priority = "high", dueDate = "2026-05-20", progress = 45, service = "Web")
    )

    val initialOrders: List<ServiceOrderEntity> = listOf(
        ServiceOrderEntity(id = "ORD-8421", serviceId = "growth-engine", serviceName = "Starter Growth Engine", customerName = "Sarah M.", customerEmail = "sarah@bloomco.com", customerPhone = "+1 555 0101", businessName = "Bloom Candles", amountUsd = 199, paymentMethod = "manual", paymentReference = "REF-BETA-01", notes = "Need launch plan and positioning review", status = "pending_review")
    )

    val initialNotifications: List<NotificationEntity> = listOf(
        NotificationEntity(id = "n1", title = "Review Submitted", body = "Brand Builder assets submitted for operator review.", read = false),
        NotificationEntity(id = "n2", title = "Support Reply", body = "Operator replied to your U.S. setup request.", read = false)
    )

    val initialRuns: List<ModuleRunEntity> = moduleCatalog.take(5).map { mod ->
        ModuleRunEntity(
            id = "run-seed-${mod.id}",
            moduleId = mod.id,
            moduleName = mod.name,
            input = "Generate initial ${mod.name} output for Not Real Engine beta launch.",
            output = "${mod.name} Summary:\n• Clarify ideal customer profile and core bottleneck.\n• Package a clear entry offer with measurable outcome.\n• Sync next milestone to Launch Road."
        )
    }
}
