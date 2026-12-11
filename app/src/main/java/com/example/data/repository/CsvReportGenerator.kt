package com.example.data.repository

import com.example.data.model.Agent
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.ReportType

object CsvReportGenerator {

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n")
        val escaped = value.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    fun generateCsv(
        reportType: ReportType,
        members: List<Member>,
        groups: List<ClubGroup>,
        agents: List<Agent>,
        meetings: List<Meeting>
    ): String {
        val sb = StringBuilder()
        val groupMap = groups.associateBy { it.id }
        val agentMap = agents.associateBy { it.id }

        when (reportType) {
            ReportType.OVERVIEW -> {
                sb.appendLine("Member ID,Name,Mobile,Email,Group,Assigned Agent,Joining Date,Status")
                members.forEach { m ->
                    sb.appendLine(
                        listOf(
                            m.memberCode,
                            m.name,
                            m.mobileNumber,
                            m.email,
                            groupMap[m.groupId]?.name ?: "Unassigned",
                            agentMap[m.assignedAgentId]?.name ?: "Unassigned",
                            m.joiningDate,
                            m.status.label
                        ).joinToString(",") { escapeCsv(it) }
                    )
                }
            }

            ReportType.GROUP_WISE -> {
                sb.appendLine("Group Code,Group Name,Admin,Total Members,Active,Inactive,Pending")
                groups.forEach { g ->
                    val gm = members.filter { it.groupId == g.id }
                    sb.appendLine(
                        listOf(
                            g.groupCode,
                            g.name,
                            g.adminName,
                            gm.size.toString(),
                            gm.count { it.status.name == "ACTIVE" }.toString(),
                            gm.count { it.status.name == "INACTIVE" }.toString(),
                            gm.count { it.status.name == "PENDING" }.toString()
                        ).joinToString(",") { escapeCsv(it) }
                    )
                }
            }

            ReportType.AGENT_WISE -> {
                sb.appendLine("Agent Code,Agent Name,Region,Assigned Members,Active Members,Assigned Groups")
                agents.forEach { a ->
                    val am = members.filter { it.assignedAgentId == a.id }
                    val agCount = groups.count { a.id in it.assignedAgentIds }
                    sb.appendLine(
                        listOf(
                            a.agentCode,
                            a.name,
                            a.region,
                            am.size.toString(),
                            am.count { it.status.name == "ACTIVE" }.toString(),
                            agCount.toString()
                        ).joinToString(",") { escapeCsv(it) }
                    )
                }
            }

            ReportType.ATTENDANCE -> {
                sb.appendLine("Meeting Title,Date,Time,Group,Present,Absent,Attendance %")
                meetings.forEach { mtg ->
                    val present = mtg.attendance.values.count { it == AttendanceStatus.PRESENT }
                    val absent = mtg.attendance.values.count { it == AttendanceStatus.ABSENT }
                    val total = present + absent
                    val pct = if (total > 0) "${(present * 100) / total}%" else "0%"
                    sb.appendLine(
                        listOf(
                            mtg.title,
                            mtg.date,
                            mtg.time,
                            groupMap[mtg.groupId]?.name ?: "Unknown",
                            present.toString(),
                            absent.toString(),
                            pct
                        ).joinToString(",") { escapeCsv(it) }
                    )
                }
            }

            ReportType.DATE_WISE -> {
                sb.appendLine("Joining Date,New Members Count,Member Names")
                members.groupBy { it.joiningDate }
                    .toSortedMap(compareByDescending { it })
                    .forEach { (date, list) ->
                        sb.appendLine(
                            listOf(
                                date,
                                list.size.toString(),
                                list.joinToString(" | ") { it.name }
                            ).joinToString(",") { escapeCsv(it) }
                        )
                    }
            }
        }
        return sb.toString()
    }
}
