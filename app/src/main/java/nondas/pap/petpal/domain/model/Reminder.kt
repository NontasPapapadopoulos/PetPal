package nondas.pap.petpal.domain.model

import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.ReminderDay

data class Reminder(
    val medicineId: String,
    val petId: String,
    val petName: String,
    val medicineName: String,
    val medicineType: MedicineType,
    val reminderDay: ReminderDay,
    val triggerAtMillis: Long
)
