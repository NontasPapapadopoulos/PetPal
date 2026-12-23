package nondas.pap.petpal.domain.reminder

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.Reminder
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.repository.MedicineRepository
import nondas.pap.petpal.domain.repository.PetRepository
import nondas.pap.petpal.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/**
 * Keeps the scheduled reminders in sync with medicines and settings.
 *
 * Reminder failures never propagate: saving a medicine must not fail because
 * its reminder could not be scheduled.
 */
@Singleton
class ReminderManager @Inject constructor(
    private val scheduler: ReminderScheduler,
    private val petRepository: PetRepository,
    private val medicineRepository: MedicineRepository,
    private val settingsRepository: SettingsRepository
) {

    /** Schedules the reminder of [medicine], or cancels it if the medicine is done. */
    suspend fun schedule(medicine: Medicine) = safely {
        if (medicine.id.isBlank()) return@safely
        if (medicine.done) {
            scheduler.cancel(medicine.id)
            return@safely
        }
        val settings = settingsRepository.get().first()
        val petName = withTimeoutOrNull(LOOKUP_TIMEOUT_MS.milliseconds) {
            petRepository.get(medicine.petId).first().name
        }.orEmpty()
        schedule(medicine, petName, settings)
    }

    /** Reschedules the reminders of [pet]'s medicines, e.g. after the pet was renamed. */
    suspend fun scheduleForPet(pet: Pet) = safely {
        val settings = settingsRepository.get().first()
        medicineRepository.getAll(pet.id).first()
            .forEach { schedule(it, pet.name, settings) }
    }

    fun cancel(medicineId: String) = scheduler.cancel(medicineId)

    /** Cancels the reminders of every medicine of the pet. Call before deleting the pet. */
    suspend fun cancelForPet(petId: String) = safely {
        medicineRepository.getAll(petId).first()
            .forEach { scheduler.cancel(it.id) }
    }

    /**
     * Drops every pending reminder and schedules them again from the stored medicines.
     * Pass [settings] when they've just changed, so the new values are used.
     */
    suspend fun rescheduleAll(settings: Settings? = null) = safely {
        val currentSettings = settings ?: settingsRepository.get().first()
        // Pending alarms only: notifications already on screen stay.
        scheduler.cancelAll(dismissNotifications = false)
        if (!currentSettings.pushNotificationsEnabled) return@safely

        petRepository.getAll().first().forEach { pet ->
            medicineRepository.getAll(pet.id).first()
                .forEach { schedule(it, pet.name, currentSettings) }
        }
    }

    fun cancelAll() = scheduler.cancelAll()

    private fun schedule(medicine: Medicine, petName: String, settings: Settings) {
        val triggerAt = ReminderTime.triggerAt(medicine.date, settings)?.toInstant()?.toEpochMilli()

        if (!settings.pushNotificationsEnabled ||
            medicine.done ||
            triggerAt == null ||
            triggerAt <= System.currentTimeMillis()
        ) {
            // Leave a notification that's already showing; only drop the pending alarm.
            scheduler.cancel(medicine.id, dismissNotification = medicine.done)
            return
        }

        scheduler.schedule(
            Reminder(
                medicineId = medicine.id,
                petId = medicine.petId,
                petName = petName,
                medicineName = medicine.name,
                medicineType = medicine.type,
                reminderDay = settings.reminderDay,
                triggerAtMillis = triggerAt
            )
        )
    }

    private suspend fun safely(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Reminder sync failed", e)
        }
    }

    private companion object {
        const val TAG = "ReminderManager"
        const val LOOKUP_TIMEOUT_MS = 5_000L
    }
}
