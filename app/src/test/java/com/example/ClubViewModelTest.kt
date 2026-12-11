package com.example

import com.example.data.auth.DemoAuthRepository
import com.example.data.model.AppTab
import com.example.data.model.MemberStatus
import com.example.data.model.ReportType
import com.example.data.model.UserRole
import com.example.data.repository.InMemoryDemoClubRepository
import com.example.ui.viewmodel.ClubViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClubViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun roleScoping_isolatesAgentAndMemberRecords() = runTest {
        val viewModel = ClubViewModel(DemoAuthRepository(), InMemoryDemoClubRepository())
        val collector = launch { viewModel.uiState.collect {} }

        // Admin sees all 14 members and all 5 tabs
        viewModel.loginAsDemoRole(UserRole.ADMIN)
        advanceUntilIdle()
        val adminState = viewModel.uiState.first { it.currentUser?.role == UserRole.ADMIN }
        assertEquals(14, adminState.visibleMembers.size)
        assertEquals(5, adminState.permittedTabs.size)

        // Agent sees only agt_1 assigned members
        viewModel.loginAsDemoRole(UserRole.AGENT)
        advanceUntilIdle()
        val agentState = viewModel.uiState.first { it.currentUser?.role == UserRole.AGENT }
        assertTrue(agentState.visibleMembers.isNotEmpty())
        assertTrue(agentState.visibleMembers.all { it.assignedAgentId == "agt_1" })
        assertEquals(1, agentState.visibleAgents.size)

        // Member sees only their own record and only Home, Meetings, Profile tabs
        viewModel.loginAsDemoRole(UserRole.MEMBER)
        advanceUntilIdle()
        val memberState = viewModel.uiState.first { it.currentUser?.role == UserRole.MEMBER }
        assertEquals(1, memberState.visibleMembers.size)
        assertEquals("mem_1", memberState.visibleMembers.first().id)
        assertEquals(listOf(AppTab.HOME, AppTab.MEETINGS, AppTab.PROFILE), memberState.permittedTabs)
        assertFalse(memberState.showReportsScreen)

        collector.cancel()
    }

    @Test
    fun memberCrudAndCsvGeneration_workCorrectly() = runTest {
        val viewModel = ClubViewModel(DemoAuthRepository(), InMemoryDemoClubRepository())
        val collector = launch { viewModel.uiState.collect {} }

        viewModel.loginAsDemoRole(UserRole.ADMIN)
        advanceUntilIdle()
        val beforeCount = viewModel.uiState.value.visibleMembers.size

        viewModel.addMember(
            name = "Test Member",
            mobileNumber = "+91 99999 88888",
            email = "test@dgclub.ai",
            memberCode = "DG-M-9999",
            assignedAgentId = "agt_1",
            groupId = "grp_1",
            joiningDate = "2026-12-10",
            status = MemberStatus.ACTIVE,
            notes = "Unit test"
        )
        advanceUntilIdle()

        val afterAdd = viewModel.uiState.value.visibleMembers
        assertEquals(beforeCount + 1, afterAdd.size)
        val added = afterAdd.first { it.memberCode == "DG-M-9999" }

        val csv = viewModel.buildCsvReport(ReportType.OVERVIEW)
        assertTrue(csv.contains("DG-M-9999"))
        assertTrue(csv.contains("Test Member"))

        viewModel.deleteMember(added)
        advanceUntilIdle()
        assertEquals(beforeCount, viewModel.uiState.value.visibleMembers.size)

        collector.cancel()
    }
}
