package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.PlayerRepository
import com.example.game.ArenaScreen
import com.example.ui.components.DiamondBalanceChip
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BlazeDropTheme
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ZoneCrimson
import com.example.viewmodel.BlazeDropViewModel
import com.example.viewmodel.MainTab
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlazeDropTheme {
                BlazeDropAppRoot()
            }
        }
    }
}

@Composable
private fun BlazeDropAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val defaultName = user.displayName?.takeIf { it.isNotBlank() } ?: "Striker"
        key(uid) {
            AuthenticatedGameShell(
                currentUserId = uid,
                defaultDisplayName = defaultName
            )
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(MainTab.LOBBY, R.string.nav_lobby, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(MainTab.MISSIONS, R.string.nav_missions, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavDestination(MainTab.SHOP, R.string.nav_shop, Icons.Filled.Storefront, Icons.Outlined.Storefront),
    NavDestination(MainTab.VAULT, R.string.nav_vault, Icons.Filled.Backpack, Icons.Outlined.Backpack)
)

@Composable
private fun AuthenticatedGameShell(
    currentUserId: String,
    defaultDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BlazeDropViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                BlazeDropViewModel(
                    repository = PlayerRepository(app),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val ledgerState by viewModel.ledgerState.collectAsStateWithLifecycle()
    val matchHistoryState by viewModel.matchHistoryState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val shopCategory by viewModel.shopCategory.collectAsStateWithLifecycle()
    val inMatch by viewModel.inMatch.collectAsStateWithLifecycle()
    val lastMatchSummary by viewModel.lastMatchSummary.collectAsStateWithLifecycle()
    val feedbackBanner by viewModel.feedbackBanner.collectAsStateWithLifecycle()
    val busyActionId by viewModel.busyActionId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackBanner) {
        val msg = feedbackBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgObsidian),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = BlazeOrange)
                    Text(
                        text = "LOADING SQUAD PROFILE...",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgObsidian)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ZoneCrimson
                )
            }
        }
        is UiState.Success -> {
            val profile = state.data
            if (inMatch) {
                ArenaScreen(
                    profile = profile,
                    outcomeSummary = lastMatchSummary,
                    onMatchCompleted = { placement, totalPlayers, eliminations, cratesLooted, survivalSeconds ->
                        viewModel.submitMatchOutcome(
                            profile = profile,
                            placement = placement,
                            totalPlayers = totalPlayers,
                            eliminations = eliminations,
                            cratesLooted = cratesLooted,
                            survivalSeconds = survivalSeconds
                        )
                    },
                    onExitToLobby = {
                        if (lastMatchSummary != null) {
                            viewModel.dismissMatchSummary()
                        } else {
                            viewModel.exitMatchEarly()
                        }
                    }
                )
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgObsidian)
                ) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = BgObsidian,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = SurfaceElevated,
                                    contentColor = TextPrimary
                                )
                            }
                        },
                        topBar = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceDark)
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "BLAZEDROP",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = BlazeOrange
                                    )
                                    Text(
                                        text = stringResource(R.string.tagline_zero_pay),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                DiamondBalanceChip(diamonds = profile.diamonds)
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = SurfaceDark,
                                    contentColor = TextPrimary
                                ) {
                                    navDestinations.forEach { dest ->
                                        val isSelected = selectedTab == dest.tab
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(dest.labelRes).uppercase(),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = BlazeOrange,
                                                selectedTextColor = BlazeOrange,
                                                indicatorColor = BlazeOrange.copy(alpha = 0.16f),
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = SurfaceDark,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    navDestinations.forEach { dest ->
                                        val isSelected = selectedTab == dest.tab
                                        NavigationRailItem(
                                            selected = isSelected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(dest.labelRes).uppercase(),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = BlazeOrange,
                                                selectedTextColor = BlazeOrange,
                                                indicatorColor = BlazeOrange.copy(alpha = 0.16f),
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                                    when (selectedTab) {
                                        MainTab.LOBBY -> LobbyScreen(
                                            profile = profile,
                                            onDropIntoMatch = { viewModel.startMatch() },
                                            onOpenMissions = { viewModel.selectTab(MainTab.MISSIONS) },
                                            onOpenShop = { viewModel.selectTab(MainTab.SHOP) },
                                            onUpdateCallsign = { viewModel.updateCallsign(it) }
                                        )
                                        MainTab.MISSIONS -> MissionsScreen(
                                            profile = profile,
                                            ledgerState = ledgerState,
                                            busyActionId = busyActionId,
                                            onClaimDailyLogin = { viewModel.claimDailyLogin() },
                                            onClaimAchievement = { viewModel.claimAchievement(it) }
                                        )
                                        MainTab.SHOP -> ShopScreen(
                                            profile = profile,
                                            selectedCategory = shopCategory,
                                            busyActionId = busyActionId,
                                            onSelectCategory = { viewModel.selectShopCategory(it) },
                                            onPurchaseSkin = { viewModel.purchaseSkin(it) },
                                            onEquipSkin = { viewModel.equipSkin(it) },
                                            onPurchaseBooster = { viewModel.purchaseBooster(it) },
                                            onPurchaseAvatar = { viewModel.purchaseAvatar(it) },
                                            onEquipAvatar = { viewModel.equipAvatar(it) }
                                        )
                                        MainTab.VAULT -> VaultScreen(
                                            profile = profile,
                                            matchHistoryState = matchHistoryState,
                                            onEquipSkin = { viewModel.equipSkin(it) },
                                            onEquipAvatar = { viewModel.equipAvatar(it) },
                                            onSignOut = {
                                                signOut(credentialManager, scope)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
