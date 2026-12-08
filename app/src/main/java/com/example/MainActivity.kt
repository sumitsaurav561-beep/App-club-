package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CloudCustomizationRepository
import com.example.data.InstalledAppsRepository
import com.example.data.StudioPreferencesRepository
import com.example.data.authStateFlow
import com.example.data.signOutFromGoogle
import com.example.ui.screens.AppsDrawerScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.IconStudioScreen
import com.example.ui.screens.SavedSyncScreen
import com.example.ui.screens.SetupChecklistScreen
import com.example.ui.screens.StylePacksScreen
import com.example.ui.theme.IconCraftTheme
import com.example.viewmodel.IconCraftViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IconCraftAppRoot()
        }
    }
}

private enum class StudioNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    APPS("Apps", Icons.Rounded.Apps, Icons.Outlined.Apps),
    PACKS("Style Packs", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    SAVED("Saved", Icons.Rounded.CloudDone, Icons.Outlined.CloudDone)
}

@Composable
fun IconCraftAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        IconCraftTheme {
            AuthScreen(onAuthSuccess = {})
        }
    } else {
        key(user.uid) {
            AuthenticatedStudioHost(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedStudioHost(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: IconCraftViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                IconCraftViewModel(
                    cloudRepository = CloudCustomizationRepository(db),
                    installedAppsRepository = InstalledAppsRepository(app),
                    prefsRepository = StudioPreferencesRepository(app),
                    currentUserId = user.uid
                )
            }
        }
    )

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val mergedApps by viewModel.mergedInstalledApps.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val loadingApps by viewModel.loadingApps.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val customizationsState by viewModel.customizationsState.collectAsStateWithLifecycle()
    val presetsState by viewModel.presetsState.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val snackbarText by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val isDarkTheme = when (prefs.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarText) {
        val msg = snackbarText ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    var activeTab by rememberSaveable { mutableStateOf(StudioNavTab.APPS) }

    IconCraftTheme(darkTheme = isDarkTheme) {
        when {
            !prefs.setupCompleted -> {
                SetupChecklistScreen(
                    installedAppsCount = mergedApps.size,
                    onContinue = { viewModel.completeSetupChecklist() }
                )
            }
            editorState != null -> {
                val draftState = editorState!!
                IconStudioScreen(
                    state = draftState,
                    onClose = { viewModel.closeStudio() },
                    onUpdateDraft = { viewModel.updateDraft(it) },
                    onApplyTemplate = { viewModel.applyTemplateToDraft(it) },
                    onPhotoPicked = { uri -> viewModel.handlePhotoPicked(context, uri) },
                    onSaveAndPin = { viewModel.saveStudioDesign(context, pinToHomeScreen = true) },
                    onSaveDrawerOnly = { viewModel.saveStudioDesign(context, pinToHomeScreen = false) },
                    onSaveAsPreset = { name -> viewModel.saveCurrentDraftAsPreset(name) }
                )
            }
            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                StudioNavTab.entries.forEach { tab ->
                                    NavigationRailItem(
                                        selected = activeTab == tab,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (activeTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopAppBar(
                                    title = {
                                        Text(
                                            text = when (activeTab) {
                                                StudioNavTab.APPS -> "IconCraft"
                                                StudioNavTab.PACKS -> "Style Packs"
                                                StudioNavTab.SAVED -> "Saved & Sync"
                                            },
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        StudioNavTab.entries.forEach { tab ->
                                            NavigationBarItem(
                                                selected = activeTab == tab,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (activeTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (activeTab) {
                                    StudioNavTab.APPS -> {
                                        val styledCount = mergedApps.count { it.hasCustomization }
                                        AppsDrawerScreen(
                                            allAppsCount = mergedApps.size,
                                            styledAppsCount = styledCount,
                                            filteredApps = filteredApps,
                                            loadingApps = loadingApps,
                                            cloudState = customizationsState,
                                            searchQuery = searchQuery,
                                            selectedFilter = selectedFilter,
                                            directLaunchMode = prefs.directLaunchMode,
                                            onSearchChange = { viewModel.updateSearchQuery(it) },
                                            onFilterChange = { viewModel.updateFilter(it) },
                                            onToggleDirectLaunch = { viewModel.toggleDirectLaunchMode(it) },
                                            onRefreshApps = { viewModel.refreshInstalledApps() },
                                            onCustomizeApp = { app -> viewModel.openStudioForApp(app) },
                                            onPinApp = { app -> viewModel.quickPinApp(context, app) },
                                            onResetApp = { app -> viewModel.resetAppCustomization(app) },
                                            onMessage = { viewModel.postMessage(it) }
                                        )
                                    }
                                    StudioNavTab.PACKS -> {
                                        StylePacksScreen(
                                            installedApps = mergedApps,
                                            onApplyTemplateToApp = { app, tpl ->
                                                viewModel.openStudioForApp(app = app, template = tpl)
                                            }
                                        )
                                    }
                                    StudioNavTab.SAVED -> {
                                        SavedSyncScreen(
                                            user = user,
                                            installedApps = mergedApps,
                                            customizationsState = customizationsState,
                                            presetsState = presetsState,
                                            themeMode = prefs.themeMode,
                                            onSetThemeMode = { viewModel.setThemeMode(it) },
                                            onReopenChecklist = { viewModel.reopenSetupChecklist() },
                                            onCustomizeApp = { app -> viewModel.openStudioForApp(app) },
                                            onPinApp = { app -> viewModel.quickPinApp(context, app) },
                                            onApplyPresetToApp = { app, preset ->
                                                viewModel.openStudioForApp(app = app, preset = preset)
                                            },
                                            onDeletePreset = { preset -> viewModel.deletePreset(preset) },
                                            onSignOut = {
                                                signOutFromGoogle(
                                                    credentialManager = credentialManager,
                                                    scope = scope
                                                )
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
