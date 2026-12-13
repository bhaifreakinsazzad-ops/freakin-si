package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogData
import com.example.data.model.MarketplaceListing
import com.example.data.model.ServiceOrderEntity
import com.example.ui.components.NreOutlinedButton
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NrePrimaryButton
import com.example.ui.components.NreSectionHeader
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanelSoft
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted

@Composable
fun MarketplaceScreen(
    onRequestService: (MarketplaceListing) -> Unit,
    onManualCheckout: (MarketplaceListing) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val categories = remember {
        listOf("All") + CatalogData.marketplaceListings.map { it.category }.distinct()
    }
    val filtered = remember(searchQuery, selectedCategory) {
        CatalogData.marketplaceListings.filter { item ->
            val okCat = selectedCategory == "All" || item.category == selectedCategory
            val okQuery = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            okCat && okQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = "Service Marketplace",
                title = "Execution & Growth Packs",
                subtitle = "Pair AI workflows with structured service packs or manual operator delivery."
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NreTextMuted) },
                label = { Text("Search packs, funnels, brand sprints...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marketplace_search_input")
            )
        }

        item {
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

        items(filtered, key = { it.id }) { listing ->
            NrePanelCard(accentBorder = NreBorderGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(listing.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = NreGold)
                        Spacer(Modifier.height(4.dp))
                        Text(listing.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NrePanelSoft,
                        border = BorderStroke(1.dp, NreBorder)
                    ) {
                        Text(
                            text = listing.priceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = NreGoldSoft,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(listing.description, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                if (listing.bestFor.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Best for: ${listing.bestFor}", style = MaterialTheme.typography.labelMedium, color = NreCyan)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NreOutlinedButton(
                        text = "Request Scope",
                        onClick = { onRequestService(listing) },
                        modifier = Modifier.weight(1f),
                        testTag = "market_req_${listing.id}"
                    )
                    NrePrimaryButton(
                        text = "Manual Order",
                        onClick = { onManualCheckout(listing) },
                        modifier = Modifier.weight(1f),
                        useCrimson = true,
                        testTag = "market_order_${listing.id}"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualPaymentOrdersScreen(
    preselectedPackId: String?,
    isRequestMode: Boolean,
    orders: List<ServiceOrderEntity>,
    onSubmitOrder: (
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
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val packs = CatalogData.marketplaceListings
    var selectedPackId by rememberSaveable(preselectedPackId) {
        mutableStateOf(preselectedPackId ?: packs.first().id)
    }
    var customerName by rememberSaveable { mutableStateOf("") }
    var customerEmail by rememberSaveable { mutableStateOf("") }
    var customerPhone by rememberSaveable { mutableStateOf("") }
    var businessName by rememberSaveable { mutableStateOf("") }
    var paymentMethod by rememberSaveable { mutableStateOf(if (isRequestMode) "manual" else "bkash") }
    var paymentReference by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var lastOrder by remember { mutableStateOf<ServiceOrderEntity?>(null) }

    val activePack = packs.find { it.id == selectedPackId } ?: packs.first()
    val paymentMethods = listOf(
        "manual" to "Manual Invoice",
        "bkash" to "bKash",
        "nagad" to "Nagad",
        "bank_transfer" to "Bank Transfer"
    )
    val canSubmit = customerName.isNotBlank() && customerEmail.isNotBlank()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NreSectionHeader(
                eyebrow = if (isRequestMode) "Service Request Intake" else "Manual Payment & Order Review",
                title = if (isRequestMode) "Request Custom Execution" else "Beta Manual Order Checkout",
                subtitle = "Submit your service request or payment reference. Operators verify and activate orders manually."
            )
        }

        if (lastOrder != null) {
            val confirmed = lastOrder!!
            item {
                NrePanelCard(accentBorder = NreSuccess.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NreSuccess, modifier = Modifier.size(22.dp))
                        Text("Order Received · ${confirmed.id}", style = MaterialTheme.typography.titleLarge, color = NreSuccess)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${confirmed.serviceName} (${confirmed.priceLabelFallback()}) is queued as PENDING REVIEW. An operator will verify your reference and follow up shortly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    NreOutlinedButton(
                        text = "Submit Another Order",
                        onClick = { lastOrder = null },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            NrePanelCard(accentBorder = NreCyan.copy(alpha = 0.35f)) {
                Text("HONEST BETA BILLING NOTICE", style = MaterialTheme.typography.labelSmall, color = NreCyan)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Card processing is disabled during private beta. Submit an order request or transfer reference below — zero fake charges.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NreTextMuted
                )
            }
        }

        item {
            NrePanelCard {
                Text("1. Select Service Pack", style = MaterialTheme.typography.titleMedium, color = NreGoldSoft)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(packs, key = { it.id }) { pack ->
                        FilterChip(
                            selected = selectedPackId == pack.id,
                            onClick = { selectedPackId = pack.id },
                            label = { Text("${pack.title} (${pack.priceLabel})") }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NrePanelSoft,
                    border = BorderStroke(1.dp, NreBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(activePack.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(activePack.description, style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                        Spacer(Modifier.height(4.dp))
                        Text("Estimated Pack Fee: ${activePack.priceLabel}", style = MaterialTheme.typography.labelLarge, color = NreGoldSoft)
                    }
                }
            }
        }

        item {
            NrePanelCard {
                Text("2. Founder & Payment Details", style = MaterialTheme.typography.titleMedium, color = NreGoldSoft)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Your Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customerEmail,
                    onValueChange = { customerEmail = it },
                    label = { Text("Email Address *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Phone / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Business Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Payment Preference", style = MaterialTheme.typography.labelMedium, color = NreTextMuted)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentMethods.forEach { (id, label) ->
                        FilterChip(
                            selected = paymentMethod == id,
                            onClick = { paymentMethod = id },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = paymentReference,
                    onValueChange = { paymentReference = it },
                    label = { Text("Payment Reference / Transaction ID (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Scope Notes / Launch Priorities") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                NrePrimaryButton(
                    text = if (isRequestMode) "Submit Service Request" else "Submit Order for Manual Review",
                    enabled = canSubmit,
                    onClick = {
                        onSubmitOrder(
                            activePack.id,
                            activePack.title,
                            customerName.trim(),
                            customerEmail.trim(),
                            customerPhone.trim(),
                            businessName.trim(),
                            activePack.amountUsd,
                            paymentMethod,
                            paymentReference.trim(),
                            notes.trim()
                        ) { created ->
                            lastOrder = created
                            paymentReference = ""
                            notes = ""
                        }
                    },
                    useCrimson = true,
                    testTag = "submit_order_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text("Order Queue (${orders.size})", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        items(orders, key = { it.id }) { order ->
            NrePanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${order.serviceName} · $${order.amountUsd}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${order.id} · ${order.customerName} (${order.paymentMethod})", style = MaterialTheme.typography.bodySmall, color = NreTextMuted)
                    }
                    NreStatusBadge(label = order.status)
                }
                if (order.paymentReference.isNotBlank() || order.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        listOfNotNull(
                            order.paymentReference.takeIf { it.isNotBlank() }?.let { "Ref: $it" },
                            order.notes.takeIf { it.isNotBlank() }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = NreCyan
                    )
                }
            }
        }
    }
}

private fun ServiceOrderEntity.priceLabelFallback(): String = "$$amountUsd"
