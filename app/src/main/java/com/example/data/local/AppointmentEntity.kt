package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database entity storing medical/care appointment details locally for offline access.
 */
@Entity(
  tableName = "appointments",
  indices = [
    Index(value = ["is_past"]),
    Index(value = ["created_at"])
  ]
)
data class AppointmentEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "title")
  val title: String,

  @ColumnInfo(name = "doctor_or_clinic")
  val doctorOrClinic: String,

  @ColumnInfo(name = "date_time_display")
  val dateTimeDisplay: String,

  @ColumnInfo(name = "location")
  val location: String = "",

  @ColumnInfo(name = "appointment_type")
  val appointmentType: String = "DOCTOR", // DOCTOR, LAB, DENTAL, GENERAL

  @ColumnInfo(name = "related_parent")
  val relatedParent: String = "Both",

  @ColumnInfo(name = "notes")
  val notes: String = "",

  @ColumnInfo(name = "is_past")
  val isPast: Boolean = false,

  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "remote_id")
  val remoteId: String = ""
)
