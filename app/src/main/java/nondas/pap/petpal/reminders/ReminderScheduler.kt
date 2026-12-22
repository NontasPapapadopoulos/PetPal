package nondas.pap.petpal.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Settings
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.jvm.java

object ReminderScheduler {
    private const val TAG = "ReminderScheduler"

    fun scheduleReminder(context: Context, medicine: Medicine, settings: Settings) {
        val triggerTime = parseReminderDate(medicine.date) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildReminderPendingIntent(context, medicine)

        // Check if exact alarms are allowed (Android 12+)
        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (!canScheduleExact) {
            // Fallback to inexact alarm (no permission needed)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
            return
        }

        // Schedule exact alarm (requires SCHEDULE_EXACT_ALARM permission on Android 12+)
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

    }

    fun cancelMedicineReminder(context: Context, medicineId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildReminderPendingIntent(context, medicineId)
        alarmManager.cancel(pendingIntent)
    }


    private fun buildReminderPendingIntent(context: Context, medicine: Medicine): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            // Pass medicine data via extras
            putExtra("medicine_id", medicine.id)
            putExtra("medicine_name", medicine.name)
            putExtra("medicine_type", medicine.type.name)
            putExtra("dose", medicine.dose)
            putExtra("notes", medicine.notes)
            putExtra("repeat", medicine.repeat.name)
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            PendingIntent.FLAG_UPDATE_CURRENT
        else
            PendingIntent.FLAG_IMMUTABLE


        return PendingIntent.getBroadcast(
            context,
            medicine.id.hashCode(),
            intent,
            flags
        )
    }


    private fun buildReminderPendingIntent(context: Context, medicineId: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        else PendingIntent.FLAG_IMMUTABLE

        return PendingIntent.getBroadcast(
            context,
            medicineId.hashCode(),
            intent,
            flags
        )
    }

}


fun parseReminderDate(dateString: String): Long? {
    return try {
        val formatter = DateTimeFormatter.ISO_DATE_TIME
        val dateTime = LocalDateTime.parse(dateString, formatter)
        dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }
}