package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthRepository
import com.example.data.auth.DemoAuthRepository
import com.example.data.model.Agent
import com.example.data.model.AppTab
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuthUser
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.MemberStatus
import com.example.data.model.MonthlyGrowthPoint
import com.example.data.model.ReportType
import com.example.data.model.UiStatus
import com.example.data.model.UserRole
import com.example.data.remote.FirebaseIntegrationContract
import com.example.data.repository.ClubRepository
import com.example.data.repository.CsvReportGenerator
import com.example.data.repository.InMemoryDemoClubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClubUiState(
    val currentUser: AuthUser? = null,
    val authStatus: UiStatus = UiStatus.Idle,
    val selectedTab: AppTab = AppTab.HOME,
    val showReportsScreen: Boolean = false,
    val visibleMembers: List<Member> = emptyList(),
    val visibleGroups: List<ClubGroup> = emptyList(),
    val visibleAgents: List<Agent> = emptyList(),
    val visibleMeetings: List<Meeting> = emptyList(),
    val growthSeries: List<MonthlyGrowthPoint> = emptyList(),
    val permittedTabs: List<AppTab> = listOf(AppTab.HOME, AppTab.PROFILE),
    val todayDate: String = FirebaseIntegrationContract.TODAY_REFERENCE_DATE,
    val snackbarMessage: String? = null
)

