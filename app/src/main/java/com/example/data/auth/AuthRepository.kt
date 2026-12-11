package com.example.data.auth

import com.example.data.model.AuthUser
import com.example.data.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Abstraction separating authentication from UI/ViewModel.
 * Swap [DemoAuthRepository] with a FirebaseAuthRepository implementation
 * when connecting production Firebase Authentication.
 */
interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>
    suspend fun signInWithCredentials(identifier: String, password: String): Result<AuthUser>
    suspend fun signInDemoRole(role: UserRole): Result<AuthUser>
    suspend fun updateOwnProfile(displayName: String, email: String, mobileNumber: String): Result<AuthUser>
    suspend fun signOut()
}

/**
 * Frontend-only demo authentication provider.
 * Uses local in-memory accounts and clearly marks sessions as demo preview.
 */
class DemoAuthRepository : AuthRepository {

    private val demoUsers = mapOf(
        UserRole.ADMIN to AuthUser(
            uid = "demo_admin_01",
            displayName = "Siddharth Rao",
            email = "admin@dgclub.ai",
            mobileNumber = "+91 98765 00001",
            role = UserRole.ADMIN,
            isDemoAccount = true
        ),
        UserRole.AGENT to AuthUser(
            uid = "demo_agent_01",
            displayName = "Vikram Mehta",
            email = "vikram.agent@dgclub.ai",
            mobileNumber = "+91 98765 11002",
            role = UserRole.AGENT,
            linkedAgentId = "agt_1",
            isDemoAccount = true
        ),
        UserRole.MEMBER to AuthUser(
            uid = "demo_member_01",
            displayName = "Aarav Sharma",
            email = "aarav.sharma@dgclub.ai",
            mobileNumber = "+91 98765 22003",
            role = UserRole.MEMBER,
            linkedMemberId = "mem_1",
            isDemoAccount = true
        )
    ).toMutableMap()

    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    override suspend fun signInWithCredentials(identifier: String, password: String): Result<AuthUser> {
        delay(350) // Simulate brief auth latency for responsive loading UI
        val trimmed = identifier.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your mobile number or email."))
        }
        val isEmail = trimmed.contains("@")
        if (isEmail && !Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(trimmed)) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        val digitsOnly = trimmed.filter { it.isDigit() }
        if (!isEmail && digitsOnly.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number or email."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }

        val normalized = trimmed.lowercase()
        val matchedRole = when {
            normalized.contains("admin") || digitsOnly.endsWith("00001") -> UserRole.ADMIN
            normalized.contains("agent") || normalized.contains("vikram") || digitsOnly.endsWith("11002") -> UserRole.AGENT
            normalized.contains("member") || normalized.contains("aarav") || digitsOnly.endsWith("22003") -> UserRole.MEMBER
            else -> UserRole.MEMBER
        }

        val baseUser = demoUsers[matchedRole]!!
        val sessionUser = if (normalized == baseUser.email.lowercase() || digitsOnly == baseUser.mobileNumber.filter { it.isDigit() }) {
            baseUser
        } else {
            // Allow custom demo login identifier mapped to resolved role
            baseUser.copy(
                email = if (isEmail) trimmed else baseUser.email,
                mobileNumber = if (!isEmail) trimmed else baseUser.mobileNumber
            )
        }
        _currentUser.value = sessionUser
        return Result.success(sessionUser)
    }

    override suspend fun signInDemoRole(role: UserRole): Result<AuthUser> {
        delay(220)
        val user = demoUsers[role] ?: return Result.failure(IllegalStateException("Demo role unavailable"))
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun updateOwnProfile(
        displayName: String,
        email: String,
        mobileNumber: String
    ): Result<AuthUser> {
        val current = _currentUser.value
            ?: return Result.failure(IllegalStateException("No active session."))
        val updated = current.copy(
            displayName = displayName.trim(),
            email = email.trim(),
            mobileNumber = mobileNumber.trim()
        )
        demoUsers[current.role] = updated
        _currentUser.value = updated
        return Result.success(updated)
    }

    override suspend fun signOut() {
        _currentUser.value = null
    }
}
