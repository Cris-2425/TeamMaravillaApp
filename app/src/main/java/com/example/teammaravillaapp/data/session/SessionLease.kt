package com.example.teammaravillaapp.data.session

import com.example.teammaravillaapp.data.remote.BearerSession

data class SessionLease(val ownerId: String, val token: String, val epoch: Long) {
    override fun toString() = "SessionLease[REDACTED]"
}
interface SyncSession {
    suspend fun awaitSession() = Unit
    fun capture(owner: String): SessionLease?
    fun accepts(lease: SessionLease): Boolean
    suspend fun reject(lease: SessionLease)
}
interface BoundBearerSession : BearerSession, SyncSession
