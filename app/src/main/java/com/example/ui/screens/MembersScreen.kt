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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.model.Agent
import com.example.data.model.ClubGroup
import com.example.data.model.Member
import com.example.data.model.MemberStatus
import com.example.data.model.UserRole
import com.example.ui.components.DgAvatarInitials
import com.example.ui.components.DgConfirmDeleteDialog
import com.example.ui.components.DgEmptyState
import com.example.ui.components.DgSearchBar
import com.example.ui.components.DgStatusChip
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState

@Composable
fun MembersScreen(
    state: ClubUiState,
    onAddMember: (
        name: String,
        mobile: String,
        email: String,
        memberCode: String,
        agentId: String,
        groupId: String,
        joiningDate: String,
        status: MemberStatus,
        notes: String
    ) -> Unit,
    onUpdateMember: (Member) -> Unit,
    onDeleteMember: (Member) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedStatus by rememberSaveable { mutableStateOf<MemberStatus?>(null) }
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<Member?>(null) }
    var viewingMember by remember { mutableStateOf<Member?>(null) }
    var deletingMember by remember { mutableStateOf<Member?>(null) }

    val userRole = state.currentUser?.role ?: UserRole.MEMBER
    val groupMap = remember(state.visibleGroups) { state.visibleGroups.associateBy { it.id } }
    val agentMap = remember(state.visibleAgents) { state.visibleAgents.associateBy { it.id } }

    val filteredMembers = remember(state.visibleMembers, searchQuery, selectedStatus, selectedGroupId) {
        val q = searchQuery.trim().lowercase()
        state.visibleMembers.filter { m ->
            val matchesQuery = q.isEmpty() ||
                m.name.lowercase().contains(q) ||
                m.memberCode.lowercase().contains(q) ||
                m.mobileNumber.lowercase().contains(q) ||
                m.email.lowercase().contains(q)
            val matchesStatus = selectedStatus == null || m.status == selectedStatus
            val matchesGroup = selectedGroupId == null || m.groupId == selectedGroupId
            matchesQuery && matchesStatus && matchesGroup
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
                Column(
                    modifier = Modifier.widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DgSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search by name, ID, or mobile...",
                        testTag = "members_search_input"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null },
                            label = { Text("All (${state.visibleMembers.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        MemberStatus.entries.forEach { status ->
                            val count = state.visibleMembers.count { it.status == status }
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = {
                                    selectedStatus = if (selectedStatus == status) null else status
                                },
                                label = { Text("${status.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (state.visibleGroups.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedGroupId == null,
                                onClick = { selectedGroupId = null },
                                label = { Text("All Groups") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavySurfaceHighest,
                                    selectedLabelColor = CyanAccent
                                )
                            )
                            state.visibleGroups.forEach { grp ->
                                FilterChip(
                                    selected = selectedGroupId == grp.id,
                                    onClick = {
                                        selectedGroupId = if (selectedGroupId == grp.id) null else grp.id
                                    },
                                    label = { Text(grp.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavySurfaceHighest,
                                        selectedLabelColor = CyanAccent
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (filteredMembers.isEmpty()) {
                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        DgEmptyState(
                            icon = Icons.Rounded.Groups,
                            title = "No matching members",
                            subtitle = "Try clearing filters or add a new member to this workspace.",
                            actionLabel = if (userRole != UserRole.MEMBER) "Add Member" else null,
                            onAction = if (userRole != UserRole.MEMBER) {
                                {
                                    editingMember = null
                                    showAddEditDialog = true
                                }
                            } else null
                        )
                    }
                }
            } else {
                items(filteredMembers, key = { it.id }) { member ->
                    val groupName = groupMap[member.groupId]?.name ?: "Unassigned"
                    val agentName = agentMap[member.assignedAgentId]?.name ?: "Assigned Agent"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .clickable { viewingMember = member }
                            .testTag("member_card_${member.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DgAvatarInitials(name = member.name, accentColor = ElectricBlue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${member.memberCode} • ${member.mobileNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMono,
                                        color = CyanAccent
                                    )
                                }
                                DgStatusChip(status = member.status)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Group: $groupName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextSecondary
                                    )
                                    Text(
                                        text = "Agent: $agentName • Joined ${member.joiningDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextSecondary
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingMember = member
                                            showAddEditDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_member_${member.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit ${member.name}",
                                            tint = CyanAccent
                                        )
                                    }
                                    if (userRole == UserRole.ADMIN) {
                                        IconButton(
                                            onClick = { deletingMember = member },
                                            modifier = Modifier.testTag("delete_member_${member.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete ${member.name}",
                                                tint = RoseInactive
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

        if (userRole == UserRole.ADMIN || userRole == UserRole.AGENT) {
            FloatingActionButton(
                onClick = {
                    editingMember = null
                    showAddEditDialog = true
                },
                containerColor = ElectricBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_member_button")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Add new member")
            }
        }
    }

    viewingMember?.let { member ->
        MemberProfileDialog(
            member = member,
            groupName = groupMap[member.groupId]?.name ?: "Unassigned",
            agentName = agentMap[member.assignedAgentId]?.name ?: "Unassigned",
            canDelete = userRole == UserRole.ADMIN,
            onEdit = {
                viewingMember = null
                editingMember = member
                showAddEditDialog = true
            },
            onDelete = {
                viewingMember = null
                deletingMember = member
            },
            onDismiss = { viewingMember = null }
        )
    }

    if (showAddEditDialog) {
        AddEditMemberDialog(
            existing = editingMember,
            agents = state.visibleAgents,
            groups = state.visibleGroups,
            defaultDate = state.todayDate,
            lockedAgentId = if (userRole == UserRole.AGENT) state.currentUser?.linkedAgentId else null,
            nextSuggestedCode = "DG-M-${1015 + state.visibleMembers.size}",
            onSave = { name, mobile, email, code, agentId, groupId, joinDate, status, notes ->
                val current = editingMember
                if (current == null) {
                    onAddMember(name, mobile, email, code, agentId, groupId, joinDate, status, notes)
                } else {
                    onUpdateMember(
                        current.copy(
                            name = name,
                            mobileNumber = mobile,
                            email = email,
                            memberCode = code,
                            assignedAgentId = agentId,
                            groupId = groupId,
                            joiningDate = joinDate,
                            status = status,
                            notes = notes
                        )
                    )
                }
                showAddEditDialog = false
                editingMember = null
            },
            onDismiss = {
                showAddEditDialog = false
                editingMember = null
            }
        )
    }

    deletingMember?.let { member ->
        DgConfirmDeleteDialog(
            title = "Delete Member Record?",
            message = "Remove ${member.name} (${member.memberCode}) from demo club records? This action cannot be undone.",
            onConfirm = {
                onDeleteMember(member)
                deletingMember = null
            },
            onDismiss = { deletingMember = null }
        )
    }
}

@Composable
private fun MemberProfileDialog(
    member: Member,
    groupName: String,
    agentName: String,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DgAvatarInitials(name = member.name, accentColor = CyanAccent)
                Column {
                    Text(member.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = member.memberCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono,
                        color = CyanAccent
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DgStatusChip(status = member.status)
                DetailRow("Mobile", member.mobileNumber)
                DetailRow("Email", member.email.ifBlank { "-" })
                DetailRow("Group", groupName)
                DetailRow("Assigned Agent", agentName)
                DetailRow("Joining Date", member.joiningDate)
                if (member.notes.isNotBlank()) {
                    DetailRow("Notes", member.notes)
                }
            }
        },
        confirmButton = {
            Button(onClick = onEdit, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                Text("Edit")
            }
        },
        dismissButton = {
            Row {
                if (canDelete) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = RoseInactive)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", color = SlateTextSecondary)
                }
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun AddEditMemberDialog(
    existing: Member?,
    agents: List<Agent>,
    groups: List<ClubGroup>,
    defaultDate: String,
    lockedAgentId: String?,
    nextSuggestedCode: String,
    onSave: (
        name: String,
        mobile: String,
        email: String,
        code: String,
        agentId: String,
        groupId: String,
        joinDate: String,
        status: MemberStatus,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var mobile by rememberSaveable { mutableStateOf(existing?.mobileNumber ?: "") }
    var email by rememberSaveable { mutableStateOf(existing?.email ?: "") }
    var memberCode by rememberSaveable { mutableStateOf(existing?.memberCode ?: nextSuggestedCode) }
    var selectedAgentId by rememberSaveable {
        mutableStateOf(lockedAgentId ?: existing?.assignedAgentId ?: agents.firstOrNull()?.id.orEmpty())
    }
    var selectedGroupId by rememberSaveable {
        mutableStateOf(existing?.groupId ?: groups.firstOrNull()?.id.orEmpty())
    }
    var joiningDate by rememberSaveable { mutableStateOf(existing?.joiningDate ?: defaultDate) }
    var selectedStatus by rememberSaveable { mutableStateOf(existing?.status ?: MemberStatus.ACTIVE) }
    var notes by rememberSaveable { mutableStateOf(existing?.notes ?: "") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurfaceElevated,
        title = {
            Text(
                text = if (existing == null) "Add New Member" else "Edit Member",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Member Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("member_form_name")
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it; errorMsg = null },
                    label = { Text("Mobile Number *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("member_form_mobile")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = memberCode,
                        onValueChange = { memberCode = it; errorMsg = null },
                        label = { Text("Member ID *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = joiningDate,
                        onValueChange = { joiningDate = it; errorMsg = null },
                        label = { Text("Join Date *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Status", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MemberStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) }
                        )
                    }
                }

                if (lockedAgentId == null && agents.isNotEmpty()) {
                    Text("Assigned Agent", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        agents.forEach { agt ->
                            FilterChip(
                                selected = selectedAgentId == agt.id,
                                onClick = { selectedAgentId = agt.id },
                                label = { Text(agt.name) }
                            )
                        }
                    }
                }

                if (groups.isNotEmpty()) {
                    Text("Group Name", style = MaterialTheme.typography.labelMedium, color = SlateTextSecondary)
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
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 2,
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
                    val digits = mobile.filter { it.isDigit() }
                    when {
                        name.trim().length < 2 -> errorMsg = "Enter a valid member name."
                        digits.length < 10 -> errorMsg = "Enter at least 10 digits for mobile number."
                        memberCode.trim().isEmpty() -> errorMsg = "Member ID is required."
                        !Regex("\\d{4}-\\d{2}-\\d{2}").matches(joiningDate.trim()) ->
                            errorMsg = "Use YYYY-MM-DD format for joining date."
                        else -> onSave(
                            name.trim(),
                            mobile.trim(),
                            email.trim(),
                            memberCode.trim().uppercase(),
                            selectedAgentId,
                            selectedGroupId,
                            joiningDate.trim(),
                            selectedStatus,
                            notes.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("save_member_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateTextSecondary)
            }
        }
    )
}
