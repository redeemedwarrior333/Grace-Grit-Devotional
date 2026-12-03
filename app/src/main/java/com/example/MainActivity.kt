package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.OfflinePreferencesStore
import com.example.data.SelahRepository
import com.example.model.UiState
import com.example.notifications.MorningReminderScheduler
import com.example.ui.AuthScreen
import com.example.ui.CommunityPrayerScreen
import com.example.ui.PrayerJournalScreen
import com.example.ui.SanctuaryScreen
import com.example.ui.SelahViewModel
import com.example.ui.SubscriptionSheet
import com.example.ui.TodayScreen
import com.example.ui.WomenOfBibleScreen
import com.example.ui.theme.SelahTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class SelahTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY("Today", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "tab_today"),
    WOMEN("Women", Icons.Rounded.Book, Icons.Outlined.Book, "tab_women"),
    JOURNAL("Journal", Icons.Rounded.EditNote, Icons.Outlined.EditNote, "tab_journal"),
    COMMUNITY("Community", Icons.Rounded.Groups, Icons.Outlined.Groups, "tab_community"),
    SANCTUARY("Sanctuary", Icons.Rounded.Spa, Icons.Outlined.Spa, "tab_sanctuary")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MorningReminderScheduler.ensureNotificationChannel(this)
        setContent {
            SelahTheme {
                SelahAppRoot()
            }
        }
    }
}

@Composable
private fun SelahAppRoot(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedSelahShell(
                currentUserId = uid,
                displayName = user.displayName ?: "Sister in Christ",
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedSelahShell(
    currentUserId: String,
    displayName: String,
    userEmail: String?
) {
    val viewModel: SelahViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                SelahViewModel(
                    repository = SelahRepository(app),
                    offlineStore = OfflinePreferencesStore(app),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val prayersState by viewModel.prayersState.collectAsStateWithLifecycle()
    val communityState by viewModel.communityPrayersState.collectAsStateWithLifecycle()
    val prayedIds by viewModel.prayedCommunityIds.collectAsStateWithLifecycle()
    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val pendingDraft by viewModel.pendingJournalDraft.collectAsStateWithLifecycle()

    val userProfile = (userProfileState as? UiState.Success)?.data
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(SelahTab.TODAY) }
    var showSubscriptionSheet by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = currentTab != SelahTab.TODAY && !showSubscriptionSheet) {
        currentTab = SelahTab.TODAY
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        SelahTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SelahTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                when (currentTab) {
                    SelahTab.TODAY -> TodayScreen(
                        displayName = userProfile?.displayName ?: displayName,
                        userProfile = userProfile,
                        streakDays = localPrefs.devotionalStreak,
                        onToggleBookmark = { devId ->
                            viewModel.toggleBookmarkedDevotional(
                                devId,
                                userProfile?.bookmarkedDevotionalIds ?: emptyList()
                            )
                        },
                        onJournalReflection = { title, scripture, cat ->
                            viewModel.requestJournalWithDraft(title, scripture, cat)
                            currentTab = SelahTab.JOURNAL
                        },
                        onOpenSubscription = { showSubscriptionSheet = true },
                        onOpenWomenExplorer = { currentTab = SelahTab.WOMEN },
                        modifier = Modifier.weight(1f)
                    )
                    SelahTab.WOMEN -> WomenOfBibleScreen(
                        userProfile = userProfile,
                        onToggleSaveWoman = { womanId ->
                            viewModel.toggleSavedWoman(
                                womanId,
                                userProfile?.savedWomenIds ?: emptyList()
                            )
                        },
                        onJournalWisdom = { title, scripture, cat ->
                            viewModel.requestJournalWithDraft(title, scripture, cat)
                            currentTab = SelahTab.JOURNAL
                        },
                        onOpenSubscription = { showSubscriptionSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    SelahTab.JOURNAL -> PrayerJournalScreen(
                        prayersState = prayersState,
                        pendingDraft = pendingDraft,
                        onClearPendingDraft = viewModel::clearPendingJournalDraft,
                        onAddPrayer = viewModel::addPrayer,
                        onUpdatePrayer = viewModel::updatePrayer,
                        onToggleAnswered = viewModel::togglePrayerAnswered,
                        onDeletePrayer = viewModel::deletePrayer,
                        modifier = Modifier.weight(1f)
                    )
                    SelahTab.COMMUNITY -> CommunityPrayerScreen(
                        currentUserId = currentUserId,
                        displayName = userProfile?.displayName ?: displayName,
                        communityState = communityState,
                        prayedIds = prayedIds,
                        onShareRequest = { anon, cat, text ->
                            viewModel.addCommunityPrayer(
                                displayName = userProfile?.displayName ?: displayName,
                                anonymousPost = anon,
                                category = cat,
                                requestText = text
                            )
                        },
                        onPrayWithHer = viewModel::prayForCommunityRequest,
                        onDeleteRequest = viewModel::deleteCommunityPrayer,
                        modifier = Modifier.weight(1f)
                    )
                    SelahTab.SANCTUARY -> SanctuaryScreen(
                        displayName = userProfile?.displayName ?: displayName,
                        userEmail = userEmail,
                        userProfile = userProfile,
                        localPrefs = localPrefs,
                        onUpdateReminder = viewModel::updateReminderSettings,
                        onOpenSubscription = { showSubscriptionSheet = true },
                        onShowMessage = viewModel::showMessage,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showSubscriptionSheet) {
        SubscriptionSheet(
            currentTier = userProfile?.tierEnum ?: com.example.model.SubscriptionTier.FREE,
            isPremiumActive = userProfile?.hasPremiumAccess == true,
            onSelectSubscription = viewModel::updateSubscription,
            onDismiss = { showSubscriptionSheet = false }
        )
    }
}
