package nondas.pap.petpal.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminder = ReminderExtras.fromIntent(intent) ?: return
        AlarmReminderScheduler.untrack(context, reminder.medicineId)
        ReminderNotifications.show(context, reminder)
    }

    companion object {
        /**
         * The alarm intent for a medicine. The data URI makes it unique per medicine, so the
         * same intent (without extras) finds the alarm again to replace or cancel it.
         */
        fun createIntent(context: Context, medicineId: String): Intent =
            Intent(context, ReminderReceiver::class.java)
                .setData("petpal://reminder/$medicineId".toUri())
    }
}
