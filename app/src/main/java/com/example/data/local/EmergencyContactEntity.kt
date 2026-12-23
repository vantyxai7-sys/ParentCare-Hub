package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity storing quick-dial emergency contacts for Mom, Dad, or both parents.
 */
@Entity(
  tableName = "emergency_contacts",
  indices = [
    Index(value = ["related_parent"]),
    Index(value = ["is_primary"])
  ]
)
data class EmergencyContactEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "name")
  val name: String,

  @ColumnInfo(name = "relationship")
  val relationship: String = "",

  @ColumnInfo(name = "phone")
  val phone: String,

  @ColumnInfo(name = "role")
  val role: String = "FAMILY",

  @ColumnInfo(name = "related_parent")
  val relatedParent: String = "Both", // "Mom", "Dad", or "Both"

  @ColumnInfo(name = "is_primary")
  val isPrimary: Boolean = false,

  @ColumnInfo(name = "notes")
  val notes: String = "",

  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis()
)
