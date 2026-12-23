package nondas.pap.petpal.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import nondas.pap.petpal.MainActivity
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.domain.model.Reminder

object ReminderNotifications {

    private const val CHANNEL_ID = "medicine_reminders"

    fun notificationId(medicineId: String): Int = medicineId.hashCode()

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun show(context: Context, reminder: Reminder) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        createChannel(context)

        val message = context.getString(
            reminder.reminderDay.messageRes,
            reminder.petName,
            context.getString(reminder.medicineType.labelRes)
        )
        val title = reminder.medicineName.ifBlank { context.getString(R.string.app_name) }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.pets_24px)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .addAction(
                0,
                context.getString(R.string.ok),
                ReminderActionReceiver.pendingIntent(context, ReminderActionReceiver.ACTION_OK, reminder)
            )
            .addAction(
                0,
                context.getString(R.string.reminder_action_done),
                ReminderActionReceiver.pendingIntent(context, ReminderActionReceiver.ACTION_DONE, reminder)
            )
            .build()

        NotificationManagerCompat.from(context)
            .notify(notificationId(reminder.medicineId), notification)
    }

    @get:StringRes
    private val ReminderDay.messageRes: Int
        get() = when (this) {
            ReminderDay.SAME_DAY -> R.string.reminder_message_today
            ReminderDay.ONE_DAY_BEFORE -> R.string.reminder_message_tomorrow
            ReminderDay.TWO_DAYS_BEFORE -> R.string.reminder_message_two_days
        }

    @get:StringRes
    private val MedicineType.labelRes: Int
        get() = when (this) {
            MedicineType.Vaccine -> R.string.vaccine
            MedicineType.Pill -> R.string.pill
            MedicineType.Treatment -> R.string.treatment
            MedicineType.Other -> R.string.other
        }
}
