package nondas.pap.petpal.reminders

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderDoneActionReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getStringExtra("medicine_id") ?: return

        // 1. Dismiss the notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(medicineId.hashCode())

        // 2. Mark medicine as done
        // Since you use Firestore, you can update it here:
        // FirebaseFirestore.getInstance()
        //     .collection("medicines")
        //     .document(medicineId)
        //     .update("done", true)
        //     .addOnCompleteListener {
        //         if (it.isSuccessful) {
        //             Log.d("MedicineDoneAction", "Medicine marked as done")
        //         } else {
        //             Log.err(e, "Failed to update medicine")
        //         }
        //     }

        // 3. If repeating, schedule the next occurrence
        // (This is where you'd call ReminderScheduler.scheduleMedicineReminder with the next date)
    }
}
