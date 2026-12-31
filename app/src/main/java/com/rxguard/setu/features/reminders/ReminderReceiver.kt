package com.rxguard.setu.features.reminders

import com.rxguard.setu.MainActivity
import com.rxguard.setu.R
import com.rxguard.setu.data.Db

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rxguard.setu.data.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
  private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  override fun scheduleNext(reminder: ReminderEntity) {
    val triggerAt = nextTriggerMillis(reminder, System.currentTimeMillis()) ?: run {
      cancel(reminder.id)
      return
    }
    val pi = triggerPendingIntent(
      context = context,
      reminderId = reminder.id,
      medicineId = reminder.medicineId,
      medicineName = reminder.medicineName,
      scheduledTimeMillis = triggerAt,
      requestCode = reminder.id.toInt(),
    )
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
  }

  override fun cancel(reminderId: Long) {
    val intent = Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_TRIGGER)
    val pi = PendingIntent.getBroadcast(
      context,
      reminderId.toInt(),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
    )
    if (pi != null) alarmManager.cancel(pi)
  }

  override fun scheduleSnooze(reminderId: Long, medicineId: Long, medicineName: String, triggerAtMillis: Long) {
    val pi = triggerPendingIntent(
      context = context,
      reminderId = reminderId,
      medicineId = medicineId,
      medicineName = medicineName,
      scheduledTimeMillis = triggerAtMillis,
      requestCode = (reminderId + 100_000L).toInt(),
    )
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
  }

  private fun triggerPendingIntent(
    context: Context,
    reminderId: Long,
    medicineId: Long,
    medicineName: String,
    scheduledTimeMillis: Long,
    requestCode: Int,
  ): PendingIntent {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      action = ReminderReceiver.ACTION_TRIGGER
      putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
      putExtra(ReminderReceiver.EXTRA_MEDICINE_ID, medicineId)
      putExtra(ReminderReceiver.EXTRA_MEDICINE_NAME, medicineName)
      putExtra(ReminderReceiver.EXTRA_SCHEDULED_TIME, scheduledTimeMillis)
    }
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}

object ReminderNotificationHelper {
  const val CHANNEL_ID = "rxguard_reminders"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          "Medication Reminders",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "Scheduled medication reminders and adherence actions"
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

  fun showReminder(
    context: Context,
    reminderId: Long,
    medicineId: Long,
    medicineName: String,
    scheduledTimeMillis: Long,
  ) {
    if (!hasPermission(context)) return
    ensureChannel(context)
    val notifId = (reminderId * 31 + (scheduledTimeMillis / 60_000L)).toInt()

    val openIntent = PendingIntent.getActivity(
      context,
      notifId,
      Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun actionPi(action: String, offset: Int): PendingIntent {
      val intent = Intent(context, ReminderReceiver::class.java).apply {
        this.action = action
        putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
        putExtra(ReminderReceiver.EXTRA_MEDICINE_ID, medicineId)
        putExtra(ReminderReceiver.EXTRA_MEDICINE_NAME, medicineName)
        putExtra(ReminderReceiver.EXTRA_SCHEDULED_TIME, scheduledTimeMillis)
        putExtra(ReminderReceiver.EXTRA_NOTIF_ID, notifId)
      }
      return PendingIntent.getBroadcast(
        context,
        notifId + offset,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_launcher)
      .setContentTitle(medicineName)
      .setContentText("Scheduled medication reminder")
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(openIntent)
      .addAction(0, "Taken", actionPi(ReminderReceiver.ACTION_TAKEN, 1))
      .addAction(0, "Skipped", actionPi(ReminderReceiver.ACTION_SKIPPED, 2))
      .addAction(0, "Snooze 15m", actionPi(ReminderReceiver.ACTION_SNOOZE, 3))
      .build()

    NotificationManagerCompat.from(context).notify(notifId, notification)
  }
}

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    val pending = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val dao = Db.get(context).dao()
        val scheduler = AndroidReminderScheduler(context)
        val repo = ReminderRepository(dao, scheduler)

        when (action) {
          Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIMEZONE_CHANGED -> {
            repo.rescheduleAllActive()
          }
          ACTION_TRIGGER -> {
            val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, 0L)
            val medicineId = intent.getLongExtra(EXTRA_MEDICINE_ID, 0L)
            val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME).orEmpty()
            val scheduledTime = intent.getLongExtra(EXTRA_SCHEDULED_TIME, System.currentTimeMillis())
            if (reminderId != 0L && dao.reminderExists(reminderId)) {
              repo.recordEvent(reminderId, medicineId, medicineName, scheduledTime, ReminderStatus.PENDING)
              ReminderNotificationHelper.showReminder(context, reminderId, medicineId, medicineName, scheduledTime)
              dao.activeReminders().firstOrNull { it.id == reminderId }?.let { scheduler.scheduleNext(it) }
            }
          }
          ACTION_TAKEN, ACTION_SKIPPED, ACTION_SNOOZE -> {
            val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, 0L)
            val medicineId = intent.getLongExtra(EXTRA_MEDICINE_ID, 0L)
            val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME).orEmpty()
            val scheduledTime = intent.getLongExtra(EXTRA_SCHEDULED_TIME, 0L)
            val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 0)
            if (notifId != 0) NotificationManagerCompat.from(context).cancel(notifId)
            if (reminderId != 0L && scheduledTime != 0L) {
              val status = when (action) {
                ACTION_TAKEN -> ReminderStatus.TAKEN
                ACTION_SKIPPED -> ReminderStatus.SKIPPED
                else -> ReminderStatus.SNOOZED
              }
              repo.recordEvent(reminderId, medicineId, medicineName, scheduledTime, status)
              if (action == ACTION_SNOOZE) {
                scheduler.scheduleSnooze(reminderId, medicineId, medicineName, System.currentTimeMillis() + 15 * 60_000L)
              }
            }
          }
        }
      } finally {
        pending.finish()
      }
    }
  }

  companion object {
    const val ACTION_TRIGGER = "com.rxguard.setu.ACTION_REMINDER_TRIGGER"
    const val ACTION_TAKEN = "com.rxguard.setu.ACTION_REMINDER_TAKEN"
    const val ACTION_SKIPPED = "com.rxguard.setu.ACTION_REMINDER_SKIPPED"
    const val ACTION_SNOOZE = "com.rxguard.setu.ACTION_REMINDER_SNOOZE"
    const val EXTRA_REMINDER_ID = "reminder_id"
    const val EXTRA_MEDICINE_ID = "medicine_id"
    const val EXTRA_MEDICINE_NAME = "medicine_name"
    const val EXTRA_SCHEDULED_TIME = "scheduled_time"
    const val EXTRA_NOTIF_ID = "notif_id"
  }
}
