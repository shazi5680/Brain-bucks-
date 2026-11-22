package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.model.UserProfile
import com.example.data.repository.BrainBucksRepository
import com.example.firebase.configureAppCheck
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.PuzzlePlayScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BrainBucksTheme
import com.example.ui.viewmodel.CoachViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ProfileUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_LEVELS = "levels"
const val ROUTE_WALLET = "wallet"
const val ROUTE_COACH = "coach"
const val ROUTE_PLAY = "play"

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopNavItem(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    TopNavItem(ROUTE_LEVELS, R.string.nav_levels, Icons.Filled.GridView, Icons.Outlined.GridView),
    TopNavItem(ROUTE_WALLET, R.string.nav_wallet, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    TopNavItem(ROUTE_COACH, R.string.nav_coach, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent BEFORE setContent or any Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            BrainBucksTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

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
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                displayName = user.displayName ?: "BrainBucks Player",
                email = user.email ?: ""
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    displayName: String,
    email: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = BrainBucksRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val coachViewModel: CoachViewModel = viewModel(key = "coach_$currentUserId")

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val transactions by mainViewModel.transactions.collectAsStateWithLifecycle()
    val withdrawals by mainViewModel.withdrawals.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()

    val coachMessages by coachViewModel.messages.collectAsStateWithLifecycle()
    val coachMode by coachViewModel.selectedMode.collectAsStateWithLifecycle()
    val coachGenerating by coachViewModel.isGenerating.collectAsStateWithLifecycle()
    val coachError by coachViewModel.errorMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(mainViewModel) {
        mainViewModel.statusMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isPlayScreen = currentDestination?.route?.startsWith(ROUTE_PLAY) == true

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    when (val state = profileState) {
        is ProfileUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loading your BrainBucks arena...")
                }
            }
        }

        is ProfileUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { mainViewModel.retryProfileSync(displayName, email) }) {
                        Text("Retry Sync")
                    }
                }
            }
        }

        is ProfileUiState.Success -> {
            val profile: UserProfile = state.profile

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail && !isPlayScreen) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            topNavItems.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == item.route
                                } == true
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_rail_${item.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (!useNavRail && !isPlayScreen) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    topNavItems.forEach { item ->
                                        val selected = currentDestination?.hierarchy?.any {
                                            it.route == item.route
                                        } == true
                                        val label = stringResource(item.labelRes)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTab(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) {
                                                        item.selectedIcon
                                                    } else {
                                                        item.unselectedIcon
                                                    },
                                                    contentDescription = label
                                                )
                                            },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("nav_bar_${item.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    profile = profile,
                                    todayKey = mainViewModel.todayKey,
                                    bbDrawPrizes = mainViewModel.bbDrawPrizes,
                                    isBusy = isBusy,
                                    onPlayNow = { level ->
                                        navController.navigate("$ROUTE_PLAY/$level")
                                    },
                                    onOpenLevelMap = { navigateTab(ROUTE_LEVELS) },
                                    onOpenWallet = { navigateTab(ROUTE_WALLET) },
                                    onOpenCoach = { navigateTab(ROUTE_COACH) },
                                    onClaimDailyReward = { mainViewModel.claimDailyReward() },
                                    onClaimDailyBonus = { mainViewModel.claimDailyBonus() },
                                    onSpinBbDraw = { idx, cb ->
                                        mainViewModel.spinBbDraw(idx, cb)
                                    },
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }

                            composable(ROUTE_LEVELS) {
                                LevelMapScreen(
                                    profile = profile,
                                    onSelectLevel = { level ->
                                        navController.navigate("$ROUTE_PLAY/$level")
                                    }
                                )
                            }

                            composable(ROUTE_WALLET) {
                                WalletScreen(
                                    profile = profile,
                                    transactions = transactions,
                                    withdrawals = withdrawals,
                                    isBusy = isBusy,
                                    onSubmitWithdrawal = { method, title, number, amount, onDone ->
                                        mainViewModel.submitWithdrawal(
                                            method = method,
                                            accountTitle = title,
                                            accountNumber = number,
                                            amountPkr = amount,
                                            onSuccess = onDone
                                        )
                                    }
                                )
                            }

                            composable(ROUTE_COACH) {
                                CoachScreen(
                                    messages = coachMessages,
                                    selectedMode = coachMode,
                                    isGenerating = coachGenerating,
                                    errorMessage = coachError,
                                    onSelectMode = { coachViewModel.selectMode(it) },
                                    onSendMessage = { coachViewModel.sendMessage(it) },
                                    onClearChat = { coachViewModel.clearConversation() },
                                    onDismissError = { coachViewModel.dismissError() }
                                )
                            }

                            composable(
                                route = "$ROUTE_PLAY/{levelNumber}",
                                arguments = listOf(
                                    navArgument("levelNumber") { type = NavType.IntType }
                                )
                            ) { backStackEntry ->
                                val levelNumber = (backStackEntry.arguments?.getInt("levelNumber") ?: 1)
                                    .coerceIn(1, 100)
                                PuzzlePlayScreen(
                                    levelNumber = levelNumber,
                                    profile = profile,
                                    onBack = { navController.popBackStack() },
                                    onLevelSolved = { lv, cb ->
                                        mainViewModel.completeLevel(lv, cb)
                                    },
                                    onConsumeHint = { cb -> mainViewModel.consumeHint(cb) },
                                    onConsumeFreeze = { cb -> mainViewModel.consumeFreeze(cb) },
                                    onOpenNextLevel = { nextLv ->
                                        navController.navigate("$ROUTE_PLAY/$nextLv") {
                                            popUpTo("$ROUTE_PLAY/$levelNumber") { inclusive = true }
                                        }
                                    },
                                    onAskCoachForPuzzle = { spec ->
                                        coachViewModel.askAboutPuzzle(
                                            puzzle = spec,
                                            useHighThinking = true
                                        )
                                        navigateTab(ROUTE_COACH)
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
