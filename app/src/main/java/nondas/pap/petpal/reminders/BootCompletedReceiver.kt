package nondas.pap.petpal.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import nondas.pap.petpal.domain.interactor.execute

/** Alarms don't survive a reboot, so schedule every reminder again. */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val rescheduleReminders = context.reminderEntryPoint().rescheduleReminders()
        launchAsync { rescheduleReminders.execute() }
    }
}