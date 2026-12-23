package nondas.pap.petpal.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import nondas.pap.petpal.domain.model.Reminder
import nondas.pap.petpal.domain.reminder.ReminderScheduler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(reminder: Reminder) {
        val intent = ReminderReceiver.createIntent(context, reminder.medicineId)
            .putExtras(ReminderExtras.toBundle(reminder))
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canScheduleExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, pendingIntent
            )
        } else {
            // No exact-alarm permission: the system may deliver it a little late.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, pendingIntent
            )
        }
        track(reminder.medicineId)
    }

    override fun cancel(medicineId: String, dismissNotification: Boolean) {
        PendingIntent.getBroadcast(
            context,
            0,
            ReminderReceiver.createIntent(context, medicineId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
        untrack(context, medicineId)

        if (dismissNotification) {
            NotificationManagerCompat.from(context)
                .cancel(ReminderNotifications.notificationId(medicineId))
        }
    }

    override fun cancelAll(dismissNotifications: Boolean) {
        trackedIds(context).forEach { cancel(it, dismissNotifications) }
    }

    private fun track(medicineId: String) {
        prefs(context).edit { putStringSet(KEY_IDS, trackedIds(context) + medicineId) }
    }

    companion object {
        private const val PREFS_NAME = "reminders"
        private const val KEY_IDS = "scheduled_medicine_ids"

        private fun prefs(context: Context) =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        private fun trackedIds(context: Context): Set<String> =
            prefs(context).getStringSet(KEY_IDS, emptySet()).orEmpty().toSet()

        /** Called once an alarm has fired, so the id is no longer tracked as pending. */
        fun untrack(context: Context, medicineId: String) {
            prefs(context).edit { putStringSet(KEY_IDS, trackedIds(context) - medicineId) }
        }
    }
}
