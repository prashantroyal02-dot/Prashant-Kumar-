package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.UserRole
import com.example.ui.components.DgAttendanceChip
import com.example.ui.components.DgConfirmDeleteDialog
import com.example.ui.components.DgEmptyState
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.RoseSurface
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState

@Composable
fun MeetingsScreen(
    state: ClubUiState,
    onScheduleMeeting: (title: String, date: String, time: String, groupId: String, desc: String) -> Unit,
    onToggleAttendance: (meetingId: String, memberId: String, status: AttendanceStatus) -> Unit,
    onDeleteMeeting: (Meeting) -> Unit,
    modifier: Modifier = Modifier
) {
    var showScheduleDialog by remember { mutableStateOf(false) }
    var activeAttendanceMeeting by remember { mutableStateOf<Meeting?>(null) }
    var deletingMeeting by remember { mutableStateOf<Meeting?>(null) }

    val userRole = state.currentUser?.role ?: UserRole.MEMBER
    val ownMemberId = state.currentUser?.linkedMemberId
    val groupMap = remember(state.visibleGroups) { state.visibleGroups.associateBy { it.id } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.visibleMeetings.isEmpty()) {
                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        DgEmptyState(
                            icon = Icons.Rounded.EventAvailable,
                            title = "No meetings scheduled",
                            subtitle = if (userRole == UserRole.MEMBER) {
                                "Meetings scheduled for your group will appear here."
                            } else {
                                "Schedule a meeting to track group attendance."
                            },
                            actionLabel = if (userRole != UserRole.MEMBER) "Schedule Meeting" else null,
                            onAction = if (userRole != UserRole.MEMBER) { { showScheduleDialog = true } } else null
                        )
                    }
                }
            } else {
                items(state.visibleMeetings, key = { it.id }) { meeting ->
                    val groupName = groupMap[meeting.groupId]?.name ?: "Group"
                    val isToday = meeting.date == state.todayDate
                    val presentCount = meeting.attendance.values.count { it == AttendanceStatus.PRESENT }
                    val absentCount = meeting.attendance.values.count { it == AttendanceStatus.ABSENT }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .clickable(enabled = userRole != UserRole.MEMBER) {
                                activeAttendanceMeeting = meeting
                            }
                            .testTag("meeting_card_${meeting.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        border = BorderStroke(1.dp, if (isToday) CyanAccent.copy(alpha = 0.5f) else NavyOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(meeting.title, style = MaterialTheme.typography.titleMedium)
                                        if (isToday) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = CyanAccent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "TODAY",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyanAccent,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = groupName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricBlue
                                    )
                                }
                                if (userRole == UserRole.ADMIN) {
                                    IconButton(
                                        onClick = { deletingMeeting = meeting },
                                        modifier = Modifier.testTag("delete_meeting_${meeting.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete meeting",
                                            tint = RoseInactive
                                        )
                                    }
                                }
                            }

                            Text(
                                text = meeting.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = CyanAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${meeting.date} • ${meeting.time}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMono,
                                        color = SlateTextSecondary
                                    )
                                }

                                if (userRole == UserRole.MEMBER) {
                                    val ownStatus = ownMemberId?.let { meeting.attendance[it] }
                                    if (ownStatus != null) {
                                        DgAttendanceChip(status = ownStatus)
                                    }
                                } else {
                                    Text(
                                        text = "Present: $presentCount • Absent: $absentCount",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldActive
                                    )
                                }
                            }

                            if (userRole != UserRole.MEMBER) {
                                Button(
                                    onClick = { activeAttendanceMeeting = meeting },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue.copy(alpha = 0.2f)),
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Manage Attendance List", color = CyanAccent)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (userRole == UserRole.ADMIN || userRole == UserRole.AGENT) {
            FloatingActionButton(
                onClick = { showScheduleDialog = true },
                containerColor = ElectricBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("schedule_meeting_button")
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = "Schedule new meeting")
            }
        }
    }

    if (showScheduleDialog) {
        ScheduleMeetingDialog(
            groups = state.visibleGroups,
            defaultDate = state.todayDate,
            onSave = { title, date, time, groupId, desc ->
                onScheduleMeeting(title, date, time, groupId, desc)
                showScheduleDialog = false
            },
            onDismiss = { showScheduleDialog = false }
        )
    }

    activeAttendanceMeeting?.let { currentMtg ->
        val freshMeeting = state.visibleMeetings.firstOrNull { it.id == currentMtg.id }
        if (freshMeeting != null) {
            val groupMembers = state.visibleMembers.filter { it.groupId == freshMeeting.groupId }
            AttendanceSheetDialog(
                meeting = freshMeeting,
                groupName = groupMap[freshMeeting.groupId]?.name ?: "Group",
                members = groupMembers,
                onSetStatus = { memberId, status ->
                    onToggleAttendance(freshMeeting.id, memberId, status)
                },
                onDismiss = { activeAttendanceMeeting = null }
            )
        } else {
            activeAttendanceMeeting = null
        }
    }

    deletingMeeting?.let { mtg ->
        DgConfirmDeleteDialog(
            title = "Delete Meeting?",
            message = "Delete \"${mtg.title}\" scheduled for ${mtg.date}?",
            onConfirm = {
                onDeleteMeeting(mtg)
                deletingMeeting = null
            },
            onDismiss = { deletingMeeting = null }
        )
    }
}

