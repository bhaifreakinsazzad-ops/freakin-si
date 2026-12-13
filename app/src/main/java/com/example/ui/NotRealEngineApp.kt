package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.UserRole
import com.example.ui.components.CommandPaletteDialog
import com.example.ui.components.ErrorBanner
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.RoleSwitcherDialog
import com.example.ui.screens.AdminCommandCenterScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AssetsVaultScreen
import com.example.ui.screens.BlueprintBuilderScreen
import com.example.ui.screens.BusinessFixerScreen
import com.example.ui.screens.CommandHomeScreen
import com.example.ui.screens.LaunchRoadScreen
import com.example.ui.screens.ManualPaymentOrdersScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.ModuleLibraryScreen
import com.example.ui.screens.OpsHubScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.screens.RunCrmScreen
import com.example.ui.screens.SupportCenterScreen
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreCharcoal
import com.example.ui.theme.NreCrimson
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreVoid
import com.google.firebase.auth.FirebaseUser

object NreRoutes {
    const val COMMAND = "command"
    const val LAUNCH_ROAD = "launch_road"
    const val AI_STUDIO = "ai_studio?tab={tab}"
    const val RUN_CRM = "run_crm"
    const val OPS_HUB = "ops_hub"
    const val MARKETPLACE = "marketplace"
    const val REQUESTS = "requests?packId={packId}"
    const val PAYMENT = "payment?packId={packId}"
    const val SUPPORT = "support"
    const val ASSETS = "assets"
    const val PRICING = "pricing"
    const val MODULES = "modules"
    const val ADMIN = "admin"

    fun aiStudio(tab: Int = 0) = "ai_studio?tab=$tab"
    fun requests(packId: String? = null) =
        if (packId.isNullOrBlank()) "requests" else "requests?packId=$packId"
    fun payment(packId: String? = null) =
        if (packId.isNullOrBlank()) "payment" else "payment?packId=$packId"
}

