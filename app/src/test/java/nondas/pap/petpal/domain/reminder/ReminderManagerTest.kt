package nondas.pap.petpal.domain.reminder

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.Reminder
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.domain.repository.MedicineRepository
import nondas.pap.petpal.domain.repository.PetRepository
import nondas.pap.petpal.domain.repository.SettingsRepository
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.mockStatic
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class ReminderManagerTest {

    private lateinit var reminderManager: ReminderManager

    @Mock
    private lateinit var scheduler: ReminderScheduler

    @Mock
    private lateinit var petRepository: PetRepository

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var settingsRepository: SettingsRepository

    private val settings = Settings(reminderTime = "18:30", reminderDay = ReminderDay.ONE_DAY_BEFORE)

    private val rex = Pet(id = "rexId", name = "Rex")

    private val luna = Pet(id = "lunaId", name = "Luna")

    private val medicine = Medicine(
        id = "medicineId",
        petId = "rexId",
        name = "Rabies",
        type = MedicineType.Vaccine,
        date = "10/01/2099"
    )

    private val reminder = Reminder(
        medicineId = "medicineId",
        petId = "rexId",
        petName = "Rex",
        medicineName = "Rabies",
        medicineType = MedicineType.Vaccine,
        reminderDay = ReminderDay.ONE_DAY_BEFORE,
        triggerAtMillis = ZonedDateTime.of(2099, 1, 9, 18, 30, 0, 0, ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    )

    @Before
    fun setUp() {
        reminderManager = ReminderManager(
            scheduler,
            petRepository,
            medicineRepository,
            settingsRepository
        )
    }

    @Test
    fun schedule_schedulesReminder() = runTest {
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(petRepository.get("rexId")).thenReturn(flowOf(rex))

        reminderManager.schedule(medicine)

        verify(scheduler).schedule(reminder)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun schedule_whenMedicineIdIsBlank_doesNothing() = runTest {
        reminderManager.schedule(medicine.copy(id = ""))

        verifyNoInteractions(scheduler, settingsRepository, petRepository)
    }

    @Test
    fun schedule_whenMedicineIsDone_cancelsReminder() = runTest {
        reminderManager.schedule(medicine.copy(done = true))

        verify(scheduler).cancel("medicineId", true)
        verifyNoMoreInteractions(scheduler)
        verifyNoInteractions(settingsRepository, petRepository)
    }

    @Test
    fun schedule_whenPushNotificationsAreDisabled_cancelsWithoutDismissing() = runTest {
        whenever(settingsRepository.get())
            .thenReturn(flowOf(settings.copy(pushNotificationsEnabled = false)))
        whenever(petRepository.get("rexId")).thenReturn(flowOf(rex))

        reminderManager.schedule(medicine)

        verify(scheduler).cancel("medicineId", false)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun schedule_whenTriggerTimeHasPassed_cancelsWithoutDismissing() = runTest {
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(petRepository.get("rexId")).thenReturn(flowOf(rex))

        reminderManager.schedule(medicine.copy(date = "10/01/2020"))

        verify(scheduler).cancel("medicineId", false)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun schedule_whenDateIsInvalid_cancelsWithoutDismissing() = runTest {
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(petRepository.get("rexId")).thenReturn(flowOf(rex))

        reminderManager.schedule(medicine.copy(date = ""))

        verify(scheduler).cancel("medicineId", false)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun schedule_whenPetLookupTimesOut_schedulesWithEmptyPetName() = runTest {
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(petRepository.get("rexId")).thenReturn(MutableSharedFlow())

        reminderManager.schedule(medicine)

        verify(scheduler).schedule(reminder.copy(petName = ""))
    }

    @Test
    fun schedule_whenRepositoryFails_doesNotPropagateException() = runTest {
        val exception = RuntimeException()
        whenever(settingsRepository.get()).thenThrow(exception)

        mockStatic(Log::class.java).use { log ->
            reminderManager.schedule(medicine)

            log.verify { Log.e("ReminderManager", "Reminder sync failed", exception) }
        }

        verifyNoInteractions(scheduler)
    }

    @Test
    fun schedule_whenCancelled_propagatesCancellation() = runTest {
        whenever(settingsRepository.get()).thenThrow(CancellationException())

        val result = runCatching { reminderManager.schedule(medicine) }

        assertTrue(result.exceptionOrNull() is CancellationException)
        verifyNoInteractions(scheduler)
    }

    @Test
    fun scheduleForPet_syncsEveryMedicineOfThePet() = runTest {
        val done = medicine.copy(id = "doneId", done = true)
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(medicineRepository.getAll("rexId")).thenReturn(flowOf(listOf(medicine, done)))

        reminderManager.scheduleForPet(rex.copy(name = "Max"))

        verify(scheduler).schedule(reminder.copy(petName = "Max"))
        verify(scheduler).cancel("doneId", true)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun cancel_cancelsReminder() {
        reminderManager.cancel("medicineId")

        verify(scheduler).cancel("medicineId", true)
    }

    @Test
    fun cancelForPet_cancelsEveryMedicineOfThePet() = runTest {
        whenever(medicineRepository.getAll("rexId"))
            .thenReturn(flowOf(listOf(Medicine(id = "1"), Medicine(id = "2"))))

        reminderManager.cancelForPet("rexId")

        verify(scheduler).cancel("1", true)
        verify(scheduler).cancel("2", true)
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun rescheduleAll_cancelsPendingAndSchedulesMedicinesOfAllPets() = runTest {
        val pill = medicine.copy(id = "pillId", petId = "lunaId", type = MedicineType.Pill)
        whenever(settingsRepository.get()).thenReturn(flowOf(settings))
        whenever(petRepository.getAll()).thenReturn(flowOf(listOf(rex, luna)))
        whenever(medicineRepository.getAll("rexId")).thenReturn(flowOf(listOf(medicine)))
        whenever(medicineRepository.getAll("lunaId")).thenReturn(flowOf(listOf(pill)))

        reminderManager.rescheduleAll()

        inOrder(scheduler) {
            verify(scheduler).cancelAll(false)
            verify(scheduler).schedule(reminder)
            verify(scheduler).schedule(
                reminder.copy(
                    medicineId = "pillId",
                    petId = "lunaId",
                    petName = "Luna",
                    medicineType = MedicineType.Pill
                )
            )
        }
        verifyNoMoreInteractions(scheduler)
    }

    @Test
    fun rescheduleAll_withSettings_usesGivenSettings() = runTest {
        whenever(petRepository.getAll()).thenReturn(flowOf(listOf(rex)))
        whenever(medicineRepository.getAll("rexId")).thenReturn(flowOf(listOf(medicine)))

        reminderManager.rescheduleAll(settings)

        verify(scheduler).schedule(reminder)
        verifyNoInteractions(settingsRepository)
    }

    @Test
    fun rescheduleAll_whenPushNotificationsAreDisabled_onlyCancelsPending() = runTest {
        reminderManager.rescheduleAll(settings.copy(pushNotificationsEnabled = false))

        verify(scheduler).cancelAll(false)
        verifyNoMoreInteractions(scheduler)
        verifyNoInteractions(petRepository, medicineRepository)
    }

    @Test
    fun cancelAll_cancelsEveryReminder() {
        reminderManager.cancelAll()

        verify(scheduler).cancelAll(true)
    }
}
