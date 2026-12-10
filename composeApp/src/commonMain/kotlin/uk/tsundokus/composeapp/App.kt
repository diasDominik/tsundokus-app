package uk.tsundokus.composeapp

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.serialization.modules.plus
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.plugin.module.dsl.koinConfiguration
import tsundokuapp.composeapp.generated.resources.Res
import tsundokuapp.composeapp.generated.resources.back
import tsundokuapp.composeapp.generated.resources.new_order
import uk.tsundokus.composeapp.deeplink.DeepLinkHandler
import uk.tsundokus.composeapp.deeplink.buildDeepLinkMatchers
import uk.tsundokus.composeapp.deeplink.matchOrNull
import uk.tsundokus.composeapp.di.TsundokuKoinApp
import uk.tsundokus.composeapp.navigation.FLOATING_BAR_GAP
import uk.tsundokus.composeapp.navigation.FLOATING_BAR_HEIGHT
import uk.tsundokus.composeapp.navigation.FloatingNavigationBar
import uk.tsundokus.composeapp.navigation.NavigationChrome
import uk.tsundokus.composeapp.navigation.PlatformBackHandler
import uk.tsundokus.composeapp.navigation.navigationChrome
import uk.tsundokus.composeapp.navigation.rememberScreenTopBarNavEntryDecorator
import uk.tsundokus.composeapp.navigation.usesFloatingNavigationBar
import uk.tsundokus.composeapp.share.ShareHandler
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.preferences.ThemeMode
import uk.tsundokus.core.presentation.navigation.FabAction
import uk.tsundokus.core.presentation.navigation.LocalBottomBarClearance
import uk.tsundokus.core.presentation.navigation.LocalTopBarActionsController
import uk.tsundokus.core.presentation.navigation.LoggedIn
import uk.tsundokus.core.presentation.navigation.ScreenWithFab
import uk.tsundokus.core.presentation.navigation.ScreenWithTopBar
import uk.tsundokus.core.presentation.navigation.TopBarAction
import uk.tsundokus.core.presentation.navigation.TopBarActionsController
import uk.tsundokus.core.presentation.navigation.TopLevelTab
import uk.tsundokus.core.presentation.util.ObserveAsEvents
import uk.tsundokus.core.presentation.util.isCommandOrControlPressed
import uk.tsundokus.core.presentation.util.rememberSnackbarController
import uk.tsundokus.features.authentication.presentation.navigation.SignIn
import uk.tsundokus.features.authentication.presentation.navigation.authGraph
import uk.tsundokus.features.authentication.presentation.navigation.authSerializersModule
import uk.tsundokus.features.orders.presentation.navigation.AddOrder
import uk.tsundokus.features.orders.presentation.navigation.EditOrder
import uk.tsundokus.features.orders.presentation.navigation.ExportOrders
import uk.tsundokus.features.orders.presentation.navigation.OrderDetail
import uk.tsundokus.features.orders.presentation.navigation.Orders
import uk.tsundokus.features.orders.presentation.navigation.ReadingList
import uk.tsundokus.features.orders.presentation.navigation.ReportDelay
import uk.tsundokus.features.orders.presentation.navigation.ScanToReceive
import uk.tsundokus.features.orders.presentation.navigation.SeriesDetail
import uk.tsundokus.features.orders.presentation.navigation.SeriesList
import uk.tsundokus.features.orders.presentation.navigation.SharedIsbnSource
import uk.tsundokus.features.orders.presentation.navigation.Stats
import uk.tsundokus.features.orders.presentation.navigation.ordersGraph
import uk.tsundokus.features.orders.presentation.navigation.ordersSerializersModule
import uk.tsundokus.features.settings.presentation.navigation.Settings
import uk.tsundokus.features.settings.presentation.navigation.settingsGraph
import uk.tsundokus.features.settings.presentation.navigation.settingsSerializersModule

private val savedStateConfiguration = SavedStateConfiguration {
    serializersModule = authSerializersModule + ordersSerializersModule + settingsSerializersModule
}

private val deepLinkMatchers = buildDeepLinkMatchers(devBaseUrl = BuildKonfig.BASE_URL_HTTP)

private const val NAV_TRANSITION_DURATION_MS = 300
private const val PREDICTIVE_POP_EXIT_TARGET_SCALE = 0.92f

private const val NAV_FADE_OUT_MS = 90

