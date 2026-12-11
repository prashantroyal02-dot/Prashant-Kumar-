package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.AttendanceStatus
import com.example.data.model.MemberStatus
import com.example.data.model.UserRole
import com.example.ui.components.DgAttendanceChip
import com.example.ui.components.DgAvatarInitials
import com.example.ui.components.DgDemoBanner
import com.example.ui.components.DgEmptyState
import com.example.ui.components.DgRoleBadge
import com.example.ui.components.DgSectionHeader
import com.example.ui.components.DgStatCard
import com.example.ui.components.DgStatusChip
import com.example.ui.components.GroupPerformanceChartCard
import com.example.ui.components.MeetingAttendanceChartCard
import com.example.ui.components.MemberGrowthChartCard
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState

@Composable
fun HomeDashboardScreen(
    state: ClubUiState,
    onOpenReports: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser ?: return
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp)) {
                HeroGreetingCard(
                    userName = user.displayName,
                    role = user.role,
                    todayDate = state.todayDate,
                    showReportsButton = user.role == UserRole.ADMIN || user.role == UserRole.AGENT,
                    onOpenReports = onOpenReports
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 680.dp)) {
                DgDemoBanner()
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 680.dp)) {
                ApkDownloadCard()
            }
        }

        when (user.role) {
            UserRole.ADMIN -> {
                val totalMembers = state.visibleMembers.size
                val activeMembers = state.visibleMembers.count { it.status == MemberStatus.ACTIVE }
                val inactiveMembers = state.visibleMembers.count { it.status == MemberStatus.INACTIVE }
                val totalAgents = state.visibleAgents.size
                val totalGroups = state.visibleGroups.size
                val todaysNewJoining = state.visibleMembers.count { it.joiningDate == state.todayDate }
                val todaysMeetings = state.visibleMeetings.count { it.date == state.todayDate }
                val presentMarks = state.visibleMeetings.sumOf { m -> m.attendance.values.count { it == AttendanceStatus.PRESENT } }
                val totalMarks = state.visibleMeetings.sumOf { m -> m.attendance.size }
                val attendanceRate = if (totalMarks > 0) (presentMarks * 100) / totalMarks else 0

                item {
                    Column(
                        modifier = Modifier.widthIn(max = 680.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DgSectionHeader(
                            title = "Club Overview",
                            actionLabel = "Reports & CSV",
                            onActionClick = onOpenReports
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Total Members",
                                value = "$totalMembers",
                                subtitle = "All enrolled profiles",
                                icon = Icons.Rounded.Groups,
                                accentColor = ElectricBlue,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "Active Members",
                                value = "$activeMembers",
                                subtitle = "Verified active",
                                icon = Icons.Rounded.CheckCircle,
                                accentColor = EmeraldActive,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Inactive Members",
                                value = "$inactiveMembers",
                                subtitle = "Needs follow-up",
                                icon = Icons.Rounded.PersonOff,
                                accentColor = RoseInactive,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "Total Agents",
                                value = "$totalAgents",
                                subtitle = "Active coordinators",
                                icon = Icons.Rounded.SupportAgent,
                                accentColor = CyanAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Total Groups",
                                value = "$totalGroups",
                                subtitle = "Operational chapters",
                                icon = Icons.Rounded.Group,
                                accentColor = IndigoAccent,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "Today's New Joining",
                                value = "$todaysNewJoining",
                                subtitle = state.todayDate,
                                icon = Icons.Rounded.PersonAdd,
                                accentColor = AmberPending,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Today's Meetings",
                                value = "$todaysMeetings",
                                subtitle = "Scheduled today",
                                icon = Icons.Rounded.Today,
                                accentColor = CyanAccent,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "Attendance Summary",
                                value = "$attendanceRate%",
                                subtitle = "$presentMarks/$totalMarks present",
                                icon = Icons.Rounded.EventAvailable,
                                accentColor = EmeraldActive,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        MemberGrowthChartCard(points = state.growthSeries)
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        GroupPerformanceChartCard(
                            groups = state.visibleGroups,
                            members = state.visibleMembers
                        )
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        MeetingAttendanceChartCard(meetings = state.visibleMeetings)
                    }
                }
            }

            UserRole.AGENT -> {
                val myMembers = state.visibleMembers
                val activeCount = myMembers.count { it.status == MemberStatus.ACTIVE }
                val myGroups = state.visibleGroups
                val todaysMeetings = state.visibleMeetings.count { it.date == state.todayDate }
                val presentMarks = state.visibleMeetings.sumOf { m -> m.attendance.values.count { it == AttendanceStatus.PRESENT } }
                val totalMarks = state.visibleMeetings.sumOf { m -> m.attendance.size }
                val rate = if (totalMarks > 0) (presentMarks * 100) / totalMarks else 0

                item {
                    Column(
                        modifier = Modifier.widthIn(max = 680.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DgSectionHeader(
                            title = "Agent Workspace",
                            actionLabel = "My Members",
                            onActionClick = { onNavigateTab(AppTab.MEMBERS) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Assigned Members",
                                value = "${myMembers.size}",
                                subtitle = "$activeCount active",
                                icon = Icons.Rounded.Groups,
                                accentColor = ElectricBlue,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "My Groups",
                                value = "${myGroups.size}",
                                subtitle = "Scoped access only",
                                icon = Icons.Rounded.Group,
                                accentColor = CyanAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DgStatCard(
                                title = "Today's Meetings",
                                value = "$todaysMeetings",
                                subtitle = "${state.visibleMeetings.size} total scheduled",
                                icon = Icons.Rounded.Today,
                                accentColor = IndigoAccent,
                                modifier = Modifier.weight(1f)
                            )
                            DgStatCard(
                                title = "Attendance Report",
                                value = "$rate%",
                                subtitle = "$presentMarks/$totalMarks marked",
                                icon = Icons.Rounded.TrendingUp,
                                accentColor = EmeraldActive,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        DgSectionHeader(
                            title = "Assigned Members & Joining Dates",
                            actionLabel = "Manage",
                            onActionClick = { onNavigateTab(AppTab.MEMBERS) }
                        )
                    }
                }

                items(myMembers.take(5), key = { it.id }) { member ->
                    val groupName = state.visibleGroups.firstOrNull { it.id == member.groupId }?.name ?: "Unassigned"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DgAvatarInitials(name = member.name, accentColor = ElectricBlue)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "$groupName • Joined ${member.joiningDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary
                                )
                            }
                            DgStatusChip(status = member.status)
                        }
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        MeetingAttendanceChartCard(meetings = state.visibleMeetings)
                    }
                }
            }

            UserRole.MEMBER -> {
                val ownMember = state.visibleMembers.firstOrNull()
                val myGroup = state.visibleGroups.firstOrNull()
                val myAgent = state.visibleAgents.firstOrNull()

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DgAvatarInitials(name = user.displayName, accentColor = CyanAccent, size = 48.dp)
                                    Column {
                                        Text(user.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = ownMember?.memberCode ?: "MEMBER",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMono,
                                            color = CyanAccent
                                        )
                                    }
                                }
                                ownMember?.let { DgStatusChip(status = it.status) }
                            }
                            Text(
                                text = "Joined: ${ownMember?.joiningDate ?: "-"} • ${user.mobileNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                            OutlinedButton(
                                onClick = { onNavigateTab(AppTab.PROFILE) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("member_edit_profile_shortcut")
                            ) {
                                Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Permitted Profile Info")
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Assigned Group", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                                Text(
                                    text = myGroup?.name ?: "Not assigned",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = myGroup?.groupCode ?: "-",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent
                                )
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Assigned Agent", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                                Text(
                                    text = myAgent?.name ?: "Unassigned",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = myAgent?.mobileNumber ?: "-",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        DgSectionHeader(
                            title = "My Attendance & Schedule",
                            actionLabel = "All Meetings",
                            onActionClick = { onNavigateTab(AppTab.MEETINGS) }
                        )
                    }
                }

                if (state.visibleMeetings.isEmpty()) {
                    item {
                        Box(modifier = Modifier.widthIn(max = 680.dp)) {
                            DgEmptyState(
                                icon = Icons.Rounded.EventAvailable,
                                title = "No meetings scheduled",
                                subtitle = "Your group has no scheduled meetings yet."
                            )
                        }
                    }
                } else {
                    items(state.visibleMeetings, key = { it.id }) { meeting ->
                        val myStatus = ownMember?.let { meeting.attendance[it.id] }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(meeting.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${meeting.date} • ${meeting.time}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextSecondary
                                    )
                                }
                                if (myStatus != null) {
                                    DgAttendanceChip(status = myStatus)
                                } else {
                                    Text(
                                        text = "Pending",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberPending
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

@Composable
private fun HeroGreetingCard(
    userName: String,
    role: UserRole,
    todayDate: String,
    showReportsButton: Boolean,
    onOpenReports: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_dg_hero_banner_1796920130814),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.90f),
                            DeepNavy.copy(alpha = 0.72f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DgRoleBadge(role = role)
                Text(
                    text = todayDate,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMono,
                    color = SlateTextSecondary
                )
            }
            Text(
                text = "Welcome back, $userName",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = role.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )
            if (showReportsButton) {
                Button(
                    onClick = onOpenReports,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.testTag("open_reports_button")
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Reports & CSV Export")
                }
            }
        }
    }
}

@Composable
fun ApkDownloadCard(modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("apk_download_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyanAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Download APK",
                    tint = CyanAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Download App APK",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "DG CLUB AI v1.0 • Ready for Android Installation",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
            }
            Button(
                onClick = { showDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                modifier = Modifier.testTag("open_apk_dialog_button")
            ) {
                Text("Get APK", color = DeepNavy, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = DeepNavy,
            titleContentColor = Color.White,
            textContentColor = SlateTextSecondary,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Android, contentDescription = null, tint = CyanAccent)
                    Text("Download & Install DG CLUB AI APK")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("You can easily export and download the official Android APK for your device:")
                    Text("1. Tap the Settings (⚙️) menu at the top right of AI Studio.")
                    Text("2. Open the Publish / Export tab.")
                    Text("3. Tap Generate APK to download the installable Android package (.apk) to your phone.")
                    Text("Package ID: com.aistudio.dgclubai.hbayhj", fontFamily = JetBrainsMono, color = CyanAccent)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Got It", color = CyanAccent)
                }
            }
        )
    }
}