class ClubViewModel(
    private val authRepository: AuthRepository = DemoAuthRepository(),
    private val clubRepository: ClubRepository = InMemoryDemoClubRepository()
) : ViewModel() {

    private val authStatus = MutableStateFlow<UiStatus>(UiStatus.Idle)
    private val selectedTab = MutableStateFlow(AppTab.HOME)
    private val showReportsScreen = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private data class NavigationState(
        val authStatus: UiStatus,
        val selectedTab: AppTab,
        val showReportsScreen: Boolean,
        val snackbarMessage: String?
    )

    private val navFlow = combine(
        authStatus,
        selectedTab,
        showReportsScreen,
        snackbarMessage
    ) { status, tab, reports, snack ->
        NavigationState(status, tab, reports, snack)
    }

    val uiState: StateFlow<ClubUiState> = combine(
        authRepository.currentUser,
        navFlow,
        clubRepository.members,
        clubRepository.groups,
        clubRepository.agents,
        clubRepository.meetings,
        clubRepository.growthHistory
    ) { values ->
        val user = values[0] as AuthUser?
        val nav = values[1] as NavigationState
        @Suppress("UNCHECKED_CAST")
        val allMembers = values[2] as List<Member>
        @Suppress("UNCHECKED_CAST")
        val allGroups = values[3] as List<ClubGroup>
        @Suppress("UNCHECKED_CAST")
        val allAgents = values[4] as List<Agent>
        @Suppress("UNCHECKED_CAST")
        val allMeetings = values[5] as List<Meeting>
        @Suppress("UNCHECKED_CAST")
        val growth = values[6] as List<MonthlyGrowthPoint>

        // Strict Role-Based Access Scoping
        val scopedMembers: List<Member>
        val scopedGroups: List<ClubGroup>
        val scopedAgents: List<Agent>
        val scopedMeetings: List<Meeting>
        val tabs: List<AppTab>

        when (user?.role) {
            UserRole.ADMIN -> {
                scopedMembers = allMembers
                scopedGroups = allGroups
                scopedAgents = allAgents
                scopedMeetings = allMeetings
                tabs = listOf(AppTab.HOME, AppTab.MEMBERS, AppTab.GROUPS, AppTab.MEETINGS, AppTab.PROFILE)
            }

            UserRole.AGENT -> {
                val agentId = user.linkedAgentId.orEmpty()
                scopedMembers = allMembers.filter { it.assignedAgentId == agentId }
                scopedGroups = allGroups.filter { agentId in it.assignedAgentIds }
                val allowedGroupIds = scopedGroups.map { it.id }.toSet()
                scopedAgents = allAgents.filter { it.id == agentId }
                scopedMeetings = allMeetings.filter { it.groupId in allowedGroupIds }
                tabs = listOf(AppTab.HOME, AppTab.MEMBERS, AppTab.GROUPS, AppTab.MEETINGS, AppTab.PROFILE)
            }

            UserRole.MEMBER -> {
                val memberId = user.linkedMemberId.orEmpty()
                val ownMember = allMembers.filter { it.id == memberId }
                val ownRecord = ownMember.firstOrNull()
                scopedMembers = ownMember
                scopedGroups = if (ownRecord != null) allGroups.filter { it.id == ownRecord.groupId } else emptyList()
                scopedAgents = if (ownRecord != null) allAgents.filter { it.id == ownRecord.assignedAgentId } else emptyList()
                scopedMeetings = if (ownRecord != null) {
                    // Strip other members' private attendance records from Member view
                    allMeetings.filter { it.groupId == ownRecord.groupId }.map { mtg ->
                        val ownEntry = mtg.attendance[memberId]?.let { mapOf(memberId to it) } ?: emptyMap()
                        mtg.copy(attendance = ownEntry)
                    }
                } else {
                    emptyList()
                }
                tabs = listOf(AppTab.HOME, AppTab.MEETINGS, AppTab.PROFILE)
            }

            null -> {
                scopedMembers = emptyList()
                scopedGroups = emptyList()
                scopedAgents = emptyList()
                scopedMeetings = emptyList()
                tabs = listOf(AppTab.HOME, AppTab.PROFILE)
            }
        }

        val resolvedTab = if (nav.selectedTab in tabs) nav.selectedTab else AppTab.HOME

        ClubUiState(
            currentUser = user,
            authStatus = nav.authStatus,
            selectedTab = resolvedTab,
            showReportsScreen = nav.showReportsScreen && (user?.role == UserRole.ADMIN || user?.role == UserRole.AGENT),
            visibleMembers = scopedMembers,
            visibleGroups = scopedGroups,
            visibleAgents = scopedAgents,
            visibleMeetings = scopedMeetings,
            growthSeries = growth,
            permittedTabs = tabs,
            snackbarMessage = nav.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ClubUiState()
    )

    fun loginWithCredentials(identifier: String, password: String) {
        viewModelScope.launch {
            authStatus.value = UiStatus.Loading
            authRepository.signInWithCredentials(identifier, password)
                .onSuccess {
                    authStatus.value = UiStatus.Idle
                    selectedTab.value = AppTab.HOME
                    showReportsScreen.value = false
                    snackbarMessage.value = "Signed in as ${it.role.title} (${it.displayName})"
                }
                .onFailure { err ->
                    authStatus.value = UiStatus.Error(err.message ?: "Authentication failed")
                }
        }
    }

    fun loginAsDemoRole(role: UserRole) {
        viewModelScope.launch {
            authStatus.value = UiStatus.Loading
            authRepository.signInDemoRole(role)
                .onSuccess {
                    authStatus.value = UiStatus.Idle
                    selectedTab.value = AppTab.HOME
                    showReportsScreen.value = false
                    snackbarMessage.value = "Demo ${role.title} mode active"
                }
                .onFailure { err ->
                    authStatus.value = UiStatus.Error(err.message ?: "Unable to switch demo role")
                }
        }
    }

    fun clearAuthError() {
        if (authStatus.value is UiStatus.Error) {
            authStatus.value = UiStatus.Idle
        }
    }

    fun selectTab(tab: AppTab) {
        showReportsScreen.value = false
        selectedTab.value = tab
    }

    fun openReports() {
        val role = uiState.value.currentUser?.role
        if (role == UserRole.ADMIN || role == UserRole.AGENT) {
            showReportsScreen.value = true
        }
    }

    fun closeReports() {
        showReportsScreen.value = false
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            selectedTab.value = AppTab.HOME
            showReportsScreen.value = false
            authStatus.value = UiStatus.Idle
        }
    }

    fun showMessage(message: String) {
        snackbarMessage.value = message
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun addMember(
        name: String,
        mobileNumber: String,
        email: String,
        memberCode: String,
        assignedAgentId: String,
        groupId: String,
        joiningDate: String,
        status: MemberStatus,
        notes: String
    ) {
        val user = uiState.value.currentUser ?: return
        val resolvedAgentId = if (user.role == UserRole.AGENT) user.linkedAgentId ?: assignedAgentId else assignedAgentId
        clubRepository.addMember(
            name = name,
            mobileNumber = mobileNumber,
            email = email,
            memberCode = memberCode,
            assignedAgentId = resolvedAgentId,
            groupId = groupId,
            joiningDate = joiningDate,
            status = status,
            notes = notes
        )
        snackbarMessage.value = "Member $name added (demo session)"
    }

    fun updateMember(member: Member) {
        clubRepository.updateMember(member)
        snackbarMessage.value = "Updated ${member.name}"
    }

    fun deleteMember(member: Member) {
        clubRepository.deleteMember(member.id)
        snackbarMessage.value = "Removed ${member.name} from demo data"
    }

    fun createGroup(
        name: String,
        groupCode: String,
        adminName: String,
        assignedAgentIds: List<String>,
        description: String
    ) {
        clubRepository.createGroup(name, groupCode, adminName, assignedAgentIds, description)
        snackbarMessage.value = "Group $name created"
    }

    fun updateGroup(group: ClubGroup) {
        clubRepository.updateGroup(group)
        snackbarMessage.value = "Updated ${group.name}"
    }

    fun assignMemberToGroup(memberId: String, groupId: String) {
        clubRepository.assignMemberToGroup(memberId, groupId)
        snackbarMessage.value = "Member added to group"
    }

    fun removeMemberFromGroup(memberId: String) {
        clubRepository.removeMemberFromGroup(memberId)
        snackbarMessage.value = "Member removed from group"
    }

    fun deleteGroup(group: ClubGroup) {
        clubRepository.deleteGroup(group.id)
        snackbarMessage.value = "Deleted group ${group.name}"
    }

    fun scheduleMeeting(
        title: String,
        date: String,
        time: String,
        groupId: String,
        description: String
    ) {
        clubRepository.scheduleMeeting(title, date, time, groupId, description)
        snackbarMessage.value = "Scheduled \"$title\""
    }

    fun toggleAttendance(meetingId: String, memberId: String, status: AttendanceStatus) {
        clubRepository.setAttendance(meetingId, memberId, status)
    }

    fun deleteMeeting(meeting: Meeting) {
        clubRepository.deleteMeeting(meeting.id)
        snackbarMessage.value = "Deleted meeting \"${meeting.title}\""
    }

    fun updateOwnProfile(displayName: String, email: String, mobileNumber: String) {
        viewModelScope.launch {
            val current = uiState.value.currentUser ?: return@launch
            authRepository.updateOwnProfile(displayName, email, mobileNumber)
                .onSuccess { updated ->
                    if (current.role == UserRole.MEMBER && current.linkedMemberId != null) {
                        val existing = uiState.value.visibleMembers.firstOrNull { it.id == current.linkedMemberId }
                        if (existing != null) {
                            clubRepository.updateMember(
                                existing.copy(
                                    name = updated.displayName,
                                    email = updated.email,
                                    mobileNumber = updated.mobileNumber
                                )
                            )
                        }
                    }
                    snackbarMessage.value = "Profile updated for this demo session"
                }
                .onFailure {
                    snackbarMessage.value = it.message ?: "Unable to update profile"
                }
        }
    }

    fun buildCsvReport(reportType: ReportType): String {
        val state = uiState.value
        return CsvReportGenerator.generateCsv(
            reportType = reportType,
            members = state.visibleMembers,
            groups = state.visibleGroups,
            agents = state.visibleAgents,
            meetings = state.visibleMeetings
        )
    }
}