private data class TopLevelTab(
    val label: String,
    val route: String,
    val baseMatch: String,
    val icon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotRealEngineApp(
    viewModel: MainViewModel,
    currentUser: FirebaseUser,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NreRoutes.COMMAND

    val role by viewModel.role.collectAsStateWithLifecycle()
    val workspaceError by viewModel.workspaceError.collectAsStateWithLifecycle()
    val steps by viewModel.journeySteps.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val moduleRuns by viewModel.moduleRuns.collectAsStateWithLifecycle()
    val reviews by viewModel.reviewTickets.collectAsStateWithLifecycle()
    val supportThreads by viewModel.supportThreads.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val crmLeads by viewModel.crmLeads.collectAsStateWithLifecycle()
    val crmProjects by viewModel.crmProjects.collectAsStateWithLifecycle()
    val orders by viewModel.serviceOrders.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val blueprints by viewModel.blueprints.collectAsStateWithLifecycle()
    val conversations by viewModel.chatConversations.collectAsStateWithLifecycle()
    val activeConvId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatStreamingText by viewModel.chatStreamingText.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val fixerState by viewModel.fixerState.collectAsStateWithLifecycle()
    val blueprintState by viewModel.blueprintState.collectAsStateWithLifecycle()
    val moduleRunState by viewModel.moduleRunState.collectAsStateWithLifecycle()

    var showNotifications by remember { mutableStateOf(false) }
    var showCommandPalette by remember { mutableStateOf(false) }
    var showRoleDialog by remember { mutableStateOf(false) }

    val topTabs = remember {
        listOf(
            TopLevelTab("Command", NreRoutes.COMMAND, "command", Icons.Default.Dashboard, "nav_command"),
            TopLevelTab("Road", NreRoutes.LAUNCH_ROAD, "launch_road", Icons.Default.RocketLaunch, "nav_road"),
            TopLevelTab("AI Studio", NreRoutes.aiStudio(0), "ai_studio", Icons.Default.AutoAwesome, "nav_ai"),
            TopLevelTab("CRM", NreRoutes.RUN_CRM, "run_crm", Icons.AutoMirrored.Filled.TrendingUp, "nav_crm"),
            TopLevelTab("Hub", NreRoutes.OPS_HUB, "ops_hub", Icons.Default.Apps, "nav_hub")
        )
    }

    val isTopLevelRoute = topTabs.any { currentRoute.startsWith(it.baseMatch) }
    val unreadNotifCount = notifications.count { !it.read }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NreVoid)
    ) {
        val useRail = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = NreCharcoal,
                    contentColor = NreTextMuted
                ) {
                    Spacer(Modifier.height(12.dp))
                    topTabs.forEach { tab ->
                        val selected = currentRoute.startsWith(tab.baseMatch)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTop(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NreGoldSoft,
                                selectedTextColor = NreGoldSoft,
                                indicatorColor = NreGold.copy(alpha = 0.16f),
                                unselectedIconColor = NreTextMuted,
                                unselectedTextColor = NreTextMuted
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = NreVoid,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NreCharcoal,
                            titleContentColor = Color.White
                        ),
                        navigationIcon = {
                            if (!isTopLevelRoute) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Navigate back",
                                        tint = NreGoldSoft
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(listOf(NreCrimson, NreGold))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "N",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        },
                        title = {
                            Column(modifier = Modifier.padding(start = 4.dp)) {
                                Text(
                                    text = screenTitleFor(currentRoute),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Not Real Engine · ${role.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NreGoldSoft,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showCommandPalette = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_search_btn")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Quick jump search", tint = NreTextMuted)
                            }
                            IconButton(
                                onClick = { showRoleDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_role_btn")
                            ) {
                                Icon(
                                    Icons.Default.Shield,
                                    contentDescription = "Account & workspace role",
                                    tint = if (role == UserRole.CLIENT) NreGoldSoft else NreCyan
                                )
                            }
                            IconButton(
                                onClick = { showNotifications = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_notifications_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifCount > 0) {
                                            Badge(containerColor = NreCrimson) {
                                                Text("$unreadNotifCount", color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = NreTextMuted)
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = NreCharcoal,
                            tonalElevation = 0.dp
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute.startsWith(tab.baseMatch)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTop(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NreGoldSoft,
                                        selectedTextColor = NreGoldSoft,
                                        indicatorColor = NreGold.copy(alpha = 0.16f),
                                        unselectedIconColor = NreTextMuted,
                                        unselectedTextColor = NreTextMuted
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(NreVoid),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!workspaceError.isNullOrBlank()) {
                        ErrorBanner(
                            message = workspaceError!!,
                            onRetry = {
                                viewModel.clearWorkspaceError()
                                viewModel.retryWorkspaceSeed()
                            },
                            modifier = Modifier
                                .widthIn(max = 920.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = NreRoutes.COMMAND,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                    ) {
                        composable(NreRoutes.COMMAND) {
                            CommandHomeScreen(
                                steps = steps,
                                leads = crmLeads,
                                reviews = reviews,
                                orders = orders,
                                onNavigateToLaunchRoad = { navigateTop(NreRoutes.LAUNCH_ROAD) },
                                onNavigateToFixer = { navController.navigate(NreRoutes.aiStudio(0)) },
                                onNavigateToBuilder = { navController.navigate(NreRoutes.aiStudio(1)) },
                                onNavigateToChat = { navController.navigate(NreRoutes.aiStudio(2)) },
                                onNavigateToModules = { navController.navigate(NreRoutes.MODULES) },
                                onNavigateToRunCrm = { navigateTop(NreRoutes.RUN_CRM) },
                                onNavigateToMarketplace = { navController.navigate(NreRoutes.MARKETPLACE) },
                                onNavigateToRequests = { packId -> navController.navigate(NreRoutes.requests(packId)) },
                                onNavigateToPayment = { packId -> navController.navigate(NreRoutes.payment(packId)) },
                                onNavigateToSupport = { navController.navigate(NreRoutes.SUPPORT) }
                            )
                        }

                        composable(NreRoutes.LAUNCH_ROAD) {
                            LaunchRoadScreen(
                                steps = steps,
                                assets = assets,
                                reviews = reviews,
                                runs = moduleRuns,
                                supportThreads = supportThreads,
                                moduleRunState = moduleRunState,
                                onRunZoneModule = viewModel::runZoneOrModule,
                                onSaveAssetDraft = viewModel::saveAssetDraft,
                                onSubmitStepForReview = viewModel::submitStepForReview,
                                onResetModuleOutput = viewModel::resetModuleOutput,
                                onOpenModulesLibrary = { navController.navigate(NreRoutes.MODULES) },
                                onOpenAssetVault = { navController.navigate(NreRoutes.ASSETS) },
                                onOpenMarketplace = { navController.navigate(NreRoutes.MARKETPLACE) },
                                onRequestPowerUp = { packId, _ ->
                                    navController.navigate(NreRoutes.payment(packId))
                                }
                            )
                        }

                        composable(
                            route = NreRoutes.AI_STUDIO,
                            arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                        ) { entry ->
                            val initialTab = entry.arguments?.getInt("tab") ?: 0
                            var studioTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
                            Column(modifier = Modifier.fillMaxSize()) {
                                Surface(
                                    color = NrePanel,
                                    border = BorderStroke(1.dp, NreBorder)
                                ) {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val tabs = listOf("Fixer", "Builder", "AI Chat", "52 Modules")
                                        items(tabs.indices.toList()) { idx ->
                                            FilterChip(
                                                selected = studioTab == idx,
                                                onClick = { studioTab = idx },
                                                label = { Text(tabs[idx]) },
                                                modifier = Modifier.testTag("studio_tab_$idx")
                                            )
                                        }
                                    }
                                }
                                when (studioTab) {
                                    0 -> BusinessFixerScreen(
                                        fixerState = fixerState,
                                        onDiagnose = viewModel::diagnoseProblem,
                                        onReset = viewModel::resetFixer,
                                        onRequestService = { navController.navigate(NreRoutes.requests()) },
                                        onOpenSupport = { navController.navigate(NreRoutes.SUPPORT) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    1 -> BlueprintBuilderScreen(
                                        blueprintState = blueprintState,
                                        savedBlueprints = blueprints,
                                        onGenerateBlueprint = viewModel::generateBlueprint,
                                        onLoadSavedBlueprint = viewModel::loadSavedBlueprint,
                                        onReset = viewModel::resetBlueprint,
                                        modifier = Modifier.weight(1f)
                                    )
                                    2 -> AiChatScreen(
                                        conversations = conversations,
                                        activeConversationId = activeConvId,
                                        messages = chatMessages,
                                        streamingText = chatStreamingText,
                                        isStreaming = isChatStreaming,
                                        chatError = chatError,
                                        onSelectConversation = viewModel::selectConversation,
                                        onNewConversation = viewModel::createNewConversation,
                                        onDeleteConversation = viewModel::deleteConversation,
                                        onSendMessage = viewModel::sendChatMessage,
                                        onCancelStream = viewModel::cancelChatStream,
                                        modifier = Modifier.weight(1f)
                                    )
                                    else -> ModuleLibraryScreen(
                                        runs = moduleRuns,
                                        moduleRunState = moduleRunState,
                                        onRunModule = viewModel::runZoneOrModule,
                                        onSaveAssetDraft = viewModel::saveAssetDraft,
                                        onSubmitForReview = viewModel::submitStepForReview,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        composable(NreRoutes.RUN_CRM) {
                            RunCrmScreen(
                                leads = crmLeads,
                                projects = crmProjects,
                                onSaveLead = viewModel::saveLead,
                                onDeleteLead = viewModel::deleteLead,
                                onSaveProject = viewModel::saveProject,
                                onDeleteProject = viewModel::deleteProject
                            )
                        }

                        composable(NreRoutes.OPS_HUB) {
                            OpsHubScreen(
                                role = role,
                                pendingReviewsCount = reviews.count { it.status == "pending" },
                                openSupportCount = supportThreads.count { it.status != "resolved" },
                                pendingOrdersCount = orders.count { it.status == "pending_review" },
                                assetsCount = assets.size,
                                onOpenMarketplace = { navController.navigate(NreRoutes.MARKETPLACE) },
                                onOpenRequests = { navController.navigate(NreRoutes.requests()) },
                                onOpenPayment = { navController.navigate(NreRoutes.payment()) },
                                onOpenSupport = { navController.navigate(NreRoutes.SUPPORT) },
                                onOpenAssets = { navController.navigate(NreRoutes.ASSETS) },
                                onOpenPricing = { navController.navigate(NreRoutes.PRICING) },
                                onOpenModules = { navController.navigate(NreRoutes.MODULES) },
                                onOpenAdmin = { navController.navigate(NreRoutes.ADMIN) }
                            )
                        }

                        composable(NreRoutes.MARKETPLACE) {
                            MarketplaceScreen(
                                onRequestService = { pack -> navController.navigate(NreRoutes.requests(pack.id)) },
                                onManualCheckout = { pack -> navController.navigate(NreRoutes.payment(pack.id)) }
                            )
                        }

                        composable(
                            route = NreRoutes.REQUESTS,
                            arguments = listOf(navArgument("packId") { type = NavType.StringType; nullable = true; defaultValue = null })
                        ) { entry ->
                            ManualPaymentOrdersScreen(
                                preselectedPackId = entry.arguments?.getString("packId"),
                                isRequestMode = true,
                                orders = orders,
                                onSubmitOrder = viewModel::createOrder
                            )
                        }

                        composable(
                            route = NreRoutes.PAYMENT,
                            arguments = listOf(navArgument("packId") { type = NavType.StringType; nullable = true; defaultValue = null })
                        ) { entry ->
                            ManualPaymentOrdersScreen(
                                preselectedPackId = entry.arguments?.getString("packId"),
                                isRequestMode = false,
                                orders = orders,
                                onSubmitOrder = viewModel::createOrder
                            )
                        }

                        composable(NreRoutes.SUPPORT) {
                            SupportCenterScreen(
                                threads = supportThreads,
                                messages = supportMessages,
                                onSubmitTicket = viewModel::submitSupportTicket,
                                onReplyThread = viewModel::replySupportThread,
                                onResolveThread = viewModel::resolveSupportThread
                            )
                        }

                        composable(NreRoutes.ASSETS) {
                            AssetsVaultScreen(
                                assets = assets,
                                onSubmitForReview = viewModel::submitAssetForReview
                            )
                        }

                        composable(NreRoutes.PRICING) {
                            PricingScreen(
                                onRequestUpgrade = { plan ->
                                    viewModel.submitSupportTicket(
                                        subject = "Plan Upgrade Request: ${plan.name} (${plan.price})",
                                        category = "billing",
                                        priority = "high",
                                        preferredContact = "email",
                                        message = "Please share manual beta activation instructions for the ${plan.name} tier (${plan.price})."
                                    ) {
                                        navController.navigate(NreRoutes.SUPPORT)
                                    }
                                },
                                onGoManualPayment = { navController.navigate(NreRoutes.payment()) }
                            )
                        }

                        composable(NreRoutes.MODULES) {
                            ModuleLibraryScreen(
                                runs = moduleRuns,
                                moduleRunState = moduleRunState,
                                onRunModule = viewModel::runZoneOrModule,
                                onSaveAssetDraft = viewModel::saveAssetDraft,
                                onSubmitForReview = viewModel::submitStepForReview
                            )
                        }

                        composable(NreRoutes.ADMIN) {
                            AdminCommandCenterScreen(
                                role = role,
                                onSwitchRole = viewModel::setRole,
                                projects = crmProjects,
                                reviews = reviews,
                                threads = supportThreads,
                                orders = orders,
                                onResolveReview = viewModel::resolveReviewTicket,
                                onReplySupport = viewModel::replySupportThread,
                                onResolveSupport = viewModel::resolveSupportThread,
                                onUpdateOrderStatus = viewModel::updateOrderStatus
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = notifications,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onDismiss = { showNotifications = false }
        )
    }

    if (showRoleDialog) {
        RoleSwitcherDialog(
            role = role,
            userDisplayName = currentUser.displayName.orEmpty(),
            userEmail = currentUser.email.orEmpty(),
            onSelectRole = { itemRole ->
                viewModel.setRole(itemRole)
                showRoleDialog = false
                if (itemRole != UserRole.CLIENT) {
                    navController.navigate(NreRoutes.ADMIN)
                }
            },
            onSignOut = onSignOut,
            onDismiss = { showRoleDialog = false }
        )
    }

    if (showCommandPalette) {
        CommandPaletteDialog(
            onNavigate = { dest -> navController.navigate(dest) },
            onDismiss = { showCommandPalette = false }
        )
    }
}

private fun screenTitleFor(route: String): String = when {
    route.startsWith("command") -> "Command Center"
    route.startsWith("launch_road") -> "Launch Road"
    route.startsWith("ai_studio") -> "AI Studio"
    route.startsWith("run_crm") -> "Run · CRM"
    route.startsWith("ops_hub") -> "Operations Hub"
    route.startsWith("marketplace") -> "Marketplace"
    route.startsWith("requests") -> "Service Requests"
    route.startsWith("payment") -> "Manual Checkout"
    route.startsWith("support") -> "Support Center"
    route.startsWith("assets") -> "Asset Vault"
    route.startsWith("pricing") -> "Operating Plans"
    route.startsWith("modules") -> "52 AI Modules"
    route.startsWith("admin") -> "Admin Command"
    else -> "Not Real Engine"
}
