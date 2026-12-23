package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.domain.model.ReAuthCredential
import nondas.pap.petpal.domain.model.Settings
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.presentation.SettingsState
import nondas.pap.petpal.presentation.SettingsViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CANCEL_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CONFIRM_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.HOME_TAB
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.LOADING_BOX
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.CHANGE_PASSWORD_ITEM
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.DARK_THEME_SWITCH
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.DELETE_ACCOUNT_BUTTON
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.PASSWORD_DIALOG
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.PUSH_NOTIFICATIONS_SWITCH
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_DAY_DIALOG
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_DAY_DROPDOWN
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_DAY_ITEM
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_DAY_OPTION
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_TIME_DIALOG
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_TIME_DROPDOWN
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_TIME_ITEM
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.REMINDER_TIME_OPTION
import nondas.pap.petpal.ui.screen.SettingsScreenConstants.Companion.SIGN_OUT_ITEM
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: SettingsViewModel

    private val navigationFlow = eventFlow<Unit>()

    private val messageFlow = eventFlow<String>()

    private var navigatedToHome = false

    private var navigatedToLogin = false

    private var navigatedToChangePassword = false

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenStateIsLoaded_settingsAreShown() {
        setScreen(
            SettingsState(
                settings = Settings(
                    pushNotificationsEnabled = false,
                    darkThemeEnabled = true,
                    reminderTime = "18:00",
                    reminderDay = ReminderDay.SAME_DAY
                ),
                user = User("John Doe", "john@example.com")
            )
        )

        composeTestRule.onNodeWithText("John Doe").assertIsDisplayed()
        composeTestRule.onNodeWithText("john@example.com").assertIsDisplayed()
        composeTestRule.onNodeWithText("18:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Same day").assertIsDisplayed()
        composeTestRule.onNodeWithTag(PUSH_NOTIFICATIONS_SWITCH).assertIsOff()
        composeTestRule.onNodeWithTag(DARK_THEME_SWITCH).assertIsOn()
    }

    @Test
    fun whenPushNotificationsSwitch_isClicked_onTogglePushNotificationsIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(PUSH_NOTIFICATIONS_SWITCH).performClick()

        verify(viewModel).onTogglePushNotifications(false)
    }

    @Test
    fun whenDarkThemeSwitch_isClicked_onToggleDarkThemeIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(DARK_THEME_SWITCH).performScrollTo().performClick()

        verify(viewModel).onToggleDarkTheme(true)
    }

    @Test
    fun whenDefaultReminder_isClicked_reminderDayDialogIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(REMINDER_DAY_DIALOG).assertDoesNotExist()

        composeTestRule.onNodeWithTag(REMINDER_DAY_ITEM).performClick()

        composeTestRule.onNodeWithTag(REMINDER_DAY_DIALOG).assertIsDisplayed()
    }

    @Test
    fun whenReminderDay_isSelected_onSetReminderDayIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(REMINDER_DAY_ITEM).performClick()
        composeTestRule.onNodeWithTag(REMINDER_DAY_DROPDOWN).performClick()
        composeTestRule.onNodeWithTag(REMINDER_DAY_OPTION + ReminderDay.SAME_DAY.name).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CONFIRM_BUTTON).performClick()

        verify(viewModel).onSetReminderDay(ReminderDay.SAME_DAY)
        composeTestRule.onNodeWithTag(REMINDER_DAY_DIALOG).assertDoesNotExist()
    }

    @Test
    fun whenReminderDayDialog_isCancelled_reminderDayIsNotSet() {
        setScreen()

        composeTestRule.onNodeWithTag(REMINDER_DAY_ITEM).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CANCEL_BUTTON).performClick()

        composeTestRule.onNodeWithTag(REMINDER_DAY_DIALOG).assertDoesNotExist()
        verify(viewModel, never()).onSetReminderDay(any())
    }

    @Test
    fun whenReminderTime_isClicked_reminderTimeDialogIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(REMINDER_TIME_DIALOG).assertDoesNotExist()

        composeTestRule.onNodeWithTag(REMINDER_TIME_ITEM).performClick()

        composeTestRule.onNodeWithTag(REMINDER_TIME_DIALOG).assertIsDisplayed()
    }

    @Test
    fun whenReminderTime_isSelected_onSetReminderTimeIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(REMINDER_TIME_ITEM).performClick()
        composeTestRule.onNodeWithTag(REMINDER_TIME_DROPDOWN).performClick()
        composeTestRule.onNodeWithTag(REMINDER_TIME_OPTION + 18).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(DIALOG_CONFIRM_BUTTON).performClick()

        verify(viewModel).onSetReminderTime("18:00")
        composeTestRule.onNodeWithTag(REMINDER_TIME_DIALOG).assertDoesNotExist()
    }

    @Test
    fun whenReminderTimeDialog_isCancelled_reminderTimeIsNotSet() {
        setScreen()

        composeTestRule.onNodeWithTag(REMINDER_TIME_ITEM).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CANCEL_BUTTON).performClick()

        composeTestRule.onNodeWithTag(REMINDER_TIME_DIALOG).assertDoesNotExist()
        verify(viewModel, never()).onSetReminderTime(any())
    }

    @Test
    fun whenDeleteAccount_isClicked_passwordDialogIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(PASSWORD_DIALOG).assertDoesNotExist()

        composeTestRule.onNodeWithTag(DELETE_ACCOUNT_BUTTON).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(PASSWORD_DIALOG).assertIsDisplayed()
        verify(viewModel, never()).onDeleteAccount(any())
    }

    @Test
    fun whenPasswordDialog_isConfirmed_onDeleteAccountIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(DELETE_ACCOUNT_BUTTON).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(PASSWORD_TEXT_FIELD).performTextInput("mypassword")
        composeTestRule.onNodeWithTag(DIALOG_CONFIRM_BUTTON).performClick()

        verify(viewModel).onDeleteAccount(ReAuthCredential.Password("mypassword"))
        composeTestRule.onNodeWithTag(PASSWORD_DIALOG).assertDoesNotExist()
    }

    @Test
    fun whenPasswordDialog_isCancelled_accountIsNotDeleted() {
        setScreen()

        composeTestRule.onNodeWithTag(DELETE_ACCOUNT_BUTTON).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(DIALOG_CANCEL_BUTTON).performClick()

        composeTestRule.onNodeWithTag(PASSWORD_DIALOG).assertDoesNotExist()
        verify(viewModel, never()).onDeleteAccount(any())
    }

    @Test
    fun whenSignOut_isClicked_onSignOutIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(SIGN_OUT_ITEM).performScrollTo().performClick()

        verify(viewModel).onSignOut()
    }

    @Test
    fun whenChangePassword_isClicked_navigatesToChangePassword() {
        setScreen()

        composeTestRule.onNodeWithTag(CHANGE_PASSWORD_ITEM).performScrollTo().performClick()

        assertTrue(navigatedToChangePassword)
    }

    @Test
    fun whenUserIsGoogleUser_changePasswordIsNotShown() {
        setScreen(SettingsState(isGoogleUser = true))

        composeTestRule.onNodeWithTag(CHANGE_PASSWORD_ITEM).assertDoesNotExist()
    }

    @Test
    fun whenHome_isClicked_navigatesToHome() {
        setScreen()

        composeTestRule.onNodeWithTag(HOME_TAB).performClick()

        assertTrue(navigatedToHome)
    }

    @Test
    fun whenUserIsSignedOut_navigatesToLogin() {
        setScreen()

        navigationFlow.tryEmit(Unit)
        composeTestRule.waitForIdle()

        assertTrue(navigatedToLogin)
    }

    @Test
    fun whenMessageIsReceived_snackbarIsShown() {
        setScreen()

        messageFlow.tryEmit("Message")

        composeTestRule.onNodeWithText("Message").assertIsDisplayed()
    }

    @Test
    fun whenStateIsLoading_loadingIsShown() {
        setScreen(SettingsState(isLoading = true))

        composeTestRule.onNodeWithTag(LOADING_BOX).assertIsDisplayed()
    }

    private fun setScreen(state: SettingsState = SettingsState()) {
        whenever(viewModel.state).thenReturn(MutableStateFlow(state))

        composeTestRule.setContent {
            PetPalTheme {
                SettingsScreen(
                    navigateToHome = { navigatedToHome = true },
                    navigateToLogin = { navigatedToLogin = true },
                    navigateToChangePassword = { navigatedToChangePassword = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
