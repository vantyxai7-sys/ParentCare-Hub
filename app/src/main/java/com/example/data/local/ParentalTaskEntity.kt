package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity storing parental tasks.
 * Includes fields for title, due date, status, and assigned family member as requested.
 */
@Entity(tableName = "parental_tasks")
data class ParentalTaskEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  @ColumnInfo(name = "title")
  val title: String,

  @ColumnInfo(name = "due_date")
  val dueDate: String,

  @ColumnInfo(name = "status")
  val status: String = "PENDING", // "PENDING" or "COMPLETED"

  @ColumnInfo(name = "assigned_family_member")
  val assignedFamilyMember: String,

  @ColumnInfo(name = "related_parent")
  val relatedParent: String = "Both", // "Dad", "Mom", "Both"

  @ColumnInfo(name = "priority")
  val priority: String = "Normal", // "Low", "Normal", "High"

  @ColumnInfo(name = "notes")
  val notes: String = "",

  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "remote_id")
  val remoteId: String = ""
)
