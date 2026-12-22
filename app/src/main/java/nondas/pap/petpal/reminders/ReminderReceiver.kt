package nondas.pap.petpal.reminders

import ReminderNotificationHelper.showMedicineReminderNotification
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getStringExtra("medicine_id") ?: return
        val medicineName = intent.getStringExtra("medicine_name") ?: "Medicine"
        val petName = intent.getStringExtra("pet_name")
        val medicineType = intent.getStringExtra("medicine_type")
        val dose = intent.getStringExtra("dose")
        val notes = intent.getStringExtra("notes")
        val repeat = intent.getStringExtra("repeat")

        showMedicineReminderNotification(
            context = context,
            medicineId = medicineId,
            medicineName = medicineName,
            petName = petName,
            dose = dose ?:"",
            notes = notes,
            repeat = repeat ?: ""
        )
    }

}
