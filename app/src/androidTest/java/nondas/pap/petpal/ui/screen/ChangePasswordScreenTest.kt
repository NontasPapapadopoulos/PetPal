package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.presentation.ChangePasswordState
import nondas.pap.petpal.presentation.ChangePasswordViewmodel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.LOADING_BOX
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.CONFIRM_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.CURRENT_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.NEW_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.UPDATE_PASSWORD_BUTTON
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class ChangePasswordScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: ChangePasswordViewmodel

    private val navigationFlow = eventFlow<Unit>()

    private val messageFlow = eventFlow<String>()

    private var navigatedBack = false

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenUpdateButton_isClicked_onPasswordChangedIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(CURRENT_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")
        composeTestRule.onNodeWithTag(NEW_PASSWORD_TEXT_FIELD).performTextInput("newPassword1")
        composeTestRule.onNodeWithTag(CONFIRM_PASSWORD_TEXT_FIELD).performTextInput("newPassword1")
        composeTestRule.onNodeWithTag(UPDATE_PASSWORD_BUTTON).performClick()

        verify(viewModel).onPasswordChanged("oldPassword1", "newPassword1", "newPassword1")
    }

    @Test
    fun whenPasswordIsTooShort_updateButtonIsDisabled() {
        setScreen()

        composeTestRule.onNodeWithTag(CURRENT_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")
        composeTestRule.onNodeWithTag(NEW_PASSWORD_TEXT_FIELD).performTextInput("short1")
        composeTestRule.onNodeWithTag(CONFIRM_PASSWORD_TEXT_FIELD).performTextInput("newPassword1")

        composeTestRule.onNodeWithTag(UPDATE_PASSWORD_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenPasswordHasNoNumber_updateButtonIsDisabled() {
        setScreen()

        composeTestRule.onNodeWithTag(CURRENT_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")
        composeTestRule.onNodeWithTag(NEW_PASSWORD_TEXT_FIELD).performTextInput("newPassword")
        composeTestRule.onNodeWithTag(CONFIRM_PASSWORD_TEXT_FIELD).performTextInput("newPassword")

        composeTestRule.onNodeWithTag(UPDATE_PASSWORD_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenPasswordIsSameAsCurrent_updateButtonIsDisabled() {
        setScreen()

        composeTestRule.onNodeWithTag(CURRENT_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")
        composeTestRule.onNodeWithTag(NEW_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")
        composeTestRule.onNodeWithTag(CONFIRM_PASSWORD_TEXT_FIELD).performTextInput("oldPassword1")

        composeTestRule.onNodeWithTag(UPDATE_PASSWORD_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenBackButton_isClicked_navigatesBack() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenPasswordIsChanged_navigatesBack() {
        setScreen()

        navigationFlow.tryEmit(Unit)
        composeTestRule.waitForIdle()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenMessageIsReceived_snackbarIsShown() {
        setScreen()

        messageFlow.tryEmit("Message")

        composeTestRule.onNodeWithText("Message").assertIsDisplayed()
    }

    @Test
    fun whenStateIsLoading_loadingIsShown() {
        setScreen(ChangePasswordState(isLoading = true))

        composeTestRule.onNodeWithTag(LOADING_BOX).assertIsDisplayed()
    }

    private fun setScreen(state: ChangePasswordState = ChangePasswordState()) {
        whenever(viewModel.uiState).thenReturn(MutableStateFlow(state))

        composeTestRule.setContent {
            PetPalTheme {
                ChangePasswordScreen(
                    navigateBack = { navigatedBack = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
