package nondas.pap.petpal.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Fetch all future medicines from Firestore and reschedule them
            // Example:
            /*
            FirebaseFirestore.getInstance()
                .collection("medicines")
                .whereEqualTo("ownerId", currentUserId)
                .whereEqualTo("done", false)
                .whereGreaterThan("date", now.toDate())
                .get()
                .addOnSuccessListener { querySnapshot ->
                    for (doc in querySnapshot) {
                        val medicine = doc.toObject(Medicine::class.java)
                        if (medicine != null) {
                            ReminderScheduler.scheduleMedicineReminder(context, medicine)
                        }
                    }
                }
             */
        }
    }
}