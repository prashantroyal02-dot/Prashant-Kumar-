package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.MemberStatus
import com.example.data.model.ReportType
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.ClubUiState

@Composable
fun ReportsScreen(
    state: ClubUiState,
    buildCsv: (ReportType) -> String,
    onExportStatusMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var selectedReport by rememberSaveable { mutableStateOf(ReportType.OVERVIEW) }
    val csvPreview = remember(selectedReport, state.visibleMembers, state.visibleGroups, state.visibleMeetings) {
        buildCsv(selectedReport)
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csvPreview.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onExportStatusMessage("CSV report exported successfully.")
            }.onFailure {
                onExportStatusMessage("Failed to write CSV file: ${it.message}")
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("reports_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to dashboard",
                        tint = CyanAccent
                    )
                }
                Column {
                    Text("Reports & CSV Export", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Role-scoped analytics (${state.currentUser?.role?.title})",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportType.entries.forEach { report ->
                    FilterChip(
                        selected = selectedReport == report,
                        onClick = { selectedReport = report },
                        label = { Text(report.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White
                        )
                    )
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
                Button(
                    onClick = {
                        val fileName = "dg_club_${selectedReport.name.lowercase()}_${state.todayDate}.csv"
                        saveCsvLauncher.launch(fileName)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_csv_save_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save CSV")
                }

                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "DG CLUB AI - ${selectedReport.title} Report")
                            putExtra(Intent.EXTRA_TEXT, csvPreview)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share CSV Report"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_csv_share_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share CSV")
                }
            }
        }

        when (selectedReport) {
            ReportType.OVERVIEW -> {
                val total = state.visibleMembers.size
                val active = state.visibleMembers.count { it.status == MemberStatus.ACTIVE }
                val inactive = state.visibleMembers.count { it.status == MemberStatus.INACTIVE }
                val pending = state.visibleMembers.count { it.status == MemberStatus.PENDING }
                val newToday = state.visibleMembers.count { it.joiningDate == state.todayDate }

                item {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        ReportSummaryCard(
                            title = "Membership & Joining Summary",
                            rows = listOf(
                                "Total Members" to total.toString(),
                                "New Joining (${state.todayDate})" to newToday.toString(),
                                "Active Members" to active.toString(),
                                "Inactive Members" to inactive.toString(),
                                "Pending Verification" to pending.toString()
                            )
                        )
                    }
                }
            }

            ReportType.GROUP_WISE -> {
                items(state.visibleGroups, key = { it.id }) { grp ->
                    val gm = state.visibleMembers.filter { it.groupId == grp.id }
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        ReportSummaryCard(
                            title = "${grp.name} (${grp.groupCode})",
                            rows = listOf(
                                "Total Members" to gm.size.toString(),
                                "Active" to gm.count { it.status == MemberStatus.ACTIVE }.toString(),
                                "Pending" to gm.count { it.status == MemberStatus.PENDING }.toString(),
                                "Inactive" to gm.count { it.status == MemberStatus.INACTIVE }.toString()
                            )
                        )
                    }
                }
            }

            ReportType.AGENT_WISE -> {
                items(state.visibleAgents, key = { it.id }) { agt ->
                    val am = state.visibleMembers.filter { it.assignedAgentId == agt.id }
                    val groupCount = state.visibleGroups.count { agt.id in it.assignedAgentIds }
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        ReportSummaryCard(
                            title = "${agt.name} (${agt.agentCode})",
                            rows = listOf(
                                "Region" to agt.region,
                                "Assigned Members" to am.size.toString(),
                                "Active Members" to am.count { it.status == MemberStatus.ACTIVE }.toString(),
                                "Assigned Groups" to groupCount.toString()
                            )
                        )
                    }
                }
            }

            ReportType.ATTENDANCE -> {
                items(state.visibleMeetings, key = { it.id }) { mtg ->
                    val present = mtg.attendance.values.count { it == AttendanceStatus.PRESENT }
                    val absent = mtg.attendance.values.count { it == AttendanceStatus.ABSENT }
                    val total = present + absent
                    val pct = if (total > 0) "${(present * 100) / total}%" else "0%"
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        ReportSummaryCard(
                            title = mtg.title,
                            rows = listOf(
                                "Schedule" to "${mtg.date} • ${mtg.time}",
                                "Present" to present.toString(),
                                "Absent" to absent.toString(),
                                "Attendance Rate" to pct
                            )
                        )
                    }
                }
            }

            ReportType.DATE_WISE -> {
                val groupedByDate = state.visibleMembers.groupBy { it.joiningDate }
                    .toSortedMap(compareByDescending { it })
                    .entries
                    .toList()
                items(groupedByDate, key = { it.key }) { (date, list) ->
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        ReportSummaryCard(
                            title = "Joining Date: $date",
                            rows = listOf(
                                "New Joinings" to list.size.toString(),
                                "Members" to list.joinToString(", ") { it.name }
                            )
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
                border = BorderStroke(1.dp, NavyOutline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CSV Payload Preview",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanAccent
                    )
                    Text(
                        text = csvPreview,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMono,
                        color = SlateTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportSummaryCard(
    title: String,
    rows: List<Pair<String, String>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CyanAccent)
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = SlateTextSecondary)
                    Text(value, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMono)
                }
            }
        }
    }
}