/** Shared-axis slide distance, as a fraction of the screen width (Material's ~30dp on a phone). */
private const val NAV_SLIDE_FRACTION = 12

private const val FADE_THROUGH_INITIAL_SCALE = 0.92f

/**
 * Opening a screen and going back: Material's shared-axis X. The outgoing screen is gone within the
 * first [NAV_FADE_OUT_MS] while both slide a short way, so the two never sit on top of each other half
 * transparent (a plain crossfade reads as a double exposure). Going back runs the same motion reversed.
 */
private fun sharedAxisTransition(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    val slide = tween<IntOffset>(NAV_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
    return ContentTransform(
        targetContentEnter =
            slideInHorizontally(slide) { width -> direction * width / NAV_SLIDE_FRACTION } +
                fadeIn(
                    tween(
                        durationMillis = NAV_TRANSITION_DURATION_MS - NAV_FADE_OUT_MS,
                        delayMillis = NAV_FADE_OUT_MS,
                        easing = LinearOutSlowInEasing,
                    ),
                ),
        initialContentExit =
            slideOutHorizontally(slide) { width -> -direction * width / NAV_SLIDE_FRACTION } +
                fadeOut(tween(NAV_FADE_OUT_MS, easing = FastOutLinearInEasing)),
    )
}

/** Switching tabs: Material's fade-through. Tabs are siblings, not a step deeper, so nothing slides. */
private val fadeThroughTransition: ContentTransform
    get() {
        val incoming =
            tween<Float>(
                durationMillis = NAV_TRANSITION_DURATION_MS - NAV_FADE_OUT_MS,
                delayMillis = NAV_FADE_OUT_MS,
                easing = LinearOutSlowInEasing,
            )
        return ContentTransform(
            targetContentEnter = fadeIn(incoming) + scaleIn(incoming, initialScale = FADE_THROUGH_INITIAL_SCALE),
            initialContentExit = fadeOut(tween(NAV_FADE_OUT_MS, easing = FastOutLinearInEasing)),
        )
    }

// All sub-animations share one duration: the predictive gesture scrubs the whole ContentTransform
// through a SeekableTransitionState, and mismatched durations hitch on settle.
private val predictivePopTransition: ContentTransform
    get() =
        ContentTransform(
            targetContentEnter = fadeIn(tween(NAV_TRANSITION_DURATION_MS)),
            initialContentExit =
                scaleOut(
                    targetScale = PREDICTIVE_POP_EXIT_TARGET_SCALE,
                    animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                ) + fadeOut(tween(NAV_TRANSITION_DURATION_MS)),
        )

@Composable
private fun rememberEntryDecorators(backStack: NavBackStack<NavKey>): List<NavEntryDecorator<NavKey>> =
    listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
        // Last = innermost: the top bar composes inside the saveable-state/ViewModel scopes.
        rememberScreenTopBarNavEntryDecorator(backStack),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    // Book covers. Coil's defaults do the heavy lifting — a memory cache sized to the device and, off
    // the web, a bounded disk cache — so each cover is downloaded once per device. On the web the
    // browser's HTTP cache plays the disk cache, fed by the server's year-long cache headers.
    setSingletonImageLoaderFactory { context ->
        ImageLoader
            .Builder(context)
            .components { add(KtorNetworkFetcherFactory()) }
            .build()
    }
    KoinApplication(
        configuration = koinConfiguration<TsundokuKoinApp>(),
    ) {
        val mainViewModel = koinViewModel<MainViewModel>()

        val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
        val darkTheme =
            when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
        TsundokuTheme(darkTheme = darkTheme) {
            val sessionState by mainViewModel.sessionState.collectAsStateWithLifecycle()

            // Wait for the persisted session to resolve before choosing a start screen,
            // otherwise a logged-in user briefly lands on (and is stuck at) sign-in.
            if (sessionState == SessionState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@TsundokuTheme
            }

            val isLoggedIn by mainViewModel.isLoggedIn.collectAsStateWithLifecycle()
            val accountName by mainViewModel.accountName.collectAsStateWithLifecycle()
            val accountEmail by mainViewModel.accountEmail.collectAsStateWithLifecycle()

            val startDestination: NavKey = if (sessionState == SessionState.Authenticated) Orders else SignIn
            val backStack = rememberNavBackStack(configuration = savedStateConfiguration, startDestination)
            val currentKey = backStack.lastOrNull()

            // Bridge the browser Back button to the Nav3 back stack (web only; no-op elsewhere).
            // Enabled only when there is something to pop — at the root, Back keeps the user in the
            // app instead of unloading it.
            PlatformBackHandler(
                enabled = backStack.size > 1,
                onBack = { backStack.removeLastOrNull() },
            )

            ObserveAsEvents(mainViewModel.isLoggedIn) { loggedIn ->
                if (!loggedIn && currentKey is LoggedIn) {
                    backStack.clear()
                    backStack.add(SignIn)
                }
            }

            // Auth targets get a homogeneous auth stack ([SignIn, key]), so the auth NavDisplay never holds
            // logged-in keys it can't render.
            fun openFromOutside(navKey: NavKey) {
                when {
                    navKey is LoggedIn && mainViewModel.isLoggedIn.value -> {
                        backStack.clear()
                        backStack.add(Orders)
                        backStack.add(navKey)
                    }

                    navKey is LoggedIn -> {
                        mainViewModel.setPendingPostAuthNavKey(navKey)
                        backStack.clear()
                        backStack.add(SignIn)
                    }

                    else -> {
                        backStack.clear()
                        backStack.add(SignIn)
                        backStack.add(navKey)
                    }
                }
            }

            DisposableEffect(Unit) {
                DeepLinkHandler.listener = listener@{ uri ->
                    openFromOutside(deepLinkMatchers.matchOrNull(uri) ?: return@listener)
                }
                ShareHandler.listener = { shared ->
                    val source =
                        when (shared) {
                            is ShareHandler.Shared.Text -> SharedIsbnSource.Text(shared.text)
                            is ShareHandler.Shared.Image -> SharedIsbnSource.Image(shared.uri)
                        }
                    openFromOutside(AddOrder(shared = source))
                }
                onDispose {
                    DeepLinkHandler.listener = null
                    ShareHandler.listener = null
                }
            }

            val topLevelTabs = remember { listOf(Orders, SeriesList, ReadingList, Stats, Settings) }

            // Drop the whole current tab section, not just the tab key — otherwise its detail
            // entries outlive it and resurface full-screen when backing out of the new tab.
            fun openTab(tab: NavKey) {
                val tabIndex = backStack.indexOfLast { it is TopLevelTab }
                if (tabIndex >= 0) {
                    while (backStack.size > tabIndex) backStack.removeLastOrNull()
                }
                backStack.add(tab)
            }
            val snackbarHostState = remember { SnackbarHostState() }
            // Lives with the shell, not with a screen, so a screen can post a message on its way out.
            val snackbar = rememberSnackbarController(snackbarHostState)

            if (currentKey is LoggedIn) {
                val topBarActions = remember { TopBarActionsController() }
                // Hide the navigation bar while typing: the keyboard already owns the bottom of the
                // screen, and stacking the bar on top of it would eat another ~88dp from the screen
                // the user is filling in.
                val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                // A screen closed with ✕ is a task the user finishes or abandons — a form like Add
                // order. Offering the tabs there let one tap throw away what was typed: switching
                // tabs drops the screen without its unsaved-changes guard ever being asked. Without
                // the bar, the ✕ (and Back) are the way out, and both go through that guard.
                val isTaskScreen = (currentKey as? ScreenWithTopBar)?.topBarAction == TopBarAction.Close
                val adaptiveInfo = currentWindowAdaptiveInfoV2()
                val chrome =
                    navigationChrome(
                        windowSizeClass = adaptiveInfo.windowSizeClass,
                        suiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(adaptiveInfo),
                        floatingSupported = usesFloatingNavigationBar,
                        hidden = isKeyboardOpen || isTaskScreen,
                    )
                val floatingBar = chrome is NavigationChrome.Floating
                val fabBesideBar = (chrome as? NavigationChrome.Floating)?.fabBesideBar == true
                val navigationSuiteType = (chrome as? NavigationChrome.Suite)?.type ?: NavigationSuiteType.None
                // The tab the stack is currently under, not just the top key: a detail entry
                // stacked on a tab must keep that tab lit.
                val activeTab = backStack.lastOrNull { it is TopLevelTab }
                val fabScreen = (currentKey as? ScreenWithFab)?.takeUnless { topBarActions.isFabHiddenFor(currentKey) }
                val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val barBackdrop = rememberHazeState()
                val barClearance =
                    if (floatingBar) navigationBarInset + FLOATING_BAR_GAP + FLOATING_BAR_HEIGHT else 0.dp
                // Desktop and web have no back gesture and no hardware back key, so the shell offers
                // the two shortcuts people reach for: Escape to leave a screen, Ctrl/Cmd+N to start
                // an order. Escape is routed through the current screen's own close handler when it
                // has published one, so the add/edit form still gets to ask about unsaved changes
                // instead of being popped out from under the user.
                val shellShortcuts =
                    Modifier.onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when {
                            event.key == Key.Escape -> {
                                val close = topBarActions.overrideFor(currentKey)?.onNavigationClick
                                when {
                                    close != null -> close()
                                    backStack.size > 1 -> backStack.removeLastOrNull()
                                    else -> return@onPreviewKeyEvent false
                                }
                                true
                            }

                            event.isCommandOrControlPressed && event.key == Key.N -> {
                                // Only where the FAB offers the same thing, so the shortcut never
                                // stacks a second Add-order screen on top of the first.
                                if (fabScreen?.fabAction == FabAction.AddOrder) {
                                    backStack.add(AddOrder())
                                    true
                                } else {
                                    false
                                }
                            }

                            else -> false
                        }
                    }
                NavigationSuiteScaffold(
                    // Lifts the whole shell above the keyboard. Applied here, at the node flush with
                    // the window, so the padding equals the keyboard height exactly.
                    modifier = Modifier.imePadding().then(shellShortcuts),
                    navigationSuiteType = navigationSuiteType,
                    navigationItems = {
                        topLevelTabs.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationSuiteItem(
                                // The store screenshot test (androidApp androidTest) finds tabs by this.
                                modifier = Modifier.testTag("tab:$tab"),
                                selected = selected,
                                onClick = { openTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                                        contentDescription = tab.label.asString(),
                                    )
                                },
                                label = null,
                            )
                        }
                    },
                    primaryActionContent = {
                        when {
                            // The floating bar's button sits in the content Scaffold, above the bar.
                            floatingBar -> Unit

                            fabScreen != null -> {
                                AddOrderFab(fabScreen, onAddOrder = { backStack.add(AddOrder()) }, Modifier.padding(start = 16.dp))
                            }

                            navigationSuiteType != NavigationSuiteType.NavigationBar -> {
                                // Reserve the FAB's footprint so the rail/drawer items don't jump
                                // vertically when the FAB is shown/hidden across tabs.
                                Spacer(modifier = Modifier.padding(start = 16.dp).size(56.dp))
                            }
                        }
                    },
                ) {
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(
                                snackbarHostState,
                                Modifier.padding(bottom = if (floatingBar) FLOATING_BAR_GAP + FLOATING_BAR_HEIGHT else 0.dp),
                            )
                        },
                        floatingActionButton = {
                            if (floatingBar && !fabBesideBar && fabScreen != null) {
                                AddOrderFab(
                                    fabScreen,
                                    onAddOrder = { backStack.add(AddOrder()) },
                                    Modifier.padding(bottom = FLOATING_BAR_GAP + FLOATING_BAR_HEIGHT),
                                    overFloatingBar = true,
                                )
                            }
                        },
                    ) { padding ->
                        val layoutDirection = LocalLayoutDirection.current
                        // With the floating bar, screens run to the bottom edge and scroll underneath it.
                        val contentPadding =
                            if (floatingBar) {
                                PaddingValues(
                                    start = padding.calculateStartPadding(layoutDirection),
                                    top = padding.calculateTopPadding(),
                                    end = padding.calculateEndPadding(layoutDirection),
                                )
                            } else {
                                padding
                            }
                        CompositionLocalProvider(
                            LocalTopBarActionsController provides topBarActions,
                            LocalBottomBarClearance provides barClearance,
                        ) {
                            NavDisplay(
                                modifier = Modifier.fillMaxSize().padding(contentPadding).hazeSource(barBackdrop),
                                backStack = backStack,
                                onBack = { backStack.removeLastOrNull() },
                                entryDecorators = rememberEntryDecorators(backStack),
                                transitionSpec = {
                                    if (backStack.lastOrNull() is TopLevelTab) {
                                        fadeThroughTransition
                                    } else {
                                        sharedAxisTransition(forward = true)
                                    }
                                },
                                popTransitionSpec = { sharedAxisTransition(forward = false) },
                                predictivePopTransitionSpec = { _ -> predictivePopTransition },
                                entryProvider = entryProvider {
                                    ordersGraph(
                                        backStack = backStack,
                                        onOpenOrder = { backStack.add(OrderDetail(it)) },
                                        onAddOrder = { route -> backStack.add(route) },
                                        onScanToReceive = { backStack.add(ScanToReceive) },
                                        onOpenSeries = { backStack.add(SeriesDetail(it)) },
                                        onEditOrder = { backStack.add(EditOrder(it)) },
                                        onReportDelay = { backStack.add(ReportDelay(it)) },
                                        onOpenReading = { openTab(ReadingList) },
                                        onBack = { backStack.removeLastOrNull() },
                                        snackbar = snackbar,
                                    )
                                    settingsGraph(
                                        backStack = backStack,
                                        onSignedOut = {
                                            mainViewModel.onDeliberateSignOut()
                                            backStack.clear()
                                            backStack.add(SignIn)
                                        },
                                        onOpenExport = { backStack.add(ExportOrders) },
                                        // Generated into this module: it is the one that depends on every library.
                                        loadLicenses = { Res.readBytes("files/aboutlibraries.json").decodeToString() },
                                        onBack = { backStack.removeLastOrNull() },
                                        snackbarHostState = snackbarHostState,
                                        accountName = accountName,
                                        accountEmail = accountEmail,
                                    )
                                },
                            )
                        }
                    }
                    if (floatingBar) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(bottom = navigationBarInset + FLOATING_BAR_GAP),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            FloatingNavigationBar(backdrop = barBackdrop, modifier = Modifier.weight(1f, fill = false)) {
                                topLevelTabs.forEach { tab ->
                                    val selected = activeTab == tab
                                    ShortNavigationBarItem(
                                        modifier = Modifier.weight(1f).testTag("tab:$tab"),
                                        selected = selected,
                                        onClick = { openTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                                contentDescription = tab.label.asString(),
                                            )
                                        },
                                        label = null,
                                    )
                                }
                            }
                            if (fabBesideBar && fabScreen != null) {
                                AddOrderFab(
                                    fabScreen,
                                    onAddOrder = { backStack.add(AddOrder()) },
                                    Modifier.padding(end = 16.dp, bottom = (FLOATING_BAR_HEIGHT - 56.dp) / 2),
                                    overFloatingBar = true,
                                )
                            }
                        }
                    }
                }
            } else {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (currentKey != SignIn) {
                            TopAppBar(
                                title = { },
                                navigationIcon = {
                                    IconButton(onClick = { backStack.removeLastOrNull() }) {
                                        Icon(
                                            imageVector = TsundokuIcons.ArrowBack,
                                            contentDescription = stringResource(Res.string.back),
                                        )
                                    }
                                },
                            )
                        }
                    },
                ) { padding ->
                    NavDisplay(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        backStack = backStack,
                        entryDecorators = rememberEntryDecorators(backStack),
                        transitionSpec = { sharedAxisTransition(forward = true) },
                        popTransitionSpec = { sharedAxisTransition(forward = false) },
                        predictivePopTransitionSpec = { _ -> predictivePopTransition },
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = entryProvider {
                            authGraph(
                                backStack = backStack,
                                onAuthSuccess = {
                                    mainViewModel.reconcileAfterLogin()
                                    backStack.clear()
                                    backStack.add(Orders)
                                    mainViewModel.consumePendingPostAuthNavKey()?.let(backStack::add)
                                },
                                snackbarHostState = snackbarHostState,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AddOrderFab(
    fabScreen: ScreenWithFab,
    onAddOrder: () -> Unit,
    modifier: Modifier = Modifier,
    overFloatingBar: Boolean = false,
) {
    FloatingActionButton(
        modifier = modifier,
        // Round with a light shadow, so it sits with the pill-shaped glass bar instead of towering over it.
        shape = if (overFloatingBar) CircleShape else FloatingActionButtonDefaults.shape,
        elevation =
            if (overFloatingBar) FloatingActionButtonDefaults.loweredElevation() else FloatingActionButtonDefaults.elevation(),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        onClick = {
            when (fabScreen.fabAction) {
                FabAction.AddOrder -> onAddOrder()
            }
        },
    ) {
        Icon(
            imageVector = TsundokuIcons.Add,
            contentDescription = stringResource(Res.string.new_order),
        )
    }
}
