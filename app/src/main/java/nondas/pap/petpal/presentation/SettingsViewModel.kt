package nondas.pap.petpal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.interactor.executeAsFlow
import nondas.pap.petpal.domain.interactor.settings.GetSettings
import nondas.pap.petpal.domain.interactor.settings.UpdateSettings
import nondas.pap.petpal.domain.interactor.user.DeleteAccount
import nondas.pap.petpal.domain.interactor.user.GetUser
import nondas.pap.petpal.domain.interactor.user.IsGoogleUser
import nondas.pap.petpal.domain.interactor.user.SignOut
import nondas.pap.petpal.domain.model.ReAuthCredential
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.domain.model.enums.ReminderDay
import javax.inject.Inject
import kotlin.fold

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getUser: GetUser,
    private val getSettings: GetSettings,
    private val updateSettings: UpdateSettings,
    private val signOut: SignOut,
    private val deleteAccount: DeleteAccount,
    private val isGoogleUser: IsGoogleUser
): ViewModel()  {

    private val _navigationFlow = MutableSharedFlow<Unit>()
    val navigationFlow: SharedFlow<Unit> = _navigationFlow.asSharedFlow()

    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow: SharedFlow<String> = _messageFlow.asSharedFlow()

    private val userFlow = getUser.execute()
        .map { it.getOrThrow() }
        .catch {}

    private val settingsFlow = getSettings.execute()
        .map { it.getOrThrow() }
        .catch {}

    private val isGoogleUserFlow = isGoogleUser.executeAsFlow()
        .map { it.getOrThrow() }
        .catch {}

    private val isLoadingFlow = MutableStateFlow(false)

    val state: StateFlow<SettingsState> = combine(
        settingsFlow,
        userFlow,
        isLoadingFlow,
        isGoogleUserFlow
    ) { settings, user, isLoading, isGoogleUser->
            SettingsState(
                settings,
                user,
                isLoading,
                isGoogleUser
            )
        }.stateIn(
            scope = viewModelScope,
            initialValue = SettingsState(),
            started = SharingStarted.WhileSubscribed()
        )


    fun onToggleDarkTheme(enabled: Boolean) {
        val updatedSettings = state.value.settings.copy(darkThemeEnabled = enabled)
        updateSettings(updatedSettings)
    }

    fun onTogglePushNotifications(enabled: Boolean) {
        val updatedSettings = state.value.settings.copy(pushNotificationsEnabled = enabled)
        updateSettings(updatedSettings)
    }

    fun onSetReminderDay(remindDay: ReminderDay) {
        val updatedSettings = state.value.settings.copy(reminderDay = remindDay)
        updateSettings(updatedSettings)
    }

    fun onSetReminderTime(reminderTime: String) {
        val updatedSettings = state.value.settings.copy(reminderTime = reminderTime)
        updateSettings(updatedSettings)
    }

    private fun updateSettings(updatedSettings: Settings) {
        viewModelScope.launch {
            updateSettings.execute(UpdateSettings.Params(updatedSettings))
                .fold(
                    onSuccess = {},
                    onFailure = {}
                )
        }
    }

    fun onDeleteAccount(reAuthCredential: ReAuthCredential) {
        viewModelScope.launch {
            isLoadingFlow.emit(true)
            deleteAccount.execute(DeleteAccount.Params(reAuthCredential))
                .fold(
                    onSuccess = {
                        _navigationFlow.emit(Unit)
                    },
                    onFailure = {
                        _messageFlow.emit(it.message ?: "Something went wrong")
                        isLoadingFlow.value = false
                    }
                )
        }
    }



    fun onSignOut() {
        viewModelScope.launch {
            signOut.execute(Unit)
                .fold(
                    onSuccess = {
                        _navigationFlow.emit(Unit)
                    },
                    onFailure = {}
                )
        }
    }
}

data class SettingsState(
    val settings: Settings = Settings.DEFAULT,
    val user: User = User("", ""),
    val isLoading: Boolean = false,
    val isGoogleUser: Boolean = false,
)