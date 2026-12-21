package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity storing Mom's and Dad's medication schedules and reminder settings locally.
 */
@Entity(
  tableName = "medications",
  indices = [
    Index(value = ["related_parent"]),
    Index(value = ["is_active"]),
    Index(value = ["time_slot"])
  ]
)
data class MedicationEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "name")
  val name: String,

  @ColumnInfo(name = "dosage")
  val dosage: String,

  @ColumnInfo(name = "related_parent")
  val relatedParent: String = "Mom", // "Mom", "Dad", "Both"

  @ColumnInfo(name = "frequency")
  val frequency: String = "DAILY",

  @ColumnInfo(name = "time_slot")
  val timeSlot: String = "MORNING",

  @ColumnInfo(name = "hour")
  val hour: Int = 8,

  @ColumnInfo(name = "minute")
  val minute: Int = 0,

  @ColumnInfo(name = "reminder_enabled")
  val reminderEnabled: Boolean = true,

  @ColumnInfo(name = "instructions")
  val instructions: String = "",

  @ColumnInfo(name = "prescribed_by")
  val prescribedBy: String = "",

  @ColumnInfo(name = "stock_remaining")
  val stockRemaining: Int? = null,

  @ColumnInfo(name = "is_active")
  val isActive: Boolean = true,

  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis()
)
