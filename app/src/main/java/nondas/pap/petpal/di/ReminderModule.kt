package nondas.pap.petpal.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import nondas.pap.petpal.domain.reminder.ReminderScheduler
import nondas.pap.petpal.reminders.AlarmReminderScheduler

@Module
@InstallIn(SingletonComponent::class)
abstract class ReminderModule {

    @Binds
    abstract fun bindReminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler
}
