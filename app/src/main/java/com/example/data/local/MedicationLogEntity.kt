package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity storing taken/skipped dose logs per parent and calendar day.
 */
@Entity(
  tableName = "medication_logs",
  indices = [
    Index(value = ["medication_id"]),
    Index(value = ["date_key"]),
    Index(value = ["parent_name"])
  ]
)
data class MedicationLogEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "medication_id")
  val medicationId: Long,

  @ColumnInfo(name = "medication_name")
  val medicationName: String,

  @ColumnInfo(name = "dosage")
  val dosage: String,

  @ColumnInfo(name = "parent_name")
  val parentName: String,

  @ColumnInfo(name = "date_key")
  val dateKey: String, // "yyyy-MM-dd"

  @ColumnInfo(name = "status")
  val status: String = "TAKEN", // "TAKEN" or "SKIPPED"

  @ColumnInfo(name = "taken_at")
  val takenAt: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "timestamp_display")
  val timestampDisplay: String,

  @ColumnInfo(name = "notes")
  val notes: String = ""
)
