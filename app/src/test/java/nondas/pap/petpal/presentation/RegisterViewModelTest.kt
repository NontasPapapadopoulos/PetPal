package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.user.LoginWithGoogle
import nondas.pap.petpal.domain.interactor.user.Register
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var register: Register

    @Mock
    private lateinit var loginWithGoogle: LoginWithGoogle

    private lateinit var viewModel: RegisterViewModel

    private val registerParams = Register.Params("John Doe", "john@example.com", "password", "password")

    private val googleParams = LoginWithGoogle.Params("token")

    private fun initViewModel() {
        viewModel = RegisterViewModel(register, loginWithGoogle)
    }

    @Test
    fun onCreateAccount_success_showsMessageAndNavigatesToLogin() = runTest {
        whenever(register.execute(registerParams)).thenReturn(Result.success(Unit))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onCreateAccount("John Doe", "john@example.com", "password", "password")
        advanceUntilIdle()

        assertEquals(listOf(RegisterState(), RegisterState(isLoading = true)), states)
        assertEquals(listOf("Account Created!"), messages)
        assertEquals(listOf(RegisterNavigationTarget.Login), navigation)
    }

    @Test
    fun onCreateAccount_failure_showsErrorAndStopsLoading() = runTest {
        whenever(register.execute(registerParams)).thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onCreateAccount("John Doe", "john@example.com", "password", "password")
        advanceUntilIdle()

        assertEquals(
            listOf(
                RegisterState(),
                RegisterState(isLoading = true),
                RegisterState(isLoading = false)
            ),
            states
        )
        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onCreateWithGoogle_success_navigatesToHome() = runTest {
        whenever(loginWithGoogle.execute(googleParams)).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onCreateWithGoogle("token")
        advanceUntilIdle()

        assertEquals(listOf(RegisterNavigationTarget.Home), navigation)
    }

    @Test
    fun onCreateWithGoogle_failure_doesNotNavigate() = runTest {
        whenever(loginWithGoogle.execute(googleParams))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onCreateWithGoogle("token")
        advanceUntilIdle()

        assertTrue(navigation.isEmpty())
    }
}
