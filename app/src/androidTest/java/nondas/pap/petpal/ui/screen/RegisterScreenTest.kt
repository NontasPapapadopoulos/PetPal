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
import nondas.pap.petpal.presentation.RegisterNavigationTarget
import nondas.pap.petpal.presentation.RegisterState
import nondas.pap.petpal.presentation.RegisterViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.LOADING_BOX
import nondas.pap.petpal.ui.screen.RegisterScreenConstants.Companion.CONFIRM_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.RegisterScreenConstants.Companion.CREATE_ACCOUNT_BUTTON
import nondas.pap.petpal.ui.screen.RegisterScreenConstants.Companion.EMAIL_TEXT_FIELD
import nondas.pap.petpal.ui.screen.RegisterScreenConstants.Companion.NAME_TEXT_FIELD
import nondas.pap.petpal.ui.screen.RegisterScreenConstants.Companion.PASSWORD_TEXT_FIELD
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
class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: RegisterViewModel

    private val navigationFlow = eventFlow<RegisterNavigationTarget>()

    private val messageFlow = eventFlow<String>()

    private var navigatedToLogin = false

    private var navigatedToHome = false

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenCreateAccountButton_isClicked_onCreateAccountIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextInput("John Doe")
        composeTestRule.onNodeWithTag(EMAIL_TEXT_FIELD).performTextInput("john@example.com")
        composeTestRule.onNodeWithTag(PASSWORD_TEXT_FIELD).performTextInput("password")
        composeTestRule.onNodeWithTag(CONFIRM_PASSWORD_TEXT_FIELD).performTextInput("password")
        composeTestRule.onNodeWithTag(CREATE_ACCOUNT_BUTTON).performClick()

        verify(viewModel).onCreateAccount("John Doe", "john@example.com", "password", "password")
    }

    @Test
    fun whenAFieldIsEmpty_createAccountButtonIsDisabled() {
        setScreen()

        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextInput("John Doe")
        composeTestRule.onNodeWithTag(EMAIL_TEXT_FIELD).performTextInput("john@example.com")
        composeTestRule.onNodeWithTag(PASSWORD_TEXT_FIELD).performTextInput("password")

        composeTestRule.onNodeWithTag(CREATE_ACCOUNT_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun whenBackButton_isClicked_navigatesToLogin() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedToLogin)
    }

    @Test
    fun whenNavigationTargetIsLogin_navigatesToLogin() {
        setScreen()

        navigationFlow.tryEmit(RegisterNavigationTarget.Login)
        composeTestRule.waitForIdle()

        assertTrue(navigatedToLogin)
    }

    @Test
    fun whenNavigationTargetIsHome_navigatesToHome() {
        setScreen()

        navigationFlow.tryEmit(RegisterNavigationTarget.Home)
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
        setScreen(RegisterState(isLoading = true))

        composeTestRule.onNodeWithTag(LOADING_BOX).assertIsDisplayed()
    }

    private fun setScreen(state: RegisterState = RegisterState()) {
        whenever(viewModel.uiState).thenReturn(MutableStateFlow(state))

        composeTestRule.setContent {
            PetPalTheme {
                RegisterScreen(
                    navigateToLoginScreen = { navigatedToLogin = true },
                    navigateToHomeScreen = { navigatedToHome = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
