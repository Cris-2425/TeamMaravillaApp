package com.example.teammaravillaapp.data.session

import com.example.teammaravillaapp.data.remote.BearerSession

// Solo en memoria y como tag de OkHttp; nunca se persiste ni se incluye en logs.
data class SessionLease(val ownerId: String, val token: String, val epoch: Long) {
    override fun toString() = "SessionLease[REDACTED]"
}
interface SyncSession {
    fun capture(owner: String): SessionLease?
    fun accepts(lease: SessionLease): Boolean
    suspend fun reject(lease: SessionLease)
}
interface BoundBearerSession : BearerSession, SyncSession
