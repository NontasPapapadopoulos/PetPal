package nondas.pap.petpal

import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.domain.reminder.ReminderTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTimeTest {

    private val zone = ZoneId.of("Europe/Athens")

    @Test
    fun `same day fires on the medicine date at the reminder time`() {
        val settings = Settings(reminderTime = "9:00", reminderDay = ReminderDay.SAME_DAY)

        assertEquals(
            ZonedDateTime.of(2027, 1, 10, 9, 0, 0, 0, zone),
            ReminderTime.triggerAt("10/01/2027", settings, zone)
        )
    }

    @Test
    fun `one day before fires the previous day`() {
        val settings = Settings(reminderTime = "18:00", reminderDay = ReminderDay.ONE_DAY_BEFORE)

        assertEquals(
            ZonedDateTime.of(2027, 1, 9, 18, 0, 0, 0, zone),
            ReminderTime.triggerAt("10/01/2027", settings, zone)
        )
    }

    @Test
    fun `two days before crosses month boundaries`() {
        val settings = Settings(reminderTime = "0:00", reminderDay = ReminderDay.TWO_DAYS_BEFORE)

        assertEquals(
            ZonedDateTime.of(2027, 2, 27, 0, 0, 0, 0, zone),
            ReminderTime.triggerAt("01/03/2027", settings, zone)
        )
    }

    @Test
    fun `invalid time falls back to 9 00`() {
        val settings = Settings(reminderTime = "", reminderDay = ReminderDay.SAME_DAY)

        assertEquals(
            ZonedDateTime.of(2027, 1, 10, 9, 0, 0, 0, zone),
            ReminderTime.triggerAt("10/01/2027", settings, zone)
        )
    }

    @Test
    fun `missing or invalid date gives no trigger`() {
        assertNull(ReminderTime.triggerAt("", Settings(), zone))
        assertNull(ReminderTime.triggerAt("2027-01-10", Settings(), zone))
    }
}
