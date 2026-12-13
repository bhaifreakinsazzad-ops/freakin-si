# Not Real Engine (Android)

**Build. Fix. Run. Grow. One Engine.**

Native Android application rewritten in **Kotlin** and **Jetpack Compose (Material 3)**, powered by **Firebase AI Logic (Gemini)** and local **Room** persistence.

## Features
- **Command Center**: Hero overview, live workspace metrics, quick-launch operating cards, featured service packs, and beta manual billing notice.
- **Launch Road (7-Step Journey)**: 8 progressive launch zones from Idea Valley to Growth Command Center, with a Zone Workspace sheet for streaming AI generation, saving drafts, and submitting deliverables for review.
- **AI Studio**:
  - **Business Fixer**: Structured bottleneck diagnosis across 9 problem categories with root cause, fix strategy, priority actions, tools, and execution timeline.
  - **Business Blueprint Creator**: Generates a full business model, brand palette/positioning, offer architecture, landing page copy, ad creatives, and 3-phase monetization roadmap.
  - **AI Chat Studio**: Multi-conversation streaming assistant with 7 specialized modes (General Chat, Strategist, Code, Creative, Math & Finance, Translate, Write).
  - **52 AI Modules Library**: Categorized searchable catalog of 52 execution tools that sync results into the Asset Vault and Launch Road.
- **Run / Operations CRM**: Leads and delivery projects pipeline with search, status filters, progress tracking, and full CRUD dialogs.
- **Marketplace, Service Requests & Manual Checkout**: Curated execution packs, service intake, and manual beta order review (`pending_review` workflow).
- **Support Center, Asset Vault & Pricing Tiers**: Priority support tickets with reply threads, exportable/reviewable assets, and Starter–Elite plan requests.
- **Admin Command Center & Role Switcher**: Switch between Client, Admin/Operator, and Super Admin views to approve deliverables, verify manual orders, and reply to support tickets.

## Tech Stack
- Kotlin, Jetpack Compose, Material 3 (Obsidian, Crimson & Gold theme)
- Navigation Compose & Adaptive Window Layout (`NavigationBar` / `NavigationRail`)
- Room Database (`AppDatabase`) with KSP
- Firebase AI Logic (`Firebase.ai`) + Firebase App Check
