package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.presentation.LoginState
import nondas.pap.petpal.presentation.LoginViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.LOADING_BOX
import nondas.pap.petpal.ui.screen.LoginScreenConstants.Companion.CREATE_ACCOUNT_BUTTON
import nondas.pap.petpal.ui.screen.LoginScreenConstants.Companion.EMAIL_TEXT_FIELD
import nondas.pap.petpal.ui.screen.LoginScreenConstants.Companion.FORGOT_PASSWORD_BUTTON
import nondas.pap.petpal.ui.screen.LoginScreenConstants.Companion.LOGIN_BUTTON
import nondas.pap.petpal.ui.screen.LoginScreenConstants.Companion.PASSWORD_TEXT_FIELD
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
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()


    @Mock
    private lateinit var viewModel: LoginViewModel

    private val messageFlow = eventFlow<String>()

    private val navigationFlow = eventFlow<Unit>()

    private var navigatedToHome = false

    private var navigatedToForgotPassword = false

    private var navigatedToCreateAccount = false


    @Before
    fun setUp() {
        whenever(viewModel.messageFlow).thenReturn(messageFlow)

        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
    }


    @Test
    fun whenLoginButton_isClicked_onLoginIsExecuted() {
        setScreen()

        val email = "nondas@papa.gr"
        val password = "mypassword"
        composeTestRule.onNodeWithTag(EMAIL_TEXT_FIELD)
            .performTextInput(email)

        composeTestRule.onNodeWithTag(PASSWORD_TEXT_FIELD)
            .performTextInput(password)

        composeTestRule.onNodeWithTag(LOGIN_BUTTON)
            .performClick()


        verify(viewModel).onLogin(email, password)
    }

    @Test
    fun whenForgotPassword_isClicked_navigatesToForgotPassword() {
        setScreen()

        composeTestRule.onNodeWithTag(FORGOT_PASSWORD_BUTTON).performClick()

        assertTrue(navigatedToForgotPassword)
    }

    @Test
    fun whenCreateAccount_isClicked_navigatesToCreateAccount() {
        setScreen()

        composeTestRule.onNodeWithTag(CREATE_ACCOUNT_BUTTON).performClick()

        assertTrue(navigatedToCreateAccount)
    }

    @Test
    fun whenLoginSucceeds_navigatesToHome() {
        setScreen()

        navigationFlow.tryEmit(Unit)
        composeTestRule.waitForIdle()

        assertTrue(navigatedToHome)
    }

    @Test
    fun whenMessageIsReceived_snackbarIsShown() {
        setScreen()

        messageFlow.tryEmit("Message")

        composeTestRule.onNodeWithText("Message").assertIsDisplayed()
    }

    @Test
    fun whenStateIsLoading_loadingIsShown() {
        setScreen(LoginState(isLoading = true))

        composeTestRule.onNodeWithTag(LOADING_BOX).assertIsDisplayed()
    }

    private fun setScreen(state: LoginState = LoginState()) {
        whenever(viewModel.uiState).thenReturn(MutableStateFlow(state))

        composeTestRule.setContent {
            PetPalTheme {
                LoginScreen(
                    navigateToHome = { navigatedToHome = true },
                    navigateToForgotPassword = { navigatedToForgotPassword = true },
                    navigateToCreateAccount = { navigatedToCreateAccount = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
