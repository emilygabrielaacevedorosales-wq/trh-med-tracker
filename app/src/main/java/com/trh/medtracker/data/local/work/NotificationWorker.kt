package com.trh.medtracker.data.local.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.trh.medtracker.data.local.entity.AlertSeverity
import com.trh.medtracker.data.local.entity.AppSettings
import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.domain.model.AppSettingsRepository
import com.trh.medtracker.domain.model.DoseScheduleRepository
import com.trh.medtracker.domain.model.MedicationRepository
import com.trh.medtracker.domain.model.Result
import com.trh.medtracker.domain.scheduler.DoseScheduler
import dagger.hilt.android.scopes.Singleton
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltWorker
class NotificationWorker @Inject constructor(
    @assisted context: Context,
    @assisted params: WorkerParameters,
    private val doseScheduler: DoseScheduler,
    private val medicationRepository: MedicationRepository,
    private val doseScheduleRepository: DoseScheduleRepository,
    private val appSettingsRepository: AppSettingsRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_DOSE_REMINDER = "dose_reminder"
        const val CHANNEL_DOSE_OVERDUE = "dose_overdue"
        const val CHANNEL_CRITICAL = "critical_alerts"
        const val CHANNEL_ADHERENCE = "adherence"
        const val WORK_NAME = "dose_notification_check"
    }

    override suspend fun doWork(): Result {
        return try {
            val settings = appSettingsRepository.get().getOrThrow()
            if (!settings.notificationsEnabled) {
                return Result.success()
            }

            val now = java.time.Instant.now()
            val medications = medicationRepository.getAllActive().first().getOrThrow()

            for (medication in medications) {
                checkAndNotifyMedication(medication, now, settings)
            }

            // Check for overdue doses
            checkOverdueDoses(now, settings)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun checkAndNotifyMedication(
        medication: Medication,
        now: java.time.Instant,
        settings: AppSettings
    ) {
        val schedules = doseScheduleRepository.getCurrentlyDue(now).first().getOrThrow()
        val medSchedules = schedules.filter { it.medicationId == medication.id }

        for (schedule in medSchedules) {
            val minutesUntilDue = java.time.Duration.between(now, schedule.scheduledTime).toMinutes()

            // Check if we should send reminder
            val reminderMinutes = settings.defaultNotificationTiming.minutesBefore
            if (minutesUntilDue <= reminderMinutes && minutesUntilDue > 0) {
                sendDoseReminder(medication, schedule, minutesUntilDue.toInt(), settings)
            }
        }
    }

    private suspend fun checkOverdueDoses(now: java.time.Instant, settings: AppSettings) {
        val overdueSchedules = doseScheduleRepository.getOverdue(now).first().getOrThrow()

        for (schedule in overdueSchedules) {
            val medication = medicationRepository.getById(schedule.medicationId).first().getOrThrow()
            if (medication != null) {
                sendOverdueNotification(medication, schedule, settings)
            }
        }
    }

    private fun sendDoseReminder(
        medication: Medication,
        schedule: DoseSchedule,
        minutesUntil: Int,
        settings: AppSettings
    ) {
        val channelId = if (minutesUntil <= 5) CHANNEL_DOSE_OVERDUE else CHANNEL_DOSE_REMINDER
        val title = "Hora de tu dosis: ${medication.name}"
        val message = when {
            minutesUntil <= 0 -> "Tu dosis estaba programada para ahora"
            minutesUntil == 1 -> "Tu dosis es en 1 minuto"
            else -> "Tu dosis es en $minutesUntil minutos"
        }

        val intent = createDoseIntent(medication, schedule)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            schedule.id.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(getNotificationIcon(medication.type))
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(if (minutesUntil <= 5) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Omitir",
                    createDismissPendingIntent(schedule.id)
                ).build()
            )
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_menu_save,
                    "Tomada",
                    createTakenPendingIntent(medication.id, schedule.id)
                ).build()
            )

        if (settings.doseReminderVibration) {
            builder.setVibrate(longArrayOf(0, 500, 200, 500))
        }

        if (settings.doseReminderSound != null) {
            // Custom sound would be set here
        }

        notify(notificationId(schedule.id), builder.build())
    }

    private fun sendOverdueNotification(
        medication: Medication,
        schedule: DoseSchedule,
        settings: AppSettings
    ) {
        val minutesOverdue = java.time.Duration.between(schedule.windowEnd, java.time.Instant.now()).toMinutes()
        val title = "Dosis vencida: ${medication.name}"
        val message = "Tu dosis estaba programada hace $minutesOverdue minutos"

        val intent = createDoseIntent(medication, schedule)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            (schedule.id + "_overdue").hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_DOSE_OVERDUE)
            .setSmallIcon(getNotificationIcon(medication.type))
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_menu_save,
                    "Marcar como tomada",
                    createTakenPendingIntent(medication.id, schedule.id)
                ).build()
            )
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Omitir",
                    createDismissPendingIntent(schedule.id)
                ).build()
            )

        if (settings.criticalAlertsOverrideQuiet) {
            builder.setFullScreenIntent(pendingIntent, true)
        }

        notify(notificationId(schedule.id) + 10000, builder.build())
    }

    private fun createDoseIntent(medication: Medication, schedule: DoseSchedule): Intent {
        return Intent(applicationContext, com.trh.medtracker.MainActivity::class.java).apply {
            action = "ACTION_LOG_DOSE"
            putExtra("medication_id", medication.id)
            putExtra("schedule_id", schedule.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }

    private fun createTakenPendingIntent(medicationId: String, scheduleId: String): PendingIntent {
        val intent = Intent(applicationContext, DoseActionReceiver::class.java).apply {
            action = "ACTION_DOSE_TAKEN"
            putExtra("medication_id", medicationId)
            putExtra("schedule_id", scheduleId)
        }
        return PendingIntent.getBroadcast(
            applicationContext,
            (medicationId + scheduleId + "taken").hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun createDismissPendingIntent(scheduleId: String): PendingIntent {
        val intent = Intent(applicationContext, DoseActionReceiver::class.java).apply {
            action = "ACTION_DOSE_DISMISSED"
            putExtra("schedule_id", scheduleId)
        }
        return PendingIntent.getBroadcast(
            applicationContext,
            (scheduleId + "dismiss").hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun notify(id: Int, notification: android.app.Notification) {
        val manager = NotificationManagerCompat.from(applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (manager.areNotificationsEnabled()) {
                manager.notify(id, notification)
            }
        } else {
            manager.notify(id, notification)
        }
    }

    private fun notificationId(scheduleId: String): Int {
        return scheduleId.hashCode().absoluteValue % 10000
    }

    private fun getNotificationIcon(type: com.trh.medtracker.data.local.entity.MedicationType): Int {
        return when (type) {
            com.trh.medtracker.data.local.entity.MedicationType.ESTRADIOL -> R.drawable.ic_notification_estrogen
            com.trh.medtracker.data.local.entity.MedicationType.PROGESTERONE -> R.drawable.ic_notification_progesterone
            com.trh.medtracker.data.local.entity.MedicationType.TESTOSTERONE -> R.drawable.ic_notification_testosterone
            com.trh.medtracker.data.local.entity.MedicationType.ANTI_ANDROGEN -> R.drawable.ic_notification_anti_androgen
            com.trh.medtracker.data.local.entity.MedicationType.GNRH_ANALOG -> R.drawable.ic_notification_gnrh
            else -> R.drawable.ic_notification_medication
        }
    }
}

/**
 * Broadcast receiver for notification actions.
 */
class DoseActionReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "ACTION_DOSE_TAKEN" -> {
                val medicationId = intent.getStringExtra("medication_id") ?: return
                val scheduleId = intent.getStringExtra("schedule_id") ?: return
                // TODO: Delegate to repository via WorkManager or Service
            }
            "ACTION_DOSE_DISMISSED" -> {
                val scheduleId = intent.getStringExtra("schedule_id") ?: return
                // TODO: Mark as skipped
            }
        }
    }
}