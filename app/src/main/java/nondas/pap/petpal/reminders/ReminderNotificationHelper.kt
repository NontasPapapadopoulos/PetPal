import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import nondas.pap.petpal.MainActivity
import nondas.pap.petpal.R
import nondas.pap.petpal.reminders.ReminderDoneActionReceiver
import kotlin.jvm.java

object ReminderNotificationHelper {

    private const val CHANNEL_ID = "medicine_reminders"
    private const val NOTIFICATION_ID_BASE = 1000

    fun showMedicineReminderNotification(
        context: Context,
        medicineId: String,
        medicineName: String,
        petName: String?,
        dose: String,
        notes: String?,
        repeat: String
    ) {
        // Ensure channel exists
        ensureChannelCreated(context)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Tap action: open your app to the medicine detail screen
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_medicine_id", medicineId)
            // Optionally pass display data
            putExtra("medicine_name", medicineName)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentIntent = PendingIntent.getActivity(
            context,
            medicineId.hashCode(),
            intent,
            flags
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.pets_16px) // Create a simple white icon
            .setContentTitle("💊 ${medicineName}")
            .setContentText(buildContentText(petName, dose, notes))
            .setStyle(NotificationCompat.BigTextStyle().bigText(buildContentText(petName, dose, notes)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(
                R.drawable.pets_16px,
                "Mark as done",
                buildDoneActionPendingIntent(context, medicineId)
            )

        notificationManager.notify(medicineId.hashCode(), builder.build())
    }

    private fun buildContentText(
        petName: String?,
        dose: String,
        notes: String?
    ): String {
        val parts = mutableListOf<String>()
        petName?.let { if (it.isNotEmpty()) parts.add(it) }
        if (dose.isNotEmpty()) parts.add(dose)
        notes?.let { if (it.isNotEmpty()) parts.add(notes) }
        return if (parts.isEmpty()) "Time to give the medicine" else parts.joinToString(" • ")
    }

    private fun buildDoneActionPendingIntent(context: Context, medicineId: String): PendingIntent {
        // This should update Firestore/Room and dismiss the notification
        val intent = Intent(context, ReminderDoneActionReceiver::class.java).apply {
            putExtra("medicine_id", medicineId)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE


        return PendingIntent.getBroadcast(
            context,
            medicineId.hashCode(),
            intent,
            flags,
        )
    }

    private fun ensureChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for medicine and vaccines"
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

