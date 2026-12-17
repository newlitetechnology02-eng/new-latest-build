package com.example

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ads.AdMobManager
import com.example.auth.signOutUser
import com.example.data.repository.GreenMobRepository
import com.example.network.NetworkMonitor
import com.example.ui.components.NoInternetGateScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SpinAndWinScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WatchVideosScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrispMintWhite
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.ElectricMint
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceContainer
import com.example.ui.theme.GreenMobTheme
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.GreenMobViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class GreenMobTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    SPIN("spin", R.string.nav_spin, Icons.Filled.Casino, Icons.Outlined.Casino, "nav_spin"),
    VIDEOS("videos", R.string.nav_videos, Icons.Filled.OndemandVideo, Icons.Outlined.OndemandVideo, "nav_videos"),
    WITHDRAW("withdraw", R.string.nav_withdraw, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_withdraw"),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    private lateinit var networkMonitor: NetworkMonitor
    private lateinit var adMobManager: AdMobManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        runCatching {
            if (FirebaseApp.getApps(applicationContext).isEmpty()) {
                FirebaseApp.initializeApp(applicationContext)
            }
        }

        networkMonitor = NetworkMonitor(applicationContext)
        adMobManager = AdMobManager(applicationContext)

        setContent {
            GreenMobTheme {
                GreenMobRoot(
                    networkMonitor = networkMonitor,
                    adMobManager = adMobManager,
                    onOpenNetworkSettings = { openConnectivitySettings() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::networkMonitor.isInitialized) {
            networkMonitor.unregister()
        }
    }

    private fun openConnectivitySettings() {
        val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { startActivity(intent) }
    }
}

@Composable
private fun GreenMobRoot(
    networkMonitor: NetworkMonitor,
    adMobManager: AdMobManager,
    onOpenNetworkSettings: () -> Unit
) {
    val context = LocalContext.current
    val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle()
    var splashCompleted by rememberSaveable { mutableStateOf(false) }

    val authInstance = remember { runCatching { Firebase.auth }.getOrNull() }
    var currentUser by remember { mutableStateOf(authInstance?.currentUser) }
    DisposableEffect(authInstance) {
        if (authInstance == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            authInstance.addAuthStateListener(listener)
            onDispose { authInstance.removeAuthStateListener(listener) }
        }
    }

    // Mini Android system notification whenever connection drops
    LaunchedEffect(isOnline) {
        if (!isOnline) {
            Toast.makeText(
                context,
                "No internet connection. Please enable internet to access GreenMob.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    when {
        !splashCompleted -> {
            SplashScreen(onFinished = { splashCompleted = true })
        }
        !isOnline -> {
            NoInternetGateScreen(
                onRetry = {
                    val connected = networkMonitor.refresh()
                    if (!connected) {
                        Toast.makeText(
                            context,
                            "Still offline. Check Wi-Fi or mobile data.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenSettings = onOpenNetworkSettings
            )
        }
        currentUser == null -> {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
        else -> {
            val uid = currentUser!!.uid
            key(uid) {
                GreenMobAuthenticatedApp(
                    currentUserId = uid,
                    adMobManager = adMobManager
                )
            }
        }
    }
}

@Composable
private fun GreenMobAuthenticatedApp(
    currentUserId: String,
    adMobManager: AdMobManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GreenMobViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GreenMobViewModel(GreenMobRepository(db), currentUserId)
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(GreenMobTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        adMobManager.initialize()
    }

    LaunchedEffect(actionMessage, actionError) {
        val msg = actionMessage ?: actionError
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (selectedTab != GreenMobTab.HOME) {
        BackHandler { selectedTab = GreenMobTab.HOME }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = EmeraldSurfaceContainer,
                    contentColor = CrispMintWhite,
                    actionColor = ElectricMint
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CarbonSurface,
                contentColor = CrispMintWhite,
                windowInsets = WindowInsets.navigationBars
            ) {
                GreenMobTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        modifier = Modifier.testTag(tab.testTag),
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = stringResource(tab.labelRes)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonEmerald,
                            selectedTextColor = NeonEmerald,
                            indicatorColor = DarkEmeraldContainer,
                            unselectedIconColor = MutedSage,
                            unselectedTextColor = MutedSage
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                when (val state = dashboardState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = NeonEmerald)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Syncing your GreenMob wallet...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage
                                )
                            }
                        }
                    }

                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = EmeraldSurfaceContainer,
                                border = BorderStroke(1.dp, EmeraldBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Server Sync Interrupted",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CrispMintWhite
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSage,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { viewModel.syncUserProfile() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonEmerald,
                                            contentColor = ObsidianBlack
                                        )
                                    ) {
                                        Text("Retry Sync")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            signOutUser(credentialManager, scope)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldSurfaceContainer,
                                            contentColor = ElectricMint
                                        )
                                    ) {
                                        Text("Switch / Re-link Google Account")
                                    }
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        val data = state.data
                        when (selectedTab) {
                            GreenMobTab.HOME -> HomeScreen(
                                data = data,
                                isBusy = isBusy,
                                onClaimDailyStreak = { viewModel.claimDailyCheckIn(data) },
                                onNavigateToVideos = { selectedTab = GreenMobTab.VIDEOS },
                                onNavigateToSpin = { selectedTab = GreenMobTab.SPIN }
                            )

                            GreenMobTab.SPIN -> SpinAndWinScreen(
                                data = data,
                                adMobManager = adMobManager,
                                onSpinReward = { slice -> viewModel.recordSpinReward(data, slice) }
                            )

                            GreenMobTab.VIDEOS -> WatchVideosScreen(
                                data = data,
                                isBusy = isBusy,
                                adMobManager = adMobManager,
                                onVideoCompleted = { viewModel.recordVideoReward(data) }
                            )

                            GreenMobTab.WITHDRAW -> WithdrawScreen(
                                data = data,
                                isBusy = isBusy,
                                onSubmitWithdrawal = { category, provider, tier, target, secondary, onDone ->
                                    viewModel.submitWithdrawal(
                                        data = data,
                                        category = category,
                                        provider = provider,
                                        tier = tier,
                                        recipientTarget = target,
                                        secondaryTarget = secondary,
                                        onSubmitted = { onDone() }
                                    )
                                }
                            )

                            GreenMobTab.PROFILE -> ProfileScreen(
                                data = data,
                                isBusy = isBusy,
                                onApplyReferralCode = { code -> viewModel.applyReferralCode(data, code) },
                                onSignOut = { signOutUser(credentialManager, scope) }
                            )
                        }
                    }
                }
            }
        }
    }
}
