package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChatRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.LayoutDirectionPreference
import com.example.data.local.MordenceDatabase
import com.example.data.local.PreferencesRepository
import com.example.ui.AppRoute
import com.example.ui.MordenceViewModel
import com.example.ui.components.MordenceLogo
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TermsOfServiceScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MordenceTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = MordenceDatabase.getInstance(applicationContext)
        val chatRepository = ChatRepository(db.chatDao())
        val preferencesRepository = PreferencesRepository(applicationContext)
        val aiRepository = PlaceholderAiRepository()

        setContent {
            val viewModel: MordenceViewModel = viewModel(
                factory = MordenceViewModel.Factory(
                    chatRepository = chatRepository,
                    preferencesRepository = preferencesRepository,
                    aiRepository = aiRepository
                )
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val systemDirection = LocalLayoutDirection.current
            val resolvedDirection = when (preferences.layoutDirection) {
                LayoutDirectionPreference.AUTO -> systemDirection
                LayoutDirectionPreference.LTR -> LayoutDirection.Ltr
                LayoutDirectionPreference.RTL -> LayoutDirection.Rtl
            }

            MordenceTheme(
                textScale = preferences.textSize.scale,
                layoutDirection = resolvedDirection
            ) {
                MordenceApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val route: AppRoute,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryDestinations = listOf(
    NavDestination(
        route = AppRoute.CHAT,
        labelRes = R.string.nav_chat,
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        testTag = "nav_chat"
    ),
    NavDestination(
        route = AppRoute.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    NavDestination(
        route = AppRoute.SUBSCRIPTION,
        labelRes = R.string.nav_subscription,
        selectedIcon = Icons.Filled.WorkspacePremium,
        unselectedIcon = Icons.Outlined.WorkspacePremium,
        testTag = "nav_subscription"
    ),
    NavDestination(
        route = AppRoute.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
private fun MordenceApp(viewModel: MordenceViewModel) {
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val chatUiState by viewModel.chatUiState.collectAsStateWithLifecycle()
    val filteredSessions by viewModel.filteredSessions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val freeWindowState by viewModel.freeWindowState.collectAsStateWithLifecycle()

    when (currentRoute) {
        AppRoute.WELCOME -> WelcomeScreen(
            onGetStarted = { viewModel.navigateTo(AppRoute.SIGN_IN) },
            onOpenTerms = { viewModel.navigateTo(AppRoute.TERMS_OF_SERVICE) },
            onOpenPrivacy = { viewModel.navigateTo(AppRoute.PRIVACY_POLICY) }
        )
        AppRoute.SIGN_IN -> SignInScreen(
            initialAgeConfirmed = preferences.isAge18Confirmed,
            onBack = { viewModel.navigateTo(AppRoute.WELCOME) },
            onEnterPreview = { viewModel.confirmAgeAndEnterPreview() },
            onOpenTerms = { viewModel.navigateTo(AppRoute.TERMS_OF_SERVICE) },
            onOpenPrivacy = { viewModel.navigateTo(AppRoute.PRIVACY_POLICY) }
        )
        AppRoute.PRIVACY_POLICY -> PrivacyPolicyScreen(
            onBack = { viewModel.navigateBackFromLegal() }
        )
        AppRoute.TERMS_OF_SERVICE -> TermsOfServiceScreen(
            onBack = { viewModel.navigateBackFromLegal() }
        )
        AppRoute.CHAT,
        AppRoute.HISTORY,
        AppRoute.SUBSCRIPTION,
        AppRoute.SETTINGS -> {
            if (currentRoute != AppRoute.CHAT) {
                BackHandler { viewModel.navigateTo(AppRoute.CHAT) }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val isWide = maxWidth >= 700.dp

                val screenContent: @Composable (Boolean) -> Unit = { showMenu ->
                    when (currentRoute) {
                        AppRoute.CHAT -> ChatScreen(
                            uiState = chatUiState,
                            freeWindowState = freeWindowState,
                            isLiveAiEnabled = viewModel.isLiveAiEnabled,
                            showMenuButton = showMenu,
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            onDraftChange = viewModel::updateDraftText,
                            onSend = viewModel::sendMessage,
                            onRetry = viewModel::retryFailedPrompt,
                            onDismissError = viewModel::clearError,
                            onNewChat = viewModel::startNewChat,
                            onOpenSubscription = { viewModel.navigateTo(AppRoute.SUBSCRIPTION) },
                            onCopiedMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        AppRoute.HISTORY -> HistoryScreen(
                            sessions = filteredSessions,
                            activeSessionId = chatUiState.activeSessionId,
                            searchQuery = searchQuery,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSelectSession = viewModel::openSession,
                            onNewChat = viewModel::startNewChat,
                            onDeleteSession = viewModel::deleteSession,
                            onDeleteAllSessions = viewModel::deleteAllSessions
                        )
                        AppRoute.SUBSCRIPTION -> SubscriptionScreen(
                            freeWindowState = freeWindowState,
                            onResetPreviewTimer = viewModel::resetPreviewTimer
                        )
                        AppRoute.SETTINGS -> SettingsScreen(
                            preferences = preferences,
                            onTextSizeChange = viewModel::setTextSize,
                            onLayoutDirectionChange = viewModel::setLayoutDirection,
                            onTriggerErrorTest = viewModel::triggerErrorTest,
                            onOpenPrivacy = { viewModel.navigateTo(AppRoute.PRIVACY_POLICY) },
                            onOpenTerms = { viewModel.navigateTo(AppRoute.TERMS_OF_SERVICE) },
                            onLeavePreview = viewModel::leavePreview,
                            onDeleteAccount = viewModel::deleteAccountAndAllData
                        )
                        else -> Unit
                    }
                }

                if (isWide) {
                    // Wide / tablet / desktop-class layout with NavigationRail
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                header = {
                                    MordenceLogo(
                                        size = 42.dp,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                primaryDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                screenContent(false)
                            }
                        }
                    }
                } else {
                    // Phone layout with ModalNavigationDrawer + Bottom NavigationBar
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                drawerContainerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    MordenceLogo(size = 38.dp)
                                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                                    Text(
                                        text = stringResource(R.string.brand_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                primaryDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationDrawerItem(
                                        label = { Text(stringResource(dest.labelRes)) },
                                        selected = selected,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            viewModel.navigateTo(dest.route)
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = null
                                            )
                                        },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedContainerColor = Color.Transparent
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    ) {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    primaryDestinations.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.navigateTo(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes)
                                                )
                                            },
                                            label = { Text(stringResource(dest.labelRes)) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                screenContent(true)
                            }
                        }
                    }
                }
            }
        }
    }
}
