# Medicine reminders

Every change to a medicine, pet or setting goes through a use case, which calls
`ReminderManager`. The manager computes the trigger time and hands a plain `Reminder`
to the `ReminderScheduler` interface. `AlarmReminderScheduler` and three broadcast
receivers do the Android work.

## Class diagram

```mermaid
classDiagram
    direction TB

    namespace presentation {
        class HomeViewModel {
            init() RescheduleReminders
        }
        class SettingsViewModel
        class MedicineViewModel
        class PetDetailsViewModel
    }

    namespace domain {
        class UseCases {
            <<SuspendUseCase>>
            AddMedicine : schedule(saved)
            UpdateMedicine : schedule(medicine)
            DeleteMedicine : cancel(id)
            SetMedicineDone : cancel(id) + setDone
            DeletePet : cancelForPet(petId)
            UpdatePet : scheduleForPet(pet)
            UpdateSettings : rescheduleAll(settings)
            SignOut / DeleteAccount : cancelAll()
            RescheduleReminders : rescheduleAll()
        }
        class ReminderManager {
            <<Singleton>>
            -scheduler: ReminderScheduler
            +schedule(medicine)
            +scheduleForPet(pet)
            +cancel(medicineId)
            +cancelForPet(petId)
            +rescheduleAll(settings?)
            +cancelAll()
        }
        class ReminderScheduler {
            <<interface>>
            +schedule(reminder)
            +cancel(medicineId, dismissNotification)
            +cancelAll(dismissNotifications)
        }
        class ReminderTime {
            <<object>>
            +triggerAt(date, settings) ZonedDateTime?
        }
        class Reminder {
            <<data class>>
            medicineId: String
            petId: String
            petName: String
            medicineName: String
            medicineType: MedicineType
            reminderDay: ReminderDay
            triggerAtMillis: Long
        }
        class MedicineRepository {
            <<interface>>
            +add(medicine) Medicine
            +setDone(petId, medicineId, done)
            +getAll(petId)
        }
        class PetRepository {
            <<interface>>
            +get(id)
            +getAll()
        }
        class SettingsRepository {
            <<interface>>
            +get()
        }
    }

    namespace reminders {
        class AlarmReminderScheduler {
            <<Singleton>>
            -alarmManager
            -prefs: scheduled_medicine_ids
            +schedule(reminder)
            +cancel(medicineId, dismiss)
            +cancelAll(dismiss)
            +untrack(context, id)$
        }
        class ReminderReceiver {
            <<BroadcastReceiver>>
            +onReceive() untrack + show
            +intent(context, medicineId)$
        }
        class ReminderNotifications {
            <<object>>
            +createChannel(context)
            +show(context, reminder)
            +notificationId(medicineId)
        }
        class ReminderActionReceiver {
            <<BroadcastReceiver>>
            ACTION_OK
            ACTION_DONE
            +onReceive()
            +pendingIntent(context, action, reminder)$
        }
        class BootCompletedReceiver {
            <<BroadcastReceiver>>
            +onReceive()
        }
        class ReminderEntryPoint {
            <<Hilt EntryPoint>>
            +setMedicineDone() SetMedicineDone
            +rescheduleReminders() RescheduleReminders
        }
        class ReminderExtras {
            <<object>>
            +toBundle(reminder) Bundle
            +fromIntent(intent) Reminder?
        }
    }

    HomeViewModel --> UseCases : execute
    SettingsViewModel --> UseCases : execute
    MedicineViewModel --> UseCases : execute
    PetDetailsViewModel --> UseCases : execute

    UseCases --> ReminderManager : calls
    UseCases --> MedicineRepository : save / delete
    ReminderManager --> ReminderScheduler : uses
    ReminderManager --> ReminderTime : trigger time
    ReminderManager ..> Reminder : creates
    ReminderManager --> MedicineRepository : reads
    ReminderManager --> PetRepository : reads
    ReminderManager --> SettingsRepository : reads

    AlarmReminderScheduler ..|> ReminderScheduler : implements
    AlarmReminderScheduler --> ReminderReceiver : sets alarm
    AlarmReminderScheduler --> ReminderExtras : packs
    ReminderReceiver --> ReminderNotifications : show()
    ReminderNotifications --> ReminderActionReceiver : OK / Done
    ReminderActionReceiver --> ReminderEntryPoint : SetMedicineDone
    BootCompletedReceiver --> ReminderEntryPoint : RescheduleReminders
    ReminderEntryPoint ..> UseCases : Hilt provides
```

