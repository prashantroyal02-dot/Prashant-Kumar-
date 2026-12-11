package com.example.data.model

enum class UserRole(val title: String, val subtitle: String) {
    ADMIN("Admin", "Full club governance, analytics & reports"),
    AGENT("Agent", "Assigned members, groups & schedules"),
    MEMBER("Member", "Personal profile, group & attendance")
}

enum class MemberStatus(val label: String) {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    PENDING("Pending")
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    ABSENT("Absent")
}

data class AuthUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val mobileNumber: String,
    val role: UserRole,
    val linkedAgentId: String? = null,
    val linkedMemberId: String? = null,
    val isDemoAccount: Boolean = true
)

data class Agent(
    val id: String,
    val agentCode: String,
    val name: String,
    val mobileNumber: String,
    val email: String,
    val region: String
)

data class Member(
    val id: String,
    val memberCode: String,
    val name: String,
    val mobileNumber: String,
    val email: String,
    val assignedAgentId: String,
    val groupId: String,
    val joiningDate: String, // YYYY-MM-DD
    val status: MemberStatus,
    val notes: String = ""
)

data class ClubGroup(
    val id: String,
    val groupCode: String,
    val name: String,
    val adminName: String,
    val assignedAgentIds: List<String>,
    val description: String,
    val createdDate: String
)

data class Meeting(
    val id: String,
    val title: String,
    val date: String, // YYYY-MM-DD
    val time: String, // HH:mm AM/PM
    val groupId: String,
    val description: String,
    val attendance: Map<String, AttendanceStatus> = emptyMap()
)

data class MonthlyGrowthPoint(
    val monthLabel: String,
    val totalMembers: Int
)

sealed interface UiStatus {
    data object Idle : UiStatus
    data object Loading : UiStatus
    data class Error(val message: String) : UiStatus
}

enum class AppTab(val label: String) {
    HOME("Home"),
    MEMBERS("Members"),
    GROUPS("Groups"),
    MEETINGS("Meetings"),
    PROFILE("Profile")
}

enum class ReportType(val title: String) {
    OVERVIEW("Summary"),
    GROUP_WISE("Group-wise"),
    AGENT_WISE("Agent-wise"),
    ATTENDANCE("Attendance"),
    DATE_WISE("Date-wise")
}
