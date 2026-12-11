package com.example.data.remote

/**
 * Production Firebase Integration Readiness Blueprint for DG CLUB AI.
 *
 * This project uses [com.example.data.auth.DemoAuthRepository] and
 * [com.example.data.repository.InMemoryDemoClubRepository] for frontend preview.
 * When provisioning Firebase Auth + Cloud Firestore:
 *
 * 1. Collections Schema:
 *    - /users/{uid}: { uid, displayName, email, mobileNumber, role ("ADMIN"|"AGENT"|"MEMBER"), linkedAgentId, linkedMemberId }
 *    - /agents/{agentId}: { id, agentCode, name, mobileNumber, email, region }
 *    - /groups/{groupId}: { id, groupCode, name, adminName, assignedAgentIds: string[], description, createdDate }
 *    - /members/{memberId}: { id, memberCode, name, mobileNumber, email, assignedAgentId, groupId, joiningDate, status, notes, ownerUid }
 *    - /meetings/{meetingId}: { id, title, date, time, groupId, description, attendance: map<memberId, "PRESENT"|"ABSENT"> }
 *
 * 2. Role-Based Firestore Security Rules Contract:
 *    rules_version = '2';
 *    service cloud.firestore {
 *      match /databases/{database}/documents {
 *        function userDoc() {
 *          return get(/databases/$(database)/documents/users/$(request.auth.uid)).data;
 *        }
 *        function isAdmin() { return request.auth != null && userDoc().role == 'ADMIN'; }
 *        function isAgent() { return request.auth != null && userDoc().role == 'AGENT'; }
 *        function isMember() { return request.auth != null && userDoc().role == 'MEMBER'; }
 *
 *        match /users/{uid} {
 *          allow read: if isAdmin() || (request.auth != null && request.auth.uid == uid);
 *          allow write: if isAdmin() || (request.auth != null && request.auth.uid == uid
 *            && request.resource.data.role == resource.data.role);
 *        }
 *        match /agents/{agentId} {
 *          allow read: if isAdmin()
 *            || (isAgent() && userDoc().linkedAgentId == agentId)
 *            || (isMember() && get(/databases/$(database)/documents/members/$(userDoc().linkedMemberId)).data.assignedAgentId == agentId);
 *          allow write: if isAdmin();
 *        }
 *        match /groups/{groupId} {
 *          allow read: if isAdmin()
 *            || (isAgent() && userDoc().linkedAgentId in resource.data.assignedAgentIds)
 *            || (isMember() && get(/databases/$(database)/documents/members/$(userDoc().linkedMemberId)).data.groupId == groupId);
 *          allow create, delete: if isAdmin();
 *          allow update: if isAdmin() || (isAgent() && userDoc().linkedAgentId in resource.data.assignedAgentIds);
 *        }
 *        match /members/{memberId} {
 *          allow read: if isAdmin()
 *            || (isAgent() && resource.data.assignedAgentId == userDoc().linkedAgentId)
 *            || (isMember() && memberId == userDoc().linkedMemberId);
 *          allow create: if isAdmin()
 *            || (isAgent() && request.resource.data.assignedAgentId == userDoc().linkedAgentId);
 *          allow update: if isAdmin()
 *            || (isAgent() && resource.data.assignedAgentId == userDoc().linkedAgentId)
 *            || (isMember() && memberId == userDoc().linkedMemberId
 *                && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['name', 'mobileNumber', 'email']));
 *          allow delete: if isAdmin();
 *        }
 *        match /meetings/{meetingId} {
 *          allow read: if isAdmin()
 *            || (isAgent() && userDoc().linkedAgentId in get(/databases/$(database)/documents/groups/$(resource.data.groupId)).data.assignedAgentIds)
 *            || (isMember() && get(/databases/$(database)/documents/members/$(userDoc().linkedMemberId)).data.groupId == resource.data.groupId);
 *          allow create, update: if isAdmin()
 *            || (isAgent() && userDoc().linkedAgentId in get(/databases/$(database)/documents/groups/$(request.resource.data.groupId)).data.assignedAgentIds);
 *          allow delete: if isAdmin();
 *        }
 *      }
 *    }
 */
object FirebaseIntegrationContract {
    const val TODAY_REFERENCE_DATE = "2026-12-10"
}
