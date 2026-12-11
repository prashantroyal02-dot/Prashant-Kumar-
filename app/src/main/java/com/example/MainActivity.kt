package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.model.UserRole
import com.example.ui.components.DgClubLogoMark
import com.example.ui.components.DgRoleBadge
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MeetingsScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DgClubTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState
import com.example.ui.viewmodel.ClubViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DgClubTheme {
                DgClubApp()
            }
        }
    }
}

@Composable
fun DgClubApp(viewModel: ClubViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val currentUser = state.currentUser
    if (currentUser == null) {
        LoginScreen(
            authStatus = state.authStatus,
            onLoginWithCredentials = viewModel::loginWithCredentials,
            onDemoRoleLogin = viewModel::loginAsDemoRole,
            onClearError = viewModel::clearAuthError
        )
    } else {
        AuthenticatedShell(
            state = state,
            snackbarHostState = snackbarHostState,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    state: ClubUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: ClubViewModel
) {
    val user = state.currentUser ?: return

    if (!state.showReportsScreen && state.selectedTab != AppTab.HOME) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && !state.showReportsScreen) {
                NavigationRail(
                    containerColor = DeepNavy,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.weight(0.1f))
                    state.permittedTabs.forEach { tab ->
                        val selected = state.selectedTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = ElectricBlue.copy(alpha = 0.22f),
                                unselectedIconColor = SlateTextSecondary,
                                unselectedTextColor = SlateTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DeepNavy,
                            titleContentColor = Color.White
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DgClubLogoMark(size = 34.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "DG CLUB AI",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                DgRoleBadge(role = user.role)
                            }
                        },
                        actions = {
                            if ((user.role == UserRole.ADMIN || user.role == UserRole.AGENT) && !state.showReportsScreen) {
                                IconButton(
                                    onClick = viewModel::openReports,
                                    modifier = Modifier.testTag("topbar_reports_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Assessment,
                                        contentDescription = "Open reports",
                                        tint = CyanAccent
                                    )
                                }
                            }
                            IconButton(
                                onClick = viewModel::signOut,
                                modifier = Modifier.testTag("topbar_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sign out",
                                    tint = SlateTextSecondary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail && !state.showReportsScreen) {
                        NavigationBar(
                            containerColor = NavySurface
                        ) {
                            state.permittedTabs.forEach { tab ->
                                val selected = state.selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanAccent,
                                        selectedTextColor = CyanAccent,
                                        indicatorColor = ElectricBlue.copy(alpha = 0.22f),
                                        unselectedIconColor = SlateTextSecondary,
                                        unselectedTextColor = SlateTextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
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
                    if (state.showReportsScreen) {
                        ReportsScreen(
                            state = state,
                            buildCsv = viewModel::buildCsvReport,
                            onExportStatusMessage = viewModel::showMessage,
                            onBack = viewModel::closeReports
                        )
                    } else {
                        when (state.selectedTab) {
                            AppTab.HOME -> HomeDashboardScreen(
                                state = state,
                                onOpenReports = viewModel::openReports,
                                onNavigateTab = viewModel::selectTab
                            )

                            AppTab.MEMBERS -> MembersScreen(
                                state = state,
                                onAddMember = viewModel::addMember,
                                onUpdateMember = viewModel::updateMember,
                                onDeleteMember = viewModel::deleteMember
                            )

                            AppTab.GROUPS -> GroupsScreen(
                                state = state,
                                onCreateGroup = viewModel::createGroup,
                                onUpdateGroup = viewModel::updateGroup,
                                onAssignMemberToGroup = viewModel::assignMemberToGroup,
                                onRemoveMemberFromGroup = viewModel::removeMemberFromGroup,
                                onDeleteGroup = viewModel::deleteGroup
                            )

                            AppTab.MEETINGS -> MeetingsScreen(
                                state = state,
                                onScheduleMeeting = viewModel::scheduleMeeting,
                                onToggleAttendance = viewModel::toggleAttendance,
                                onDeleteMeeting = viewModel::deleteMeeting
                            )

                            AppTab.PROFILE -> ProfileScreen(
                                state = state,
                                onUpdateProfile = viewModel::updateOwnProfile,
                                onOpenReports = viewModel::openReports,
                                onSignOut = viewModel::signOut
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.MEMBERS -> if (selected) Icons.Rounded.People else Icons.Outlined.People
    AppTab.GROUPS -> if (selected) Icons.Rounded.Group else Icons.Outlined.Group
    AppTab.MEETINGS -> if (selected) Icons.Rounded.Event else Icons.Outlined.Event
    AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
