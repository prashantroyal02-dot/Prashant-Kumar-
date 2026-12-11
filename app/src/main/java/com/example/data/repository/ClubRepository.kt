package com.example.data.repository

import com.example.data.model.Agent
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.MemberStatus
import com.example.data.model.MonthlyGrowthPoint
import com.example.data.remote.FirebaseIntegrationContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface ClubRepository {
    val agents: StateFlow<List<Agent>>
    val members: StateFlow<List<Member>>
    val groups: StateFlow<List<ClubGroup>>
    val meetings: StateFlow<List<Meeting>>
    val growthHistory: StateFlow<List<MonthlyGrowthPoint>>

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
    )

    fun updateMember(member: Member)
    fun deleteMember(memberId: String)

    fun createGroup(
        name: String,
        groupCode: String,
        adminName: String,
        assignedAgentIds: List<String>,
        description: String
    )

    fun updateGroup(group: ClubGroup)
    fun assignMemberToGroup(memberId: String, groupId: String)
    fun removeMemberFromGroup(memberId: String)
    fun deleteGroup(groupId: String)

    fun scheduleMeeting(
        title: String,
        date: String,
        time: String,
        groupId: String,
        description: String
    )

    fun setAttendance(meetingId: String, memberId: String, status: AttendanceStatus)
    fun deleteMeeting(meetingId: String)
}

class InMemoryDemoClubRepository : ClubRepository {

    private val today = FirebaseIntegrationContract.TODAY_REFERENCE_DATE

    private val _agents = MutableStateFlow(
        listOf(
            Agent("agt_1", "DG-A-01", "Vikram Mehta", "+91 98765 11002", "vikram.agent@dgclub.ai", "North Hub"),
            Agent("agt_2", "DG-A-02", "Priya Nair", "+91 98765 11004", "priya.nair@dgclub.ai", "South Circle"),
            Agent("agt_3", "DG-A-03", "Rohan Kulkarni", "+91 98765 11008", "rohan.k@dgclub.ai", "West Zone"),
            Agent("agt_4", "DG-A-04", "Ananya Verma", "+91 98765 11012", "ananya.v@dgclub.ai", "Central Desk")
        )
    )
    override val agents: StateFlow<List<Agent>> = _agents.asStateFlow()

    private val _groups = MutableStateFlow(
        listOf(
            ClubGroup(
                id = "grp_1",
                groupCode = "DG-GRP-101",
                name = "Alpha Ventures Club",
                adminName = "Siddharth Rao",
                assignedAgentIds = listOf("agt_1", "agt_4"),
                description = "Flagship leadership and weekly growth synergy chapter.",
                createdDate = "2026-07-12"
            ),
            ClubGroup(
                id = "grp_2",
                groupCode = "DG-GRP-102",
                name = "Apex Wealth Circle",
                adminName = "Siddharth Rao",
                assignedAgentIds = listOf("agt_1", "agt_2"),
                description = "High-engagement regional member network and mentor group.",
                createdDate = "2026-08-05"
            ),
            ClubGroup(
                id = "grp_3",
                groupCode = "DG-GRP-103",
                name = "Nova Builders Guild",
                adminName = "Siddharth Rao",
                assignedAgentIds = listOf("agt_2", "agt_3"),
                description = "Product builders and field coordinators collective.",
                createdDate = "2026-09-18"
            ),
            ClubGroup(
                id = "grp_4",
                groupCode = "DG-GRP-104",
                name = "Horizon Elite Hub",
                adminName = "Siddharth Rao",
                assignedAgentIds = listOf("agt_3", "agt_4"),
                description = "Executive briefing and strategic partner chapter.",
                createdDate = "2026-10-22"
            )
        )
    )
    override val groups: StateFlow<List<ClubGroup>> = _groups.asStateFlow()

