package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database entity storing historical parent health check-in logs locally for offline access.
 */
@Entity(
  tableName = "health_checkin_logs",
  indices = [
    Index(value = ["parent_name"]),
    Index(value = ["recorded_at"])
  ]
)
data class HealthCheckInEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "parent_name")
  val parentName: String,

  @ColumnInfo(name = "status_option")
  val statusOption: String, // CheckInOption enum name: DOING_GOOD, PLEASE_CALL_ME, NEED_HELP

  @ColumnInfo(name = "status_label")
  val statusLabel: String,

  @ColumnInfo(name = "timestamp_display")
  val timestampDisplay: String,

  @ColumnInfo(name = "notes")
  val notes: String = "",

  @ColumnInfo(name = "recorded_at")
  val recordedAt: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "synced_to_cloud")
  val syncedToCloud: Boolean = false
)
