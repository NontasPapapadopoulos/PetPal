package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getUser: GetUser

    @Mock
    private lateinit var getSettings: GetSettings

    @Mock
    private lateinit var updateSettings: UpdateSettings

    @Mock
    private lateinit var signOut: SignOut

    @Mock
    private lateinit var deleteAccount: DeleteAccount

    @Mock
    private lateinit var isGoogleUser: IsGoogleUser

    private lateinit var viewModel: SettingsViewModel

    private val user = User(fullName = "John Doe", email = "john@example.com")

    private val settings = Settings(darkThemeEnabled = true, reminderTime = "18:00")

    private val credential = ReAuthCredential.Password("password")

    private val loadedState = SettingsState(settings, user, isLoading = false, isGoogleUser = true)

    private fun initViewModel() {
        viewModel = SettingsViewModel(
            getUser,
            getSettings,
            updateSettings,
            signOut,
            deleteAccount,
            isGoogleUser
        )
    }

    @Before
    fun setUp() {
        runTest {
            whenever(isGoogleUser.execute(Unit)).thenReturn(Result.success(true))
        }
        whenever(getUser.execute()).thenReturn(flowOf(Result.success(user)))
        whenever(getSettings.execute()).thenReturn(flowOf(Result.success(settings)))
    }

    @Test
    fun onFlowStart_getSettings_and_user() = runTest {
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(SettingsState(), loadedState), states)
    }

    @Test
    fun onSettingsChanged_updatesState() = runTest {
        val settingsFlow = MutableStateFlow(Result.success(settings))
        whenever(getSettings.execute()).thenReturn(settingsFlow)
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()
        settingsFlow.value = Result.success(Settings.DEFAULT)
        advanceUntilIdle()

        assertEquals(
            listOf(SettingsState(), loadedState, loadedState.copy(settings = Settings.DEFAULT)),
            states
        )
    }

    @Test
    fun onGetUserFailure_keepsInitialState() = runTest {
        whenever(getUser.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(SettingsState()), states)
    }

    @Test
    fun onGetSettingsFailure_keepsInitialState() = runTest {
        whenever(getSettings.execute()).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(SettingsState()), states)
    }

    @Test
    fun onToggleDarkTheme_updatesSettings() = runTest {
        whenever(updateSettings.execute(UpdateSettings.Params(settings.copy(darkThemeEnabled = false))))
            .thenReturn(Result.success(Unit))
        initViewModel()

        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onToggleDarkTheme(false)
        advanceUntilIdle()

        verify(updateSettings).execute(UpdateSettings.Params(settings.copy(darkThemeEnabled = false)))
    }

    @Test
    fun onTogglePushNotifications_updatesSettings() = runTest {
        whenever(updateSettings.execute(UpdateSettings.Params(settings.copy(pushNotificationsEnabled = false))))
            .thenReturn(Result.success(Unit))
        initViewModel()

        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onTogglePushNotifications(false)
        advanceUntilIdle()

        verify(updateSettings).execute(UpdateSettings.Params(settings.copy(pushNotificationsEnabled = false)))
    }

    @Test
    fun onSetReminderDay_updatesSettings() = runTest {
        whenever(updateSettings.execute(UpdateSettings.Params(settings.copy(reminderDay = ReminderDay.SAME_DAY))))
            .thenReturn(Result.success(Unit))
        initViewModel()

        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onSetReminderDay(ReminderDay.SAME_DAY)
        advanceUntilIdle()

        verify(updateSettings).execute(UpdateSettings.Params(settings.copy(reminderDay = ReminderDay.SAME_DAY)))
    }

    @Test
    fun onSetReminderTime_updatesSettings() = runTest {
        whenever(updateSettings.execute(UpdateSettings.Params(settings.copy(reminderTime = "7:30"))))
            .thenReturn(Result.success(Unit))
        initViewModel()

        collectStates(viewModel.state)
        advanceUntilIdle()
        viewModel.onSetReminderTime("7:30")
        advanceUntilIdle()

        verify(updateSettings).execute(UpdateSettings.Params(settings.copy(reminderTime = "7:30")))
    }

    @Test
    fun onDeleteAccount_success_navigates() = runTest {
        whenever(deleteAccount.execute(DeleteAccount.Params(credential)))
            .thenReturn(Result.success(Unit))
        initViewModel()

        val states = collectStates(viewModel.state)
        val navigation = collectStates(viewModel.navigationFlow)
        advanceUntilIdle()
        viewModel.onDeleteAccount(credential)
        advanceUntilIdle()

        assertEquals(
            listOf(SettingsState(), loadedState, loadedState.copy(isLoading = true)),
            states
        )
        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onDeleteAccount_failure_showsErrorAndStopsLoading() = runTest {
        whenever(deleteAccount.execute(DeleteAccount.Params(credential))).doSuspendableAnswer {
            delay(1)
            Result.failure(Exception("Failed"))
        }
        initViewModel()

        val states = collectStates(viewModel.state)
        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        advanceUntilIdle()
        viewModel.onDeleteAccount(credential)
        advanceUntilIdle()

        assertEquals(
            listOf(SettingsState(), loadedState, loadedState.copy(isLoading = true), loadedState),
            states
        )
        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onSignOut_success_navigates() = runTest {
        whenever(signOut.execute(Unit)).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onSignOut()
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onSignOut_failure_doesNotNavigate() = runTest {
        whenever(signOut.execute(Unit)).thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onSignOut()
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }
}