    private val _members = MutableStateFlow(
        listOf(
            Member("mem_1", "DG-M-1001", "Aarav Sharma", "+91 98765 22003", "aarav.sharma@dgclub.ai", "agt_1", "grp_1", "2026-08-14", MemberStatus.ACTIVE, "Chapter captain"),
            Member("mem_2", "DG-M-1002", "Neha Kapoor", "+91 98111 30012", "neha.k@dgclub.ai", "agt_1", "grp_1", "2026-09-02", MemberStatus.ACTIVE),
            Member("mem_3", "DG-M-1003", "Kabir Malhotra", "+91 98222 44019", "kabir.m@dgclub.ai", "agt_1", "grp_2", "2026-10-11", MemberStatus.ACTIVE),
            Member("mem_4", "DG-M-1004", "Diya Sengupta", "+91 98333 51024", "diya.s@dgclub.ai", "agt_1", "grp_2", today, MemberStatus.PENDING, "New onboarding today"),
            Member("mem_5", "DG-M-1005", "Arjun Deshmukh", "+91 98444 62031", "arjun.d@dgclub.ai", "agt_1", "grp_1", "2026-11-03", MemberStatus.INACTIVE),
            Member("mem_6", "DG-M-1006", "Meera Iyer", "+91 98555 71045", "meera.i@dgclub.ai", "agt_2", "grp_2", "2026-08-29", MemberStatus.ACTIVE),
            Member("mem_7", "DG-M-1007", "Devansh Joshi", "+91 98666 81052", "devansh.j@dgclub.ai", "agt_2", "grp_3", "2026-09-21", MemberStatus.ACTIVE),
            Member("mem_8", "DG-M-1008", "Sanya Mirza", "+91 98777 91063", "sanya.m@dgclub.ai", "agt_2", "grp_3", today, MemberStatus.ACTIVE, "Joined morning session"),
            Member("mem_9", "DG-M-1009", "Ishaan Chatterjee", "+91 98888 12074", "ishaan.c@dgclub.ai", "agt_3", "grp_3", "2026-10-15", MemberStatus.ACTIVE),
            Member("mem_10", "DG-M-1010", "Tara Gill", "+91 98999 22085", "tara.g@dgclub.ai", "agt_3", "grp_4", "2026-11-18", MemberStatus.PENDING),
            Member("mem_11", "DG-M-1011", "Kunal Bansal", "+91 97111 32096", "kunal.b@dgclub.ai", "agt_3", "grp_4", "2026-07-30", MemberStatus.INACTIVE),
            Member("mem_12", "DG-M-1012", "Rhea Fernandes", "+91 97222 42107", "rhea.f@dgclub.ai", "agt_4", "grp_1", "2026-10-04", MemberStatus.ACTIVE),
            Member("mem_13", "DG-M-1013", "Aditya Nair", "+91 97333 52118", "aditya.n@dgclub.ai", "agt_4", "grp_4", "2026-11-25", MemberStatus.ACTIVE),
            Member("mem_14", "DG-M-1014", "Zoya Qureshi", "+91 97444 62129", "zoya.q@dgclub.ai", "agt_4", "grp_4", "2026-12-06", MemberStatus.ACTIVE)
        )
    )
    override val members: StateFlow<List<Member>> = _members.asStateFlow()

    private val _meetings = MutableStateFlow(
        listOf(
            Meeting(
                id = "mtg_1",
                title = "Alpha Weekly Strategy Sync",
                date = today,
                time = "10:30 AM",
                groupId = "grp_1",
                description = "Review Q4 member milestones, onboarding pipeline, and weekly club targets.",
                attendance = mapOf(
                    "mem_1" to AttendanceStatus.PRESENT,
                    "mem_2" to AttendanceStatus.PRESENT,
                    "mem_5" to AttendanceStatus.ABSENT,
                    "mem_12" to AttendanceStatus.PRESENT
                )
            ),
            Meeting(
                id = "mtg_2",
                title = "Apex Wealth Briefing",
                date = today,
                time = "04:00 PM",
                groupId = "grp_2",
                description = "Afternoon chapter briefing and new member orientation.",
                attendance = mapOf(
                    "mem_3" to AttendanceStatus.PRESENT,
                    "mem_4" to AttendanceStatus.PRESENT,
                    "mem_6" to AttendanceStatus.ABSENT
                )
            ),
            Meeting(
                id = "mtg_3",
                title = "Nova Builders Demo Day",
                date = "2026-12-12",
                time = "11:00 AM",
                groupId = "grp_3",
                description = "Group showcase and regional agent coordination.",
                attendance = mapOf(
                    "mem_7" to AttendanceStatus.PRESENT,
                    "mem_8" to AttendanceStatus.PRESENT,
                    "mem_9" to AttendanceStatus.PRESENT
                )
            ),
            Meeting(
                id = "mtg_4",
                title = "Horizon Executive Roundtable",
                date = "2026-12-08",
                time = "06:00 PM",
                groupId = "grp_4",
                description = "Monthly performance review and attendance audit.",
                attendance = mapOf(
                    "mem_10" to AttendanceStatus.PRESENT,
                    "mem_11" to AttendanceStatus.ABSENT,
                    "mem_13" to AttendanceStatus.PRESENT,
                    "mem_14" to AttendanceStatus.PRESENT
                )
            ),
            Meeting(
                id = "mtg_5",
                title = "Alpha Onboarding Workshop",
                date = "2026-12-04",
                time = "03:00 PM",
                groupId = "grp_1",
                description = "Interactive club induction and agent pairing session.",
                attendance = mapOf(
                    "mem_1" to AttendanceStatus.PRESENT,
                    "mem_2" to AttendanceStatus.ABSENT,
                    "mem_5" to AttendanceStatus.ABSENT,
                    "mem_12" to AttendanceStatus.PRESENT
                )
            )
        )
    )
    override val meetings: StateFlow<List<Meeting>> = _meetings.asStateFlow()

