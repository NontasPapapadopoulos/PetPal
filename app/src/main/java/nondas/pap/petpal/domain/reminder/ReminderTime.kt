package nondas.pap.petpal.domain.reminder

import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.model.enums.ReminderDay
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object ReminderTime {

    private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")
    private val DEFAULT_TIME: LocalTime = LocalTime.of(9, 0)

    /**
     * When the reminder for a medicine due on [medicineDate] (dd/MM/yyyy) should fire,
     * according to the [settings] reminder day and time. Null when the date can't be parsed.
     */
    fun triggerAt(
        medicineDate: String,
        settings: Settings,
        zone: ZoneId = ZoneId.systemDefault()
    ): ZonedDateTime? {
        val date = runCatching { LocalDate.parse(medicineDate, DATE_FORMAT) }.getOrNull()
            ?: return null
        val time = runCatching { LocalTime.parse(settings.reminderTime, TIME_FORMAT) }
            .getOrDefault(DEFAULT_TIME)

        return date
            .minusDays(settings.reminderDay.daysBefore)
            .atTime(time)
            .atZone(zone)
    }
}

val ReminderDay.daysBefore: Long
    get() = when (this) {
        ReminderDay.SAME_DAY -> 0
        ReminderDay.ONE_DAY_BEFORE -> 1
        ReminderDay.TWO_DAYS_BEFORE -> 2
    }
