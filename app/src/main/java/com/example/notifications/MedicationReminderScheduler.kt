package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.model.Medication
import com.example.model.MedicationFrequency
import java.util.Calendar

/**
 * Schedules and cancels Doze-aware local medication reminder notifications using AlarmManager.
 * Uses setAndAllowWhileIdle so no restricted SCHEDULE_EXACT_ALARM permission is required.
 */
class MedicationReminderScheduler(private val context: Context) {

  private val appContext = context.applicationContext
  private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

  init {
    ensureNotificationChannel(appContext)
  }

  fun scheduleReminder(medication: Medication) {
    if (!medication.isActive || !medication.reminderEnabled || medication.frequency == MedicationFrequency.AS_NEEDED) {
      cancelReminder(medication.id)
      return
    }
    val medIdLong = medication.id.toLongOrNull() ?: return
    val triggerAtMillis = computeNextTriggerMillis(
      hour = medication.hour,
      minute = medication.minute,
      frequency = medication.frequency
    )
    scheduleAlarmAt(
      medId = medIdLong,
      name = medication.name,
      dosage = medication.dosage,
      relatedParent = medication.relatedParent,
      instructions = medication.instructions,
      hour = medication.hour,
      minute = medication.minute,
      frequencyName = medication.frequency.name,
      triggerAtMillis = triggerAtMillis
    )
  }

  fun scheduleNextOccurrence(
    medId: Long,
    name: String,
    dosage: String,
    relatedParent: String,
    instructions: String,
    hour: Int,
    minute: Int,
    frequencyName: String
  ) {
    val freq = enumValues<MedicationFrequency>().firstOrNull {
      it.name.equals(frequencyName, ignoreCase = true)
    } ?: MedicationFrequency.DAILY
    if (freq == MedicationFrequency.AS_NEEDED) return

    val triggerAtMillis = computeNextTriggerMillis(
      hour = hour,
      minute = minute,
      frequency = freq,
      forceNextCycle = true
    )
    scheduleAlarmAt(
      medId = medId,
      name = name,
      dosage = dosage,
      relatedParent = relatedParent,
      instructions = instructions,
      hour = hour,
      minute = minute,
      frequencyName = freq.name,
      triggerAtMillis = triggerAtMillis
    )
  }

  private fun scheduleAlarmAt(
    medId: Long,
    name: String,
    dosage: String,
    relatedParent: String,
    instructions: String,
    hour: Int,
    minute: Int,
    frequencyName: String,
    triggerAtMillis: Long
  ) {
    val manager = alarmManager ?: return
    val intent = Intent(appContext, MedicationReminderReceiver::class.java).apply {
      action = ACTION_MEDICATION_REMINDER
      putExtra(EXTRA_MED_ID, medId)
      putExtra(EXTRA_MED_NAME, name)
      putExtra(EXTRA_MED_DOSAGE, dosage)
      putExtra(EXTRA_MED_PARENT, relatedParent)
      putExtra(EXTRA_MED_INSTRUCTIONS, instructions)
      putExtra(EXTRA_MED_HOUR, hour)
      putExtra(EXTRA_MED_MINUTE, minute)
      putExtra(EXTRA_MED_FREQUENCY, frequencyName)
    }
    val pendingIntent = PendingIntent.getBroadcast(
      appContext,
      requestCodeFor(medId),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    runCatching {
      manager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent
      )
    }
  }

  fun cancelReminder(medicationId: String) {
    val medIdLong = medicationId.toLongOrNull() ?: return
    val manager = alarmManager ?: return
    val intent = Intent(appContext, MedicationReminderReceiver::class.java).apply {
      action = ACTION_MEDICATION_REMINDER
    }
    val pendingIntent = PendingIntent.getBroadcast(
      appContext,
      requestCodeFor(medIdLong),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    if (pendingIntent != null) {
      manager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun cancelAll(medications: List<Medication>) {
    medications.forEach { cancelReminder(it.id) }
  }

  companion object {
    const val CHANNEL_ID = "medication_reminders"
    const val CHANNEL_NAME = "Medication Reminders"
    const val ACTION_MEDICATION_REMINDER = "com.example.action.MEDICATION_REMINDER"
    const val EXTRA_OPEN_SCREEN = "extra_open_screen"
    const val SCREEN_MEDICATIONS = "MEDICATIONS"

    const val EXTRA_MED_ID = "extra_med_id"
    const val EXTRA_MED_NAME = "extra_med_name"
    const val EXTRA_MED_DOSAGE = "extra_med_dosage"
    const val EXTRA_MED_PARENT = "extra_med_parent"
    const val EXTRA_MED_INSTRUCTIONS = "extra_med_instructions"
    const val EXTRA_MED_HOUR = "extra_med_hour"
    const val EXTRA_MED_MINUTE = "extra_med_minute"
    const val EXTRA_MED_FREQUENCY = "extra_med_frequency"

    fun requestCodeFor(medId: Long): Int = 10_000 + (medId % 100_000L).toInt()

    fun ensureNotificationChannel(context: Context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
          val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
          ).apply {
            description = "Scheduled reminders for Mom's and Dad's daily medications"
            enableVibration(true)
          }
          manager.createNotificationChannel(channel)
        }
      }
    }

    fun computeNextTriggerMillis(
      hour: Int,
      minute: Int,
      frequency: MedicationFrequency,
      nowMillis: Long = System.currentTimeMillis(),
      forceNextCycle: Boolean = false
    ): Long {
      val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      val daysToAdd = if (frequency == MedicationFrequency.WEEKLY) 7 else 1
      if (forceNextCycle || cal.timeInMillis <= nowMillis) {
        cal.add(Calendar.DAY_OF_YEAR, daysToAdd)
      }
      return cal.timeInMillis
    }
  }
}