    private val _growthHistory = MutableStateFlow(
        listOf(
            MonthlyGrowthPoint("Jul", 4),
            MonthlyGrowthPoint("Aug", 6),
            MonthlyGrowthPoint("Sep", 8),
            MonthlyGrowthPoint("Oct", 10),
            MonthlyGrowthPoint("Nov", 12),
            MonthlyGrowthPoint("Dec", 14)
        )
    )
    override val growthHistory: StateFlow<List<MonthlyGrowthPoint>> = _growthHistory.asStateFlow()

    override fun addMember(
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
        val newMember = Member(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            memberCode = memberCode.trim().uppercase(),
            name = name.trim(),
            mobileNumber = mobileNumber.trim(),
            email = email.trim(),
            assignedAgentId = assignedAgentId,
            groupId = groupId,
            joiningDate = joiningDate.trim(),
            status = status,
            notes = notes.trim()
        )
        _members.update { listOf(newMember) + it }
        syncLatestGrowthPoint()
    }

    override fun updateMember(member: Member) {
        _members.update { list -> list.map { if (it.id == member.id) member else it } }
    }

    override fun deleteMember(memberId: String) {
        _members.update { list -> list.filterNot { it.id == memberId } }
        _meetings.update { list ->
            list.map { mtg -> mtg.copy(attendance = mtg.attendance - memberId) }
        }
        syncLatestGrowthPoint()
    }

    override fun createGroup(
        name: String,
        groupCode: String,
        adminName: String,
        assignedAgentIds: List<String>,
        description: String
    ) {
        val newGroup = ClubGroup(
            id = "grp_${UUID.randomUUID().toString().take(8)}",
            groupCode = groupCode.trim().uppercase(),
            name = name.trim(),
            adminName = adminName.trim(),
            assignedAgentIds = assignedAgentIds,
            description = description.trim(),
            createdDate = today
        )
        _groups.update { listOf(newGroup) + it }
    }

    override fun updateGroup(group: ClubGroup) {
        _groups.update { list -> list.map { if (it.id == group.id) group else it } }
    }

    override fun assignMemberToGroup(memberId: String, groupId: String) {
        _members.update { list ->
            list.map { if (it.id == memberId) it.copy(groupId = groupId) else it }
        }
    }

    override fun removeMemberFromGroup(memberId: String) {
        _members.update { list ->
            list.map { if (it.id == memberId) it.copy(groupId = "") else it }
        }
    }

    override fun deleteGroup(groupId: String) {
        _groups.update { list -> list.filterNot { it.id == groupId } }
        _members.update { list ->
            list.map { if (it.groupId == groupId) it.copy(groupId = "") else it }
        }
        _meetings.update { list -> list.filterNot { it.groupId == groupId } }
    }

    override fun scheduleMeeting(
        title: String,
        date: String,
        time: String,
        groupId: String,
        description: String
    ) {
        val groupMemberIds = _members.value.filter { it.groupId == groupId }.map { it.id }
        val defaultAttendance = groupMemberIds.associateWith { AttendanceStatus.PRESENT }
        val newMeeting = Meeting(
            id = "mtg_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            date = date.trim(),
            time = time.trim(),
            groupId = groupId,
            description = description.trim(),
            attendance = defaultAttendance
        )
        _meetings.update { listOf(newMeeting) + it }
    }

    override fun setAttendance(meetingId: String, memberId: String, status: AttendanceStatus) {
        _meetings.update { list ->
            list.map { mtg ->
                if (mtg.id == meetingId) {
                    mtg.copy(attendance = mtg.attendance + (memberId to status))
                } else {
                    mtg
                }
            }
        }
    }

    override fun deleteMeeting(meetingId: String) {
        _meetings.update { list -> list.filterNot { it.id == meetingId } }
    }

    private fun syncLatestGrowthPoint() {
        val total = _members.value.size
        _growthHistory.update { list ->
            if (list.isEmpty()) list else list.dropLast(1) + list.last().copy(totalMembers = total)
        }
    }
}
