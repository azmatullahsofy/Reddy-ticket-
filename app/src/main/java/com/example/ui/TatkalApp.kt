package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.ui.components.PrivacyPermissionsDialog
import com.example.ui.i18n.copyFor
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PassengersScreen
import com.example.ui.screens.SpeedDeckScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.TripsScreen
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun TatkalApp(
    viewModel: TatkalViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = copyFor(state.language)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var autoOpenNewTrip by remember { mutableStateOf(false) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val destinations = listOf(
        NavDestination(AppTab.HOME, copy.navPrep, Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_home"),
        NavDestination(AppTab.TRIPS, copy.navTrips, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_trips"),
        NavDestination(AppTab.PASSENGERS, copy.navPassengers, Icons.Rounded.Group, Icons.Outlined.Group, "nav_passengers"),
        NavDestination(AppTab.DECK, copy.navDeck, Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_deck"),
        NavDestination(AppTab.TOOLS, copy.navTools, Icons.Rounded.Calculate, Icons.Outlined.Calculate, "nav_tools")
    )

    BackHandler(enabled = state.currentTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                    ) {
                        destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = state.currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                copy = copy,
                                onSelectSlot = viewModel::selectSlot,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onLaunchSpeedDeck = { viewModel.selectTab(AppTab.DECK) },
                                onOpenTools = { viewModel.selectTab(AppTab.TOOLS) },
                                onAddFirstTrip = {
                                    autoOpenNewTrip = true
                                    viewModel.selectTab(AppTab.TRIPS)
                                },
                                onOpenPrivacy = { showPrivacyDialog = true }
                            )

                            AppTab.TRIPS -> TripsScreen(
                                trips = state.trips,
                                passengers = state.passengers,
                                activeTripId = state.activeTrip?.id ?: 0L,
                                copy = copy,
                                autoOpenNewEditor = autoOpenNewTrip,
                                onAutoOpenConsumed = { autoOpenNewTrip = false },
                                onSaveTrip = { trip, makeActive ->
                                    viewModel.saveTrip(trip, makeActive)
                                    showMessage("Trip added: ${trip.fromCode} → ${trip.toCode}")
                                },
                                onDuplicateTrip = {
                                    viewModel.duplicateTrip(it)
                                    showMessage("Trip duplicated")
                                },
                                onDeleteTrip = {
                                    viewModel.deleteTrip(it)
                                    showMessage("Trip removed")
                                },
                                onSetActiveTrip = {
                                    viewModel.setActiveTrip(it)
                                    showMessage("Active trip updated")
                                },
                                onLaunchDeckForTrip = { id ->
                                    viewModel.setActiveTrip(id)
                                    viewModel.selectTab(AppTab.DECK)
                                }
                            )

                            AppTab.PASSENGERS -> PassengersScreen(
                                passengers = state.passengers,
                                copy = copy,
                                onSavePassenger = {
                                    viewModel.savePassenger(it)
                                    showMessage("Traveler added: ${it.fullName}")
                                },
                                onDeletePassenger = {
                                    viewModel.deletePassenger(it)
                                    showMessage("Traveler removed")
                                }
                            )

                            AppTab.DECK -> SpeedDeckScreen(
                                state = state,
                                copy = copy,
                                onToggleDeckItem = viewModel::toggleDeckChecked,
                                onResetChecked = viewModel::resetDeckChecked,
                                onToggleChecklist = viewModel::toggleChecklist,
                                onAddFirstTrip = {
                                    autoOpenNewTrip = true
                                    viewModel.selectTab(AppTab.TRIPS)
                                }
                            )

                            AppTab.TOOLS -> ToolsScreen(
                                language = state.language
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        PrivacyPermissionsDialog(
            isHindi = state.language == AppLanguage.HI,
            onDismiss = { showPrivacyDialog = false },
            onClearAllData = {
                viewModel.clearAllSessionData()
                showPrivacyDialog = false
                showMessage(
                    if (state.language == AppLanguage.HI) "Session data clear ho gaya"
                    else "Session data cleared"
                )
            }
        )
    }
}
