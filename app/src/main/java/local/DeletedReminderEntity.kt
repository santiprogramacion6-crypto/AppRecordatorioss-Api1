package com.example.apprecordatorios.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deleted_reminders")
data class DeletedReminderEntity(
    @PrimaryKey
    val remoteId: Int
)