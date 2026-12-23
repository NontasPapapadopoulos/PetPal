package nondas.pap.petpal.reminders

import android.content.Intent
import android.os.Bundle
import androidx.core.os.bundleOf
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.domain.model.Reminder

internal object ReminderExtras {
    const val MEDICINE_ID = "medicine_id"
    const val PET_ID = "pet_id"
    private const val PET_NAME = "pet_name"
    private const val MEDICINE_NAME = "medicine_name"
    private const val MEDICINE_TYPE = "medicine_type"
    private const val REMINDER_DAY = "reminder_day"
    private const val TRIGGER_AT = "trigger_at"

    fun toBundle(reminder: Reminder): Bundle = bundleOf(
        MEDICINE_ID to reminder.medicineId,
        PET_ID to reminder.petId,
        PET_NAME to reminder.petName,
        MEDICINE_NAME to reminder.medicineName,
        MEDICINE_TYPE to reminder.medicineType.name,
        REMINDER_DAY to reminder.reminderDay.name,
        TRIGGER_AT to reminder.triggerAtMillis
    )

    fun fromIntent(intent: Intent): Reminder? {
        val medicineId = intent.getStringExtra(MEDICINE_ID) ?: return null
        val petId = intent.getStringExtra(PET_ID) ?: return null
        return Reminder(
            medicineId = medicineId,
            petId = petId,
            petName = intent.getStringExtra(PET_NAME).orEmpty(),
            medicineName = intent.getStringExtra(MEDICINE_NAME).orEmpty(),
            medicineType = enumOrDefault(intent.getStringExtra(MEDICINE_TYPE), MedicineType.Other),
            reminderDay = enumOrDefault(intent.getStringExtra(REMINDER_DAY), ReminderDay.SAME_DAY),
            triggerAtMillis = intent.getLongExtra(TRIGGER_AT, 0L)
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default
}
