package com.example.teammaravillaapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_account")
data class ActiveAccountEntity(@PrimaryKey val id: Int = 1, val userId: String?)
