package com.example

import android.Manifest
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autofix.UpdateUiState
import com.example.model.AppScreen
import com.example.model.CoolwalkViewMode
import com.example.model.ThemePreference
import android.graphics.Rect
import com.example.overlay.FloatingDockService
import com.example.overlay.FloatingReturnBubbleService
import com.example.ui.components.BluetoothDevicePickerDialog
import com.example.ui.components.CoolwalkBottomDock
import com.example.ui.components.DefaultAppPickerDialog
import com.example.ui.components.FavoriteDestinationsEditorDialog
import com.example.ui.components.FloatingUpdateBanner
import com.example.ui.navigation.AppIntents
import com.example.ui.screens.ActiveConsoleScreen
import com.example.ui.screens.CoolwalkAppDrawerScreen
import com.example.ui.screens.CoolwalkDashboardScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.SafeModeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AutoLink5Theme
import com.example.util.LocaleHelper
import com.example.viewmodel.AutoLinkViewModel

class MainActivity : ComponentActivity() {
    private var pendingNavAction by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingNavAction = intent?.getStringExtra(FloatingDockService.EXTRA_NAVIGATION_ACTION)
        setContent {
            AutoLink5App(
                pendingNavAction = pendingNavAction,
                onConsumeNavAction = { pendingNavAction = null },
                onSetKeepScreenOn = { keepOn ->
                    if (keepOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                },
                onExitApp = {
                    finishAndRemoveTask()
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNavAction = intent.getStringExtra(FloatingDockService.EXTRA_NAVIGATION_ACTION)
    }

    override fun onResume() {
        super.onResume()
        FloatingDockService.setAppInForeground(true)
        FloatingReturnBubbleService.setAppInForeground(true)
    }

    override fun onPause() {
        super.onPause()
        FloatingDockService.setAppInForeground(false)
        FloatingReturnBubbleService.setAppInForeground(false)
    }
}

@Composable
private fun AutoLink5App(
    pendingNavAction: String?,
    onConsumeNavAction: () -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onExitApp: () -> Unit,
    viewModel: AutoLinkViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val useDarkTheme = when (state.settings.themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    // Handle navigation shortcuts coming from the optional floating overlay dock
    LaunchedEffect(pendingNavAction) {
        when (pendingNavAction) {
            FloatingDockService.EXTRA_OPEN_DRAWER -> viewModel.showCoolwalkView(CoolwalkViewMode.APP_DRAWER)
            FloatingDockService.EXTRA_OPEN_DASHBOARD -> viewModel.showCoolwalkView(CoolwalkViewMode.DASHBOARD)
            FloatingDockService.EXTRA_OPEN_SETTINGS -> viewModel.navigateTo(AppScreen.SETTINGS)
        }
        if (pendingNavAction != null) {
            onConsumeNavAction()
        }
    }

    // Keep screen awake ONLY while a manually activated session is running
    val keepAwakeNow = state.isSessionActive && state.settings.keepScreenOnWhileActive
    DisposableEffect(keepAwakeNow) {
        onSetKeepScreenOn(keepAwakeNow)
        onDispose { onSetKeepScreenOn(false) }
    }

    // Check GitHub Releases & refresh media/overlay permissions on ON_RESUME
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshTelemetry()
        viewModel.showSnackbar(
            if (granted) {
                "Permiso Bluetooth concedido"
            } else {
                "Sin permiso Bluetooth: puedes seguir usando MI🤖AT manualmente"
            }
        )
    }

    val requestBtPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            viewModel.refreshTelemetry()
        }
    }

    LaunchedEffect(state.statusSnackbar) {
        val msg = state.statusSnackbar ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val resolvedMapPackage = remember(state.settings.defaultMapPackage, state.installedApps, context) {
        AppIntents.resolveDefaultNavPackage(context, state.settings.defaultMapPackage)
    }

    val defaultMapLabel = remember(resolvedMapPackage, state.settings.defaultMapPackage, state.installedApps, context) {
        val pkg = resolvedMapPackage.ifBlank { state.settings.defaultMapPackage }
        if (pkg.isBlank()) {
            "Navegador"
        } else {
            state.installedApps.firstOrNull { it.packageName == pkg }?.label
                ?: runCatching {
                    val pm = context.packageManager
                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                }.getOrDefault(pkg)
        }
    }

    val defaultMusicLabel = remember(state.linkedMediaPackage, state.installedApps, context) {
        val pkg = state.linkedMediaPackage
        if (pkg.isBlank()) {
            "Música / Radio"
        } else {
            state.installedApps.firstOrNull { it.packageName == pkg }?.label
                ?: runCatching {
                    val pm = context.packageManager
                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                }.getOrDefault(pkg)
        }
    }

    val launchNavigationWithQuery: (String, Rect?, Boolean) -> Unit = { query, targetBounds, preferSplit ->
        val pref = state.settings.defaultMapPackage
        val targetPkg = AppIntents.resolveDefaultNavPackage(context, pref)
        if (targetPkg.isNotBlank()) {
            viewModel.recordRecentAppLaunch(targetPkg)
        }
        // Ensure return bubble service is ready before bringing nav app to front
        FloatingReturnBubbleService.sync(
            context = context,
            enabled = state.settings.floatingReturnBubbleEnabled,
            linkedMediaPackage = state.linkedMediaPackage,
        )
        val launched = AppIntents.openNavigationSplitScreen(
            context = context,
            query = query,
            preferredPackage = pref,
            targetBounds = targetBounds,
            preferSplitScreen = preferSplit,
        )
        if (!launched) {
            viewModel.showSnackbar("No se encontró aplicación de Mapas / Navegación")
            viewModel.openDefaultAppPicker("map")
        }
    }

    val launchLinkedMediaDirect: () -> Unit = {
        val savedPkg = state.linkedMediaPackage
        if (savedPkg.isBlank()) {
            viewModel.openDefaultAppPicker("music")
        } else {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(savedPkg)
            if (launchIntent != null) {
                runCatching {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    viewModel.recordRecentAppLaunch(savedPkg)
                }.onFailure {
                    viewModel.showSnackbar("No se pudo abrir $defaultMusicLabel")
                }
            } else {
                viewModel.showSnackbar("No se encontró $defaultMusicLabel instalada")
                viewModel.openDefaultAppPicker("music")
            }
        }
    }

    val launchDefaultMusic: () -> Unit = {
        if (state.linkedMediaPackage.isNotBlank()) {
            launchLinkedMediaDirect()
        } else if (!AppIntents.openMusicApp(context, state.settings.defaultMusicPackage)) {
            viewModel.openDefaultAppPicker("music")
        }
    }

    val launchVoiceAssistant: () -> Unit = {
        viewModel.requestVoiceFocusBriefly()
        if (!AppIntents.openVoiceAssistantOrRecognizer(context)) {
            viewModel.showSnackbar("No se encontró asistente ni reconocimiento de voz")
        }
    }

    val baseConfiguration = LocalConfiguration.current
    val resolvedLocale = remember(state.settings.languagePreference, baseConfiguration) {
        LocaleHelper.resolveLocale(state.settings.languagePreference)
    }
    val localizedConfig = remember(resolvedLocale, baseConfiguration) {
        LocaleHelper.localizedConfiguration(baseConfiguration, resolvedLocale)
    }
    val localizedContext = remember(context, resolvedLocale) {
        val resourceCtx = LocaleHelper.createLocalizedContext(context, resolvedLocale)
        object : ContextWrapper(context) {
            override fun getResources() = resourceCtx.resources
        }
    }

    CompositionLocalProvider(
        LocalConfiguration provides localizedConfig,
        LocalContext provides localizedContext,
    ) {
        AutoLink5Theme(darkTheme = useDarkTheme) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { _ ->
                Column(modifier = Modifier.fillMaxSize()) {
                    // Main content area above the persistent Coolwalk bottom dock
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        AnimatedContent(
                            targetState = state.currentScreen,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(160)) },
                            label = "coolwalk_screen_transition",
                        ) { screen ->
                            when (screen) {
                                AppScreen.HUB -> {
                                    AnimatedContent(
                                        targetState = state.coolwalkViewMode,
                                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(160)) },
                                        label = "coolwalk_hub_view_transition",
                                    ) { mode ->
                                        when (mode) {
                                            CoolwalkViewMode.DASHBOARD -> CoolwalkDashboardScreen(
                                                state = state,
                                                resolvedMapPackage = resolvedMapPackage,
                                                defaultMapLabel = defaultMapLabel,
                                                linkedMediaLabel = defaultMusicLabel,
                                                loadAppIcon = viewModel::loadAppIcon,
                                                onSearchDestination = { query, bounds ->
                                                    launchNavigationWithQuery(query, bounds, true)
                                                },
                                                onOpenNavSplit = { bounds ->
                                                    launchNavigationWithQuery("", bounds, true)
                                                },
                                                onOpenNavFullScreen = {
                                                    launchNavigationWithQuery("", null, false)
                                                },
                                                onOpenNavPicker = { viewModel.openDefaultAppPicker("map") },
                                                onVoiceSearch = launchVoiceAssistant,
                                                onEditFavorites = { viewModel.openFavoriteEditor(true) },
                                                onOpenMediaApp = launchLinkedMediaDirect,
                                                onOpenMediaPicker = { viewModel.openDefaultAppPicker("music") },
                                                onMediaPrev = viewModel::mediaPrevious,
                                                onMediaPlayPause = viewModel::mediaPlayPause,
                                                onMediaNext = viewModel::mediaNext,
                                                onGrantMediaAccess = {
                                                    AppIntents.openNotificationListenerSettings(context)
                                                },
                                                onDismissMediaHint = viewModel::dismissMediaAccessHint,
                                            )

                                            CoolwalkViewMode.APP_DRAWER -> CoolwalkAppDrawerScreen(
                                                state = state,
                                                loadAppIcon = viewModel::loadAppIcon,
                                                onExitToLauncher = {
                                                    viewModel.releaseAudioBeforeExit()
                                                    if (!AppIntents.openCarLauncher(context)) {
                                                        onExitApp()
                                                    }
                                                },
                                                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                                onLaunchApp = { app ->
                                                    if (AppIntents.openInstalledApp(context, app.packageName, app.activityName)) {
                                                        viewModel.recordRecentAppLaunch(app.packageName)
                                                    } else {
                                                        viewModel.showSnackbar("No se pudo abrir ${app.label}")
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }

                                AppScreen.ACTIVE_CONSOLE -> ActiveConsoleScreen(
                                    state = state,
                                    onBackToHub = { viewModel.navigateTo(AppScreen.HUB) },
                                    onEndTrip = viewModel::deactivateSessionAndReturnToStandby,
                                    onOpenPhone = {
                                        if (!AppIntents.openDialer(context)) {
                                            viewModel.showSnackbar("No se encontró aplicación de Teléfono")
                                        }
                                    },
                                    onOpenMaps = { launchNavigationWithQuery("", null, true) },
                                    onOpenMusic = launchDefaultMusic,
                                    onOpenMessages = {
                                        if (!AppIntents.openMessagesApp(context)) {
                                            viewModel.showSnackbar("No se encontró aplicación de Mensajes")
                                        }
                                    },
                                    onOpenCalendar = {
                                        if (!AppIntents.openCalendarApp(context)) {
                                            viewModel.showSnackbar("No se encontró aplicación de Calendario")
                                        }
                                    },
                                    onOpenAndroidAuto = {
                                        if (!AppIntents.openAndroidAutoOrSettings(context)) {
                                            viewModel.showSnackbar("Android Auto no está instalado en este terminal")
                                        }
                                    },
                                    onOpenCast = {
                                        if (!AppIntents.openCastSettings(context)) {
                                            viewModel.showSnackbar("No se pudo abrir la proyección de pantalla")
                                        }
                                    },
                                    onOpenDiagnostics = { viewModel.navigateTo(AppScreen.DIAGNOSTICS) },
                                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                    onOpenCarLauncher = {
                                        if (!AppIntents.openCarLauncher(context)) {
                                            viewModel.showSnackbar("No se encontró Launcher de coche")
                                        }
                                    },
                                    onOpenCarRadio = {
                                        if (!AppIntents.openCarRadio(context)) {
                                            viewModel.showSnackbar("No se encontró MI-RADIO-V2 ni app de radio")
                                        }
                                    },
                                    onOpenVoiceCall = launchVoiceAssistant,
                                    loadAppIcon = viewModel::loadAppIcon,
                                    onLaunchInstalledApp = { app ->
                                        if (AppIntents.openInstalledApp(context, app.packageName, app.activityName)) {
                                            viewModel.recordRecentAppLaunch(app.packageName)
                                        } else {
                                            viewModel.showSnackbar("No se pudo abrir ${app.label}")
                                        }
                                    },
                                    onRefreshApps = viewModel::refreshInstalledApps,
                                    onSetCustomFilter = viewModel::setShowCustomAppsOnly,
                                    onOpenCustomizeApps = { viewModel.setCustomizeAppsDialogVisible(true) },
                                    onOpenSystemAppSettings = {
                                        if (!AppIntents.openSystemAppSettings(context)) {
                                            viewModel.navigateTo(AppScreen.SETTINGS)
                                        }
                                    },
                                    onExitApp = {
                                        viewModel.releaseAudioBeforeExit()
                                        onExitApp()
                                    },
                                    onMediaPrev = viewModel::mediaPrevious,
                                    onMediaPlayPause = viewModel::mediaPlayPause,
                                    onMediaNext = viewModel::mediaNext,
                                    onVolumeChange = viewModel::setMediaVolume,
                                )

                                AppScreen.SETTINGS -> SettingsScreen(
                                    state = state,
                                    defaultMapLabel = defaultMapLabel,
                                    defaultMusicLabel = defaultMusicLabel,
                                    onBack = viewModel::navigateBack,
                                    onOpenBtPicker = { viewModel.openBtPicker(true) },
                                    onOpenHotspotSettings = {
                                        if (!AppIntents.openHotspotSettings(context)) {
                                            viewModel.showSnackbar("No se pudieron abrir los ajustes de Zona Wi-Fi")
                                        }
                                    },
                                    onSimulateReconnectTest = viewModel::simulateCarReconnectTest,
                                    onSelectTheme = viewModel::updateThemePreference,
                                    onSelectLanguage = viewModel::updateLanguagePreference,
                                    onSelectDockSide = viewModel::updateDockSide,
                                    onSelectAudioRoute = viewModel::updateAudioRoute,
                                    onSelectDisplayPreset = viewModel::updateDisplayPreset,
                                    onToggleKeepScreenOn = viewModel::updateKeepScreenOn,
                                    onToggleRecommend5Ghz = viewModel::updateRecommend5Ghz,
                                    onToggleNotifyUsbOnly = viewModel::updateNotifyUsbOnly,
                                    onToggleVoiceAnnouncements = viewModel::updateVoiceAnnouncements,
                                    onTestVoiceAudioFocus = viewModel::testVoiceAudioFocus,
                                    onClearAuditLog = viewModel::clearAuditLog,
                                    onToggleFloatingDock = { enabled ->
                                        val ok = viewModel.setFloatingDockEnabled(enabled)
                                        if (!ok) {
                                            AppIntents.openOverlayPermissionSettings(context)
                                        }
                                    },
                                    onToggleFloatingReturnBubble = { enabled ->
                                        val ok = viewModel.setFloatingReturnBubbleEnabled(enabled)
                                        if (!ok) {
                                            AppIntents.openOverlayPermissionSettings(context)
                                        }
                                    },
                                    onOpenOverlayPermission = {
                                        AppIntents.openOverlayPermissionSettings(context)
                                    },
                                    onOpenMapPicker = { viewModel.openDefaultAppPicker("map") },
                                    onOpenMusicPicker = { viewModel.openDefaultAppPicker("music") },
                                    onOpenMediaListenerSettings = {
                                        AppIntents.openNotificationListenerSettings(context)
                                    },
                                    onOpenFavoritesEditor = { viewModel.openFavoriteEditor(true) },
                                    onToggleAutoCheckUpdates = viewModel::setAutoCheckUpdatesEnabled,
                                    onCheckUpdates = viewModel::checkForUpdates,
                                    onDownloadUpdate = { release -> viewModel.downloadUpdate(release, autoInstall = true) },
                                    onInstallUpdate = viewModel::installDownloadedApk,
                                    onSendTestAutoFixReport = viewModel::sendTestAutoFixReport,
                                    onRetryAutoFixReports = viewModel::retryAutoFixReports,
                                )

                                AppScreen.SAFE_MODE -> SafeModeScreen(
                                    state = state,
                                    onRetryReports = viewModel::retryAutoFixReports,
                                    onCheckUpdates = viewModel::checkForUpdates,
                                    onDownloadUpdate = { release -> viewModel.downloadUpdate(release, autoInstall = true) },
                                    onInstallUpdate = viewModel::installDownloadedApk,
                                    onExitSafeMode = viewModel::exitSafeMode,
                                    onCopiedNotice = viewModel::showSnackbar,
                                )

                                AppScreen.DIAGNOSTICS -> DiagnosticsScreen(
                                    state = state,
                                    onBack = viewModel::navigateBack,
                                    onRefresh = viewModel::refreshTelemetry,
                                    onRequestBtPermission = requestBtPermission,
                                    onOpenWifiSettings = { AppIntents.openWifiSettings(context) },
                                    onOpenBtSettings = { AppIntents.openBluetoothSettings(context) },
                                    onOpenCastSettings = { AppIntents.openCastSettings(context) },
                                )
                            }
                        }

                        // Persistent floating OTA update bubble/banner (untouched behavior)
                        val bannerTag = when (val upd = state.updateState) {
                            is UpdateUiState.UpdateAvailable -> upd.release.tagName
                            is UpdateUiState.Downloading -> upd.release.tagName
                            is UpdateUiState.ReadyToInstall -> upd.release.tagName
                            else -> null
                        }
                        val showFloatingUpdate = bannerTag != null &&
                            bannerTag != state.dismissedUpdateTag &&
                            (state.currentScreen == AppScreen.HUB || state.currentScreen == AppScreen.ACTIVE_CONSOLE)

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showFloatingUpdate,
                            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
                            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(180)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(top = 14.dp, start = 20.dp, end = 20.dp),
                        ) {
                            FloatingUpdateBanner(
                                updateState = state.updateState,
                                onDownloadAndInstall = { release -> viewModel.downloadUpdate(release, autoInstall = true) },
                                onInstallApk = viewModel::installDownloadedApk,
                                onDismiss = viewModel::dismissUpdateBanner,
                            )
                        }
                    }

                    // Persistent Coolwalk Bottom Navigation Dock (~72dp, translucent #16181D)
                    if (state.currentScreen != AppScreen.SAFE_MODE) {
                        CoolwalkBottomDock(
                            state = state,
                            loadAppIcon = viewModel::loadAppIcon,
                            onToggleViewMode = viewModel::toggleCoolwalkViewMode,
                            onVoiceClick = launchVoiceAssistant,
                            onLaunchRecentPackage = { pkg ->
                                if (AppIntents.openInstalledApp(context, pkg)) {
                                    viewModel.recordRecentAppLaunch(pkg)
                                } else {
                                    viewModel.showSnackbar("No se pudo abrir la aplicación")
                                }
                            },
                            onOpenDefaultMaps = { launchNavigationWithQuery("", null, true) },
                            onOpenDefaultMusic = launchDefaultMusic,
                            onOpenPhone = {
                                if (!AppIntents.openDialer(context)) {
                                    viewModel.showSnackbar("No se encontró aplicación de Teléfono")
                                }
                            },
                            onOpenSettings = {
                                if (state.currentScreen == AppScreen.SETTINGS) {
                                    viewModel.navigateBack()
                                } else {
                                    viewModel.navigateTo(AppScreen.SETTINGS)
                                }
                            },
                            onOpenDiagnostics = {
                                if (state.currentScreen == AppScreen.DIAGNOSTICS) {
                                    viewModel.navigateBack()
                                } else {
                                    viewModel.navigateTo(AppScreen.DIAGNOSTICS)
                                }
                            },
                        )
                    }
                }
            }

            if (state.showBtPickerDialog) {
                BluetoothDevicePickerDialog(
                    hasPermission = state.telemetry.hasBtPermission,
                    devices = state.telemetry.bondedDevices,
                    onRequestPermission = requestBtPermission,
                    onOpenSystemBluetooth = {
                        viewModel.openBtPicker(false)
                        AppIntents.openBluetoothSettings(context)
                    },
                    onSelectDevice = { dev ->
                        viewModel.selectPreferredBtDevice(dev.name, dev.address)
                    },
                    onDismiss = { viewModel.openBtPicker(false) },
                )
            }

            if (state.showCustomizeAppsDialog) {
                com.example.ui.screens.CustomizeAppsDialog(
                    installedApps = state.installedApps,
                    hiddenPackages = state.settings.hiddenAppPackages,
                    loadAppIcon = viewModel::loadAppIcon,
                    onToggleApp = viewModel::toggleAppVisibility,
                    onShowAll = viewModel::showAllAppsInDrawer,
                    onOpenSystemAppSettings = {
                        viewModel.setCustomizeAppsDialogVisible(false)
                        if (!AppIntents.openSystemAppSettings(context)) {
                            viewModel.navigateTo(AppScreen.SETTINGS)
                        }
                    },
                    onDismiss = { viewModel.setCustomizeAppsDialogVisible(false) },
                )
            }

            if (state.showFavoriteEditorDialog) {
                FavoriteDestinationsEditorDialog(
                    destinations = state.settings.favoriteDestinations,
                    onSave = viewModel::saveFavoriteDestinations,
                    onDismiss = { viewModel.openFavoriteEditor(false) },
                )
            }

            when (state.showDefaultAppPickerFor) {
                "map" -> DefaultAppPickerDialog(
                    title = "App de mapas por defecto",
                    installedApps = state.installedApps,
                    selectedPackage = state.settings.defaultMapPackage,
                    prioritizeNavApps = true,
                    loadAppIcon = viewModel::loadAppIcon,
                    onSelect = viewModel::setDefaultMapPackage,
                    onDismiss = { viewModel.openDefaultAppPicker(null) },
                )
                "music" -> DefaultAppPickerDialog(
                    title = "Vincular app multimedia",
                    installedApps = state.installedApps,
                    selectedPackage = state.linkedMediaPackage,
                    prioritizeMediaApps = true,
                    loadAppIcon = viewModel::loadAppIcon,
                    onSelect = viewModel::setDefaultMusicPackage,
                    onDismiss = { viewModel.openDefaultAppPicker(null) },
                )
            }
        }
    }
}

