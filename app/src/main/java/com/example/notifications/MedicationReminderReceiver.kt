package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Displays a local reminder notification when a scheduled medication alarm fires,
 * and schedules the next recurring cycle.
 */
class MedicationReminderReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != MedicationReminderScheduler.ACTION_MEDICATION_REMINDER) return

    val medId = intent.getLongExtra(MedicationReminderScheduler.EXTRA_MED_ID, -1L)
    if (medId < 0L) return

    val name = intent.getStringExtra(MedicationReminderScheduler.EXTRA_MED_NAME) ?: "Medication"
    val dosage = intent.getStringExtra(MedicationReminderScheduler.EXTRA_MED_DOSAGE).orEmpty()
    val parent = intent.getStringExtra(MedicationReminderScheduler.EXTRA_MED_PARENT) ?: "Mom"
    val instructions = intent.getStringExtra(MedicationReminderScheduler.EXTRA_MED_INSTRUCTIONS).orEmpty()
    val hour = intent.getIntExtra(MedicationReminderScheduler.EXTRA_MED_HOUR, 8)
    val minute = intent.getIntExtra(MedicationReminderScheduler.EXTRA_MED_MINUTE, 0)
    val frequencyName = intent.getStringExtra(MedicationReminderScheduler.EXTRA_MED_FREQUENCY) ?: "DAILY"

    // Schedule next recurring reminder first so it stays active even if notifications are muted
    MedicationReminderScheduler(context).scheduleNextOccurrence(
      medId = medId,
      name = name,
      dosage = dosage,
      relatedParent = parent,
      instructions = instructions,
      hour = hour,
      minute = minute,
      frequencyName = frequencyName
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }

    MedicationReminderScheduler.ensureNotificationChannel(context)

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
      putExtra(
        MedicationReminderScheduler.EXTRA_OPEN_SCREEN,
        MedicationReminderScheduler.SCREEN_MEDICATIONS
      )
    }
    val contentIntent = PendingIntent.getActivity(
      context,
      MedicationReminderScheduler.requestCodeFor(medId),
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val doseSuffix = if (dosage.isNotBlank()) " ($dosage)" else ""
    val bodyText = if (instructions.isNotBlank()) {
      "Time for $parent's $name$doseSuffix • $instructions"
    } else {
      "Time for $parent's $name$doseSuffix. Tap to mark it taken."
    }

    val notification = NotificationCompat.Builder(context, MedicationReminderScheduler.CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle("Medication Reminder • $parent")
      .setContentText(bodyText)
      .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(contentIntent)
      .build()

    runCatching {
      NotificationManagerCompat.from(context)
        .notify(MedicationReminderScheduler.requestCodeFor(medId), notification)
    }
  }
}
