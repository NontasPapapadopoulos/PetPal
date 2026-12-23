package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.user.LoginWithGoogle
import nondas.pap.petpal.domain.interactor.user.PerformLogin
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
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var performLogin: PerformLogin

    @Mock
    private lateinit var loginWithGoogle: LoginWithGoogle

    private lateinit var viewModel: LoginViewModel

    private val loginParams = PerformLogin.Params("john@example.com", "password")

    private val googleParams = LoginWithGoogle.Params("token")

    private fun initViewModel() {
        viewModel = LoginViewModel(performLogin, loginWithGoogle)
    }

    @Test
    fun onLogin_success_updatesLoadingAndNavigates() = runTest {
        whenever(performLogin.execute(loginParams)).thenReturn(Result.success(Unit))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onLogin("john@example.com", "password")
        advanceUntilIdle()

        assertEquals(
            listOf(LoginState(), LoginState(isLoading = true), LoginState(isLoading = false)),
            states
        )
        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onLogin_failure_setsError() = runTest {
        whenever(performLogin.execute(loginParams)).thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onLogin("john@example.com", "password")
        advanceUntilIdle()

        assertEquals(
            listOf(
                LoginState(),
                LoginState(isLoading = true),
                LoginState(isLoading = false, error = "Failed")
            ),
            states
        )
        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onLoginWithGoogle_success_navigates() = runTest {
        whenever(loginWithGoogle.execute(googleParams)).thenReturn(Result.success(Unit))
        initViewModel()

        val navigation = collectStates(viewModel.navigationFlow)
        val messages = collectStates(viewModel.messageFlow)
        viewModel.onLoginWithGoogle("token")
        advanceUntilIdle()

        assertEquals(listOf(Unit), navigation)
        assertTrue(messages.isEmpty())
    }

    @Test
    fun onLoginWithGoogle_failure_showsError() = runTest {
        whenever(loginWithGoogle.execute(googleParams))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onLoginWithGoogle("token")
        advanceUntilIdle()

        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }
}
