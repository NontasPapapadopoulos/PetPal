package nondas.pap.petpal.domain.model

import nondas.pap.petpal.domain.model.enums.ReminderDay

data class Settings(
    val pushNotificationsEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val reminderTime: String = "9:00",
    val reminderDay: ReminderDay = ReminderDay.ONE_DAY_BEFORE
) {
    companion object {
        val DEFAULT = Settings()
    }
}
