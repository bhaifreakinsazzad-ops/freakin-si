package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CatalogData
import com.example.data.model.CrmLeadEntity
import com.example.data.model.JourneyStepEntity
import com.example.data.model.MarketplaceListing
import com.example.data.model.ReviewTicketEntity
import com.example.data.model.ServiceOrderEntity
import com.example.ui.components.MetricPill
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreSectionHeader
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBlack
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCrimson
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NreIndigo
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreVoid

@Composable
fun CommandHomeScreen(
    steps: List<JourneyStepEntity>,
    leads: List<CrmLeadEntity>,
    reviews: List<ReviewTicketEntity>,
    orders: List<ServiceOrderEntity>,
    onNavigateToLaunchRoad: () -> Unit,
    onNavigateToFixer: () -> Unit,
    onNavigateToBuilder: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToModules: () -> Unit,
    onNavigateToRunCrm: () -> Unit,
    onNavigateToMarketplace: () -> Unit,
    onNavigateToRequests: (String?) -> Unit,
    onNavigateToPayment: (String?) -> Unit,
    onNavigateToSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressPct = if (steps.isEmpty()) 0 else steps.sumOf { it.progress } / steps.size
    val pendingReviews = reviews.count { it.status == "pending" }
    val pendingOrders = orders.count { it.status == "pending_review" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NrePanel,
                border = BorderStroke(1.dp, NreBorderGold)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_engine_1797136276536),
                        contentDescription = "Not Real Engine command visualization",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        NreBlack.copy(alpha = 0.45f),
                                        NreVoid.copy(alpha = 0.88f),
                                        NreVoid
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NreStatusBadge(label = "PRIVATE BETA READY", color = NreCyan)
                            NreStatusBadge(label = "LIVE ENGINE", color = NreSuccess)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Build. Fix. Run. Grow.\nOne Engine.",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Turn scattered ideas, broken processes, and growth bottlenecks into clear plans, service requests, CRM workflows, and Gemini-powered execution.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NreTextMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NrePrimaryButton(
                                text = "Launch Road",
                                onClick = onNavigateToLaunchRoad,
                                modifier = Modifier.weight(1f),
                                testTag = "home_launch_road_btn"
                            )
                            NreOutlinedButton(
                                text = "Run Fixer",
                                onClick = onNavigateToFixer,
                                modifier = Modifier.weight(1f),
                                accent = NreCyan.copy(alpha = 0.6f),
                                testTag = "home_run_fixer_btn"
                            )
                        }
                    }
                }
            }
        }

        // Live Metrics Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Launch",
                    value = "$progressPct%",
                    accent = NreGoldSoft,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Leads",
                    value = "${leads.size}",
                    accent = NreCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Reviews",
                    value = "$pendingReviews",
                    accent = NreIndigo,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Orders",
                    value = "$pendingOrders",
                    accent = NreSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Core Operating Modules Grid
        item {
            NreSectionHeader(
                eyebrow = "Operating Modules",
                title = "Move from idea to execution",
                subtitle = "Every module is live, connected to your local workspace and Gemini AI."
            )
        }

        item {
            val actions = listOf(
                QuickActionItem("Business Fixer", "Diagnose bottlenecks with AI", Icons.Default.Build, NreCrimson, "qa_fixer", onNavigateToFixer),
                QuickActionItem("Create Blueprint", "10-step Uncover My Gold", Icons.Default.AutoAwesome, NreGold, "qa_builder", onNavigateToBuilder),
                QuickActionItem("AI Chat Studio", "7 specialized AI modes", Icons.Default.Psychology, NreCyan, "qa_chat", onNavigateToChat),
                QuickActionItem("52 AI Modules", "Full strategy & copy library", Icons.Default.Hub, NreIndigo, "qa_modules", onNavigateToModules),
                QuickActionItem("Run / CRM", "Leads, deals & projects", Icons.AutoMirrored.Filled.TrendingUp, NreSuccess, "qa_crm", onNavigateToRunCrm),
                QuickActionItem("Marketplace", "Done-for-you execution packs", Icons.Default.Storefront, NreGoldSoft, "qa_market", onNavigateToMarketplace),
                QuickActionItem("Manual Checkout", "Honest order & ref review", Icons.Default.CreditCard, NreCyan, "qa_payment") { onNavigateToPayment(null) },
                QuickActionItem("Support Desk", "Tickets & operator follow-up", Icons.Default.SupportAgent, NreIndigo, "qa_support", onNavigateToSupport)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            QuickActionCard(item = item, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Featured Service Packs
        item {
            NreSectionHeader(
                eyebrow = "Service Offers",
                title = "Clear, request-ready growth packs",
                subtitle = "Submit a request or manual payment reference — honest review during beta."
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CatalogData.marketplaceListings.take(5), key = { it.id }) { pack ->
                    FeaturedPackCard(
                        pack = pack,
                        onRequest = { onNavigateToRequests(pack.id) },
                        onPay = { onNavigateToPayment(pack.id) }
                    )
                }
            }
        }

        // System Status & Payment Honesty Card
        item {
            NrePanelCard(accentBorder = NreCyan.copy(alpha = 0.3f)) {
                Text(
                    text = "PAYMENT HONESTY & BETA MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreCyan
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Manual Order Review Is Active",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "No fake instant checkout is shown. Submit a service request or payment reference, and operators review and confirm activation directly in the Admin Command Center.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
                Spacer(Modifier.height(10.dp))
                listOf(
                    "Live Gemini AI diagnosis, blueprints & chat",
                    "Cloud Firestore sync with instant offline support",
                    "7-Step Launch Road & 52 AI modules ready"
                ).forEach { line ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NreSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

private data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickActionCard(
    item: QuickActionItem,
    modifier: Modifier = Modifier
) {
    NrePanelCard(
        modifier = modifier.testTag(item.tag),
        accentBorder = item.accent.copy(alpha = 0.35f),
        onClick = item.onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = item.accent.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.accent,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = NreTextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = NreTextMuted,
            maxLines = 2
        )
    }
}

@Composable
private fun FeaturedPackCard(
    pack: MarketplaceListing,
    onRequest: () -> Unit,
    onPay: () -> Unit
) {
    Surface(
        modifier = Modifier.width(264.dp),
        shape = RoundedCornerShape(18.dp),
        color = NrePanel,
        border = BorderStroke(1.dp, NreBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = pack.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NreGold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NrePanelSoft,
                    border = BorderStroke(1.dp, NreBorder)
                ) {
                    Text(
                        text = pack.priceLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = NreGoldSoft,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = pack.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = pack.description,
                style = MaterialTheme.typography.bodySmall,
                color = NreTextMuted,
                minLines = 3,
                maxLines = 3
            )
            if (pack.bestFor.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Best for: ${pack.bestFor}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NreCyan
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NreOutlinedButton(
                    text = "Request",
                    onClick = onRequest,
                    modifier = Modifier.weight(1f)
                )
                NrePrimaryButton(
                    text = "Order",
                    onClick = onPay,
                    modifier = Modifier.weight(1f),
                    useCrimson = true
                )
            }
        }
    }
}
