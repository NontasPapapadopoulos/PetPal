package nondas.pap.petpal

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import nondas.pap.petpal.reminders.ReminderNotifications


@HiltAndroidApp
class PetPalApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        ReminderNotifications.createChannel(this)
    }
}