`ReminderScheduler` is the boundary between domain and Android; it is bound to
`AlarmReminderScheduler` in `di/ReminderModule`. Receivers are created by Android, not
Hilt, so they get their use cases through `ReminderEntryPoint`.

## Trigger time

`ReminderTime.triggerAt` = medicine date − `reminderDay` days, at `reminderTime`.
For a medicine dated Sun 10 Jan with reminder time 9:00:

| Reminder day      | Fires             | Notification text              |
|-------------------|-------------------|--------------------------------|
| `SAME_DAY`        | Sun 10 Jan, 09:00 | Max's Vaccine is today         |
| `ONE_DAY_BEFORE`  | Sat 9 Jan, 09:00  | Max's Vaccine is tomorrow      |
| `TWO_DAYS_BEFORE` | Fri 8 Jan, 09:00  | Max's Vaccine is in two days   |

No alarm is set when the trigger time is in the past or the medicine is done.

## Sequence: changing reminder day or time

```mermaid
sequenceDiagram
    participant VM as SettingsViewModel
    participant US as UpdateSettings
    participant SR as SettingsRepository
    participant RM as ReminderManager
    participant RP as Pet / Medicine repo
    participant RT as ReminderTime
    participant AS as AlarmReminderScheduler
    participant AM as AlarmManager

    VM->>US: execute(settings with new day / time)
    US->>SR: update(settings)
    US->>RM: rescheduleAll(settings)
    RM->>AS: cancelAll(dismissNotifications = false)
    AS->>AM: cancel(alarm) per tracked id
    opt pushNotificationsEnabled
        RM->>RP: pets.getAll(), medicines.getAll(petId)
        RP-->>RM: List<Medicine>
        loop each medicine of each pet
            RM->>RT: triggerAt(medicine.date, settings)
            RT-->>RM: date − daysBefore at reminderTime
            alt trigger in future and not done
                RM->>AS: schedule(Reminder)
                AS->>AM: setExactAndAllowWhileIdle(trigger)
            else past, done or no date
                RM->>AS: cancel(id, dismiss = done)
            end
        end
    end
```

Notifications already on screen are kept. The same flow runs from
`RescheduleReminders` after a reboot and when Home opens.

## Sequence: alarm fires, user taps Done or OK

```mermaid
sequenceDiagram
    participant AM as AlarmManager
    participant RR as ReminderReceiver
    participant RN as ReminderNotifications
    participant NS as Notification (system)
    participant AR as ReminderActionReceiver
    participant SD as SetMedicineDone
    participant RM as ReminderManager
    participant MR as MedicineRepository

    AM->>RR: onReceive(Reminder extras)
    RR->>RR: untrack(medicineId)
    RR->>RN: show(context, reminder)
    RN->>NS: notify("Max's Vaccine is tomorrow")

    alt user taps Done
        NS->>AR: ACTION_DONE (medicineId, petId)
        AR->>AR: cancel notification
        AR->>SD: execute(petId, medicineId) inside goAsync
        SD->>RM: cancel(medicineId)
        SD->>MR: setDone(petId, medicineId, true)
    else user taps OK
        NS->>AR: ACTION_OK
        AR->>AR: cancel notification, nothing else
    end
```

`SetMedicineDone` runs in `goAsync()` with an 8-second limit; if Firestore can't reach
the server in time, the write stays queued locally and syncs later.

## What keeps the alarms in sync

| Event                             | ReminderManager call      | Effect                                     |
|-----------------------------------|---------------------------|--------------------------------------------|
| Medicine added or edited          | `schedule(medicine)`      | rescheduled for the new date               |
| Medicine done or deleted          | `cancel(id)`              | alarm and visible notification removed     |
| Pet deleted                       | `cancelForPet(petId)`     | read before the medicines are deleted      |
| Pet renamed                       | `scheduleForPet(pet)`     | the name is in the notification text       |
| Reminder day, time or push switch | `rescheduleAll(settings)` | every pending alarm rebuilt                |
| Sign out, account deleted         | `cancelAll()`             | uses the tracked ids in SharedPreferences  |
| Reboot, Home opened               | `rescheduleAll()`         | rebuilt from Firestore                     |


https://claude.ai/artifact/6GvjGPkjo8ojMbaYJAnF7Z?sk=Ef3PPYDXhMsk8Z61vPoVbw