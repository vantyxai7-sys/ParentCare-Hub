package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity storing each parent's emergency medical info card locally for instant offline access.
 */
@Entity(tableName = "parent_medical_profiles")
data class ParentMedicalProfileEntity(
  @PrimaryKey
  @ColumnInfo(name = "parent_name")
  val parentName: String, // "Mom" or "Dad"

  @ColumnInfo(name = "full_name")
  val fullName: String = "",

  @ColumnInfo(name = "date_of_birth")
  val dateOfBirth: String = "",

  @ColumnInfo(name = "blood_type")
  val bloodType: String = "Unknown",

  @ColumnInfo(name = "allergies")
  val allergies: String = "",

  @ColumnInfo(name = "conditions")
  val conditions: String = "",

  @ColumnInfo(name = "insurance_provider")
  val insuranceProvider: String = "",

  @ColumnInfo(name = "insurance_policy_id")
  val insurancePolicyId: String = "",

  @ColumnInfo(name = "preferred_hospital")
  val preferredHospital: String = "",

  @ColumnInfo(name = "primary_doctor_name")
  val primaryDoctorName: String = "",

  @ColumnInfo(name = "primary_doctor_phone")
  val primaryDoctorPhone: String = "",

  @ColumnInfo(name = "pharmacy_name")
  val pharmacyName: String = "",

  @ColumnInfo(name = "pharmacy_phone")
  val pharmacyPhone: String = "",

  @ColumnInfo(name = "emergency_notes")
  val emergencyNotes: String = "",

  @ColumnInfo(name = "updated_at")
  val updatedAt: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "updated_at_display")
  val updatedAtDisplay: String = ""
)