@Composable
private fun ScheduleMeetingDialog(
    groups: List<ClubGroup>,
    defaultDate: String,
    onSave: (title: String, date: String, time: String, groupId: String, desc: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(defaultDate) }
    var time by rememberSaveable { mutableStateOf("05:00 PM") }
    var selectedGroupId by rememberSaveable { mutableStateOf(groups.firstOrNull()?.id.orEmpty()) }
    var description by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = { Text("Schedule New Meeting", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Meeting Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("meeting_form_title")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it; errorMsg = null },
                        label = { Text("Date (YYYY-MM-DD) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it; errorMsg = null },
                        label = { Text("Time *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Select Group", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEach { grp ->
                        FilterChip(
                            selected = selectedGroupId == grp.id,
                            onClick = { selectedGroupId = grp.id },
                            label = { Text(grp.name) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Meeting Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RoseInactive)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.trim().length < 3 -> errorMsg = "Enter a meeting title."
                        !Regex("\\d{4}-\\d{2}-\\d{2}").matches(date.trim()) -> errorMsg = "Use YYYY-MM-DD date format."
                        time.trim().isEmpty() -> errorMsg = "Enter a meeting time."
                        selectedGroupId.isEmpty() -> errorMsg = "Select a group."
                        else -> onSave(
                            title.trim(),
                            date.trim(),
                            time.trim(),
                            selectedGroupId,
                            description.trim().ifEmpty { "Scheduled club alignment session." }
                        )
                    }
                },
                modifier = Modifier.testTag("save_meeting_button")
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateTextSecondary)
            }
        }
    )
}

@Composable
private fun AttendanceSheetDialog(
    meeting: Meeting,
    groupName: String,
    members: List<Member>,
    onSetStatus: (memberId: String, status: AttendanceStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val presentCount = members.count { meeting.attendance[it.id] == AttendanceStatus.PRESENT }
    val absentCount = members.count { meeting.attendance[it.id] == AttendanceStatus.ABSENT }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = {
            Column {
                Text(meeting.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "$groupName • ${meeting.date} ${meeting.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanAccent
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = BorderStroke(1.dp, NavyOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Present: $presentCount", style = MaterialTheme.typography.labelLarge, color = EmeraldActive)
                        Text("Absent: $absentCount", style = MaterialTheme.typography.labelLarge, color = RoseInactive)
                    }
                }

                HorizontalDivider(color = NavyOutline)

                if (members.isEmpty()) {
                    Text(
                        text = "No members currently assigned to $groupName.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )
                } else {
                    members.forEach { member ->
                        val status = meeting.attendance[member.id] ?: AttendanceStatus.ABSENT
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(member.memberCode, style = MaterialTheme.typography.labelSmall, color = SlateTextSecondary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = status == AttendanceStatus.PRESENT,
                                    onClick = { onSetStatus(member.id, AttendanceStatus.PRESENT) },
                                    label = { Text("Present") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSurface,
                                        selectedLabelColor = EmeraldActive
                                    )
                                )
                                FilterChip(
                                    selected = status == AttendanceStatus.ABSENT,
                                    onClick = { onSetStatus(member.id, AttendanceStatus.ABSENT) },
                                    label = { Text("Absent") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoseSurface,
                                        selectedLabelColor = RoseInactive
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}
