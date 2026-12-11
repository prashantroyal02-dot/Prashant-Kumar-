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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.Agent
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.MemberStatus
import com.example.data.model.UserRole
import com.example.ui.components.DgConfirmDeleteDialog
import com.example.ui.components.DgEmptyState
import com.example.ui.components.DgSearchBar
import com.example.ui.components.DgStatusChip
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState

@Composable
fun GroupsScreen(
    state: ClubUiState,
    onCreateGroup: (name: String, code: String, adminName: String, agentIds: List<String>, desc: String) -> Unit,
    onUpdateGroup: (ClubGroup) -> Unit,
    onAssignMemberToGroup: (memberId: String, groupId: String) -> Unit,
    onRemoveMemberFromGroup: (memberId: String) -> Unit,
    onDeleteGroup: (ClubGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedGroup by remember { mutableStateOf<ClubGroup?>(null) }
    var deletingGroup by remember { mutableStateOf<ClubGroup?>(null) }

    val userRole = state.currentUser?.role ?: UserRole.MEMBER
    val agentMap = remember(state.visibleAgents) { state.visibleAgents.associateBy { it.id } }

    val filteredGroups = remember(state.visibleGroups, searchQuery) {
        val q = searchQuery.trim().lowercase()
        state.visibleGroups.filter { grp ->
            q.isEmpty() ||
                grp.name.lowercase().contains(q) ||
                grp.groupCode.lowercase().contains(q) ||
                grp.adminName.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Box(modifier = Modifier.widthIn(max = 680.dp)) {
                    DgSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search groups by name or ID...",
                        testTag = "groups_search_input"
                    )
                }
            }

            if (filteredGroups.isEmpty()) {
                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        DgEmptyState(
                            icon = Icons.Rounded.Groups,
                            title = "No groups found",
                            subtitle = "Create a new group or clear your search filter.",
                            actionLabel = if (userRole == UserRole.ADMIN) "Create Group" else null,
                            onAction = if (userRole == UserRole.ADMIN) { { showCreateDialog = true } } else null
                        )
                    }
                }
            } else {
                items(filteredGroups, key = { it.id }) { group ->
                    val groupMembers = state.visibleMembers.filter { it.groupId == group.id }
                    val activeCount = groupMembers.count { it.status == MemberStatus.ACTIVE }
                    val agentNames = group.assignedAgentIds.mapNotNull { agentMap[it]?.name }
                        .ifEmpty { listOf("Scoped Agents") }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .clickable { selectedGroup = group }
                            .testTag("group_card_${group.id}"),
                        shape = RoundedCornerShape(18.dp),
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
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(group.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${group.groupCode} • Admin: ${group.adminName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMono,
                                        color = CyanAccent
                                    )
                                }
                                if (userRole == UserRole.ADMIN) {
                                    IconButton(
                                        onClick = { deletingGroup = group },
                                        modifier = Modifier.testTag("delete_group_${group.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete ${group.name}",
                                            tint = RoseInactive
                                        )
                                    }
                                }
                            }

                            Text(
                                text = group.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )

                            HorizontalDivider(color = NavyOutline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SupportAgent,
                                        contentDescription = null,
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = agentNames.joinToString(", "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextSecondary
                                    )
                                }
                                Text(
                                    text = "${groupMembers.size} members ($activeCount active)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldActive
                                )
                            }
                        }
                    }
                }
            }
        }

        if (userRole == UserRole.ADMIN) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = ElectricBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("create_group_button")
            ) {
                Icon(Icons.Rounded.GroupAdd, contentDescription = "Create new group")
            }
        }
    }

    if (showCreateDialog) {
        CreateGroupDialog(
            agents = state.visibleAgents,
            defaultAdmin = state.currentUser?.displayName ?: "Admin",
            nextCode = "DG-GRP-${105 + state.visibleGroups.size}",
            onSave = { name, code, adminName, agentIds, desc ->
                onCreateGroup(name, code, adminName, agentIds, desc)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    selectedGroup?.let { currentSelected ->
        val freshGroup = state.visibleGroups.firstOrNull { it.id == currentSelected.id }
        if (freshGroup != null) {
            GroupDetailsDialog(
                group = freshGroup,
                allMembers = state.visibleMembers,
                allAgents = state.visibleAgents,
                meetings = state.visibleMeetings.filter { it.groupId == freshGroup.id },
                canManageAgents = userRole == UserRole.ADMIN,
                canManageMembers = userRole == UserRole.ADMIN || userRole == UserRole.AGENT,
                onUpdateGroup = onUpdateGroup,
                onAssignMember = { memberId -> onAssignMemberToGroup(memberId, freshGroup.id) },
                onRemoveMember = onRemoveMemberFromGroup,
                onDismiss = { selectedGroup = null }
            )
        } else {
            selectedGroup = null
        }
    }

    deletingGroup?.let { grp ->
        DgConfirmDeleteDialog(
            title = "Delete Group?",
            message = "Delete ${grp.name} (${grp.groupCode})? Members in this group will become unassigned and its scheduled demo meetings will be removed.",
            onConfirm = {
                onDeleteGroup(grp)
                deletingGroup = null
            },
            onDismiss = { deletingGroup = null }
        )
    }
}

@Composable
private fun CreateGroupDialog(
    agents: List<Agent>,
    defaultAdmin: String,
    nextCode: String,
    onSave: (name: String, code: String, adminName: String, agentIds: List<String>, desc: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf(nextCode) }
    var adminName by rememberSaveable { mutableStateOf(defaultAdmin) }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedAgents by remember { mutableStateOf(agents.firstOrNull()?.let { setOf(it.id) } ?: emptySet()) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = { Text("Create New Group", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Group Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("group_form_name")
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; errorMsg = null },
                    label = { Text("Group ID *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = adminName,
                    onValueChange = { adminName = it; errorMsg = null },
                    label = { Text("Group Admin *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Assign Agents", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    agents.forEach { agent ->
                        val isSelected = agent.id in selectedAgents
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedAgents = if (isSelected) selectedAgents - agent.id else selectedAgents + agent.id
                            },
                            label = { Text(agent.name) }
                        )
                    }
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RoseInactive)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.trim().length < 2 -> errorMsg = "Enter a valid group name."
                        code.trim().isEmpty() -> errorMsg = "Group ID is required."
                        adminName.trim().isEmpty() -> errorMsg = "Group Admin is required."
                        else -> onSave(
                            name.trim(),
                            code.trim().uppercase(),
                            adminName.trim(),
                            selectedAgents.toList(),
                            description.trim().ifEmpty { "Managed DG CLUB AI group." }
                        )
                    }
                },
                modifier = Modifier.testTag("save_group_button")
            ) {
                Text("Create")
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
private fun GroupDetailsDialog(
    group: ClubGroup,
    allMembers: List<Member>,
    allAgents: List<Agent>,
    meetings: List<Meeting>,
    canManageAgents: Boolean,
    canManageMembers: Boolean,
    onUpdateGroup: (ClubGroup) -> Unit,
    onAssignMember: (String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val inGroupMembers = allMembers.filter { it.groupId == group.id }
    val outsideMembers = allMembers.filter { it.groupId != group.id }
    val activeCount = inGroupMembers.count { it.status == MemberStatus.ACTIVE }
    val presentCount = meetings.sumOf { m -> m.attendance.values.count { it == AttendanceStatus.PRESENT } }
    val totalAttendance = meetings.sumOf { it.attendance.size }
    val attendanceRate = if (totalAttendance > 0) (presentCount * 100) / totalAttendance else 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = {
            Column {
                Text(group.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${group.groupCode} • Admin: ${group.adminName}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMono,
                    color = CyanAccent
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Group Activity Report Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = BorderStroke(1.dp, NavyOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Group Activity Report", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                        Text(
                            text = "Members: ${inGroupMembers.size} total • $activeCount active",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Meetings: ${meetings.size} • Attendance Rate: $attendanceRate%",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                    }
                }

                if (canManageAgents && allAgents.isNotEmpty()) {
                    Text("Assigned Agents (tap to toggle)", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allAgents.forEach { agent ->
                            val assigned = agent.id in group.assignedAgentIds
                            FilterChip(
                                selected = assigned,
                                onClick = {
                                    val updatedIds = if (assigned) {
                                        group.assignedAgentIds - agent.id
                                    } else {
                                        group.assignedAgentIds + agent.id
                                    }
                                    onUpdateGroup(group.copy(assignedAgentIds = updatedIds))
                                },
                                label = { Text(agent.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                Text("Members in Group (${inGroupMembers.size})", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                if (inGroupMembers.isEmpty()) {
                    Text("No members assigned to this group yet.", style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                } else {
                    inGroupMembers.forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(m.memberCode, style = MaterialTheme.typography.labelSmall, color = SlateTextSecondary)
                            }
                            DgStatusChip(status = m.status)
                            if (canManageMembers) {
                                IconButton(onClick = { onRemoveMember(m.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonRemove,
                                        contentDescription = "Remove ${m.name} from group",
                                        tint = RoseInactive
                                    )
                                }
                            }
                        }
                    }
                }

                if (canManageMembers && outsideMembers.isNotEmpty()) {
                    HorizontalDivider(color = NavyOutline)
                    Text("Add Member to Group", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        outsideMembers.take(8).forEach { m ->
                            OutlinedButton(
                                onClick = { onAssignMember(m.id) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(m.name)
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
