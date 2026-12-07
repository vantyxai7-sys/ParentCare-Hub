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
    HealthCheckInEntity::class
  ],
  version = 4,
  exportSchema = false
)
abstract class ParentCareDatabase : RoomDatabase() {

  abstract fun parentCareDao(): ParentCareDao
  abstract fun parentalTaskDao(): ParentalTaskDao
  abstract fun appointmentDao(): AppointmentDao
  abstract fun healthCheckInDao(): HealthCheckInDao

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

    @Volatile
    private var INSTANCE: ParentCareDatabase? = null

    fun getInstance(context: Context): ParentCareDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          ParentCareDatabase::class.java,
          "parentcare_hub_personal.db"
        )
          .addMigrations(MIGRATION_3_4)
          .fallbackToDestructiveMigration(true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
