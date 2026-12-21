package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.MedicationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Restores all active local medication reminders from Room after device reboot.
 */
class MedicationBootReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = MedicationRepository.getInstance(context)
        val scheduler = MedicationReminderScheduler(context)
        repo.getActiveReminderMedicationsOnce().forEach { med ->
          scheduler.scheduleReminder(med)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
