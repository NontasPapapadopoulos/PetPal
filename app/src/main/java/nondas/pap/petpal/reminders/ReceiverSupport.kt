package nondas.pap.petpal.reminders

import android.content.BroadcastReceiver
import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import nondas.pap.petpal.domain.interactor.RescheduleReminders
import nondas.pap.petpal.domain.interactor.medicine.SetMedicineDone

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
    fun setMedicineDone(): SetMedicineDone
    fun rescheduleReminders(): RescheduleReminders
}

internal fun Context.reminderEntryPoint(): ReminderEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, ReminderEntryPoint::class.java)

/**
 * Runs [block] off the main thread while keeping the receiver alive. A broadcast may only run
 * for about 10 seconds; a Firestore write that can't reach the server in time stays queued
 * locally and syncs later.
 */
internal fun BroadcastReceiver.launchAsync(block: suspend () -> Unit) {
    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            withTimeoutOrNull(BROADCAST_TIMEOUT_MS) { block() }
        } finally {
            pendingResult.finish()
        }
    }
}

private const val BROADCAST_TIMEOUT_MS = 8_000L
