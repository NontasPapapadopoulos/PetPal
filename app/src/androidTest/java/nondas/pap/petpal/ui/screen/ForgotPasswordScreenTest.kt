package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import nondas.pap.petpal.presentation.ForgotPasswordViewmodel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.screen.ForgotPasswordScreenConstants.Companion.EMAIL_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ForgotPasswordScreenConstants.Companion.SEND_RESET_LINK_BUTTON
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
class ForgotPasswordScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: ForgotPasswordViewmodel

    private val messageFlow = eventFlow<String>()

    private var navigatedToLogin = false

    @Before
    fun setUp() {
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenSendButton_isClicked_onSendResetLinkIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(EMAIL_TEXT_FIELD).performTextInput("john@example.com")
        composeTestRule.onNodeWithTag(SEND_RESET_LINK_BUTTON).performClick()

        verify(viewModel).onSendResetLink("john@example.com")
    }

    @Test
    fun whenEmailIsEmpty_sendButtonIsDisabled() {
        setScreen()

        composeTestRule.onNodeWithTag(SEND_RESET_LINK_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenBackButton_isClicked_navigatesToLogin() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedToLogin)
    }

    @Test
    fun whenMessageIsReceived_snackbarIsShown() {
        setScreen()

        messageFlow.tryEmit("Message")

        composeTestRule.onNodeWithText("Message").assertIsDisplayed()
    }

    private fun setScreen() {
        composeTestRule.setContent {
            PetPalTheme {
                ForgotPasswordScreen(
                    navigateToLoginScreen = { navigatedToLogin = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
