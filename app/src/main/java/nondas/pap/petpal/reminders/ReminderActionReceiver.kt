package nondas.pap.petpal.reminders

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import nondas.pap.petpal.domain.interactor.medicine.SetMedicineDone
import nondas.pap.petpal.domain.model.Reminder

/** Handles the OK and Done buttons of a reminder notification. */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getStringExtra(ReminderExtras.MEDICINE_ID) ?: return
        val petId = intent.getStringExtra(ReminderExtras.PET_ID) ?: return

        NotificationManagerCompat.from(context)
            .cancel(ReminderNotifications.notificationId(medicineId))

        if (intent.action != ACTION_DONE) return

        val setMedicineDone = context.reminderEntryPoint().setMedicineDone()
        launchAsync {
            setMedicineDone.execute(SetMedicineDone.Params(petId, medicineId))
                .onFailure { Log.e(TAG, "Could not mark medicine $medicineId as done", it) }
        }
    }

    companion object {
        private const val TAG = "ReminderActionReceiver"
        const val ACTION_OK = "nondas.pap.petpal.reminders.ACTION_OK"
        const val ACTION_DONE = "nondas.pap.petpal.reminders.ACTION_DONE"

        fun pendingIntent(context: Context, action: String, reminder: Reminder): PendingIntent {
            val intent = Intent(context, ReminderActionReceiver::class.java)
                .setAction(action)
                .setData("petpal://reminder/${reminder.medicineId}".toUri())
                .putExtra(ReminderExtras.MEDICINE_ID, reminder.medicineId)
                .putExtra(ReminderExtras.PET_ID, reminder.petId)
            return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
