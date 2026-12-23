package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    ParentalTaskEntity::class,
    AppointmentEntity::class,
    HealthCheckInEntity::class,
    MedicationEntity::class,
    MedicationLogEntity::class,
    ParentMedicalProfileEntity::class,
    EmergencyContactEntity::class
  ],
  version = 6,
  exportSchema = false
)
abstract class ParentCareDatabase : RoomDatabase() {

  abstract fun parentCareDao(): ParentCareDao
  abstract fun parentalTaskDao(): ParentalTaskDao
  abstract fun appointmentDao(): AppointmentDao
  abstract fun healthCheckInDao(): HealthCheckInDao
  abstract fun medicationDao(): MedicationDao
  abstract fun emergencyInfoDao(): EmergencyInfoDao

  companion object {
    val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `appointments` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `title` TEXT NOT NULL,
            `doctor_or_clinic` TEXT NOT NULL,
            `date_time_display` TEXT NOT NULL,
            `location` TEXT NOT NULL,
            `appointment_type` TEXT NOT NULL,
            `related_parent` TEXT NOT NULL,
            `notes` TEXT NOT NULL,
            `is_past` INTEGER NOT NULL,
            `created_at` INTEGER NOT NULL,
            `remote_id` TEXT NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_appointments_is_past` ON `appointments` (`is_past`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_appointments_created_at` ON `appointments` (`created_at`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `health_checkin_logs` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `parent_name` TEXT NOT NULL,
            `status_option` TEXT NOT NULL,
            `status_label` TEXT NOT NULL,
            `timestamp_display` TEXT NOT NULL,
            `notes` TEXT NOT NULL,
            `recorded_at` INTEGER NOT NULL,
            `synced_to_cloud` INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_checkin_logs_parent_name` ON `health_checkin_logs` (`parent_name`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_checkin_logs_recorded_at` ON `health_checkin_logs` (`recorded_at`)")
      }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `medications` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `name` TEXT NOT NULL,
            `dosage` TEXT NOT NULL,
            `related_parent` TEXT NOT NULL,
            `frequency` TEXT NOT NULL,
            `time_slot` TEXT NOT NULL,
            `hour` INTEGER NOT NULL,
            `minute` INTEGER NOT NULL,
            `reminder_enabled` INTEGER NOT NULL,
            `instructions` TEXT NOT NULL,
            `prescribed_by` TEXT NOT NULL,
            `stock_remaining` INTEGER,
            `is_active` INTEGER NOT NULL,
            `created_at` INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medications_related_parent` ON `medications` (`related_parent`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medications_is_active` ON `medications` (`is_active`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medications_time_slot` ON `medications` (`time_slot`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `medication_logs` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `medication_id` INTEGER NOT NULL,
            `medication_name` TEXT NOT NULL,
            `dosage` TEXT NOT NULL,
            `parent_name` TEXT NOT NULL,
            `date_key` TEXT NOT NULL,
            `status` TEXT NOT NULL,
            `taken_at` INTEGER NOT NULL,
            `timestamp_display` TEXT NOT NULL,
            `notes` TEXT NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medication_logs_medication_id` ON `medication_logs` (`medication_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medication_logs_date_key` ON `medication_logs` (`date_key`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_medication_logs_parent_name` ON `medication_logs` (`parent_name`)")
      }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `parent_medical_profiles` (
            `parent_name` TEXT NOT NULL,
            `full_name` TEXT NOT NULL,
            `date_of_birth` TEXT NOT NULL,
            `blood_type` TEXT NOT NULL,
            `allergies` TEXT NOT NULL,
            `conditions` TEXT NOT NULL,
            `insurance_provider` TEXT NOT NULL,
            `insurance_policy_id` TEXT NOT NULL,
            `preferred_hospital` TEXT NOT NULL,
            `primary_doctor_name` TEXT NOT NULL,
            `primary_doctor_phone` TEXT NOT NULL,
            `pharmacy_name` TEXT NOT NULL,
            `pharmacy_phone` TEXT NOT NULL,
            `emergency_notes` TEXT NOT NULL,
            `updated_at` INTEGER NOT NULL,
            `updated_at_display` TEXT NOT NULL,
            PRIMARY KEY(`parent_name`)
          )
          """.trimIndent()
        )

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `emergency_contacts` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `name` TEXT NOT NULL,
            `relationship` TEXT NOT NULL,
            `phone` TEXT NOT NULL,
            `role` TEXT NOT NULL,
            `related_parent` TEXT NOT NULL,
            `is_primary` INTEGER NOT NULL,
            `notes` TEXT NOT NULL,
            `created_at` INTEGER NOT NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_emergency_contacts_related_parent` ON `emergency_contacts` (`related_parent`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_emergency_contacts_is_primary` ON `emergency_contacts` (`is_primary`)")
      }
    }

    @Volatile
    private var INSTANCE: ParentCareDatabase? = null

    fun getInstance(context: Context): ParentCareDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          ParentCareDatabase::class.java,
          "parentcare_hub_personal.db"
        )
          .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
          .fallbackToDestructiveMigration(true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
