package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.user.ResetPassword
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
class ChangePasswordViewmodelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var resetPassword: ResetPassword

    private lateinit var viewModel: ChangePasswordViewmodel

    private val params = ResetPassword.Params("oldPassword", "newPassword", "newPassword")

    private fun initViewModel() {
        viewModel = ChangePasswordViewmodel(resetPassword)
    }

    @Test
    fun onPasswordChanged_success_showsMessageAndNavigates() = runTest {
        whenever(resetPassword.execute(params)).thenReturn(Result.success(Unit))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onPasswordChanged("oldPassword", "newPassword", "newPassword")
        advanceUntilIdle()

        assertEquals(
            listOf(ChangePasswordState(), ChangePasswordState(isLoading = true)),
            states
        )
        assertEquals(listOf("Password Changed"), messages)
        assertEquals(listOf(Unit), navigation)
    }

    @Test
    fun onPasswordChanged_failure_showsErrorAndStopsLoading() = runTest {
        whenever(resetPassword.execute(params)).thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val states = collectStates(viewModel.uiState)
        val messages = collectStates(viewModel.messageFlow)
        val navigation = collectStates(viewModel.navigationFlow)
        viewModel.onPasswordChanged("oldPassword", "newPassword", "newPassword")
        advanceUntilIdle()

        assertEquals(
            listOf(
                ChangePasswordState(),
                ChangePasswordState(isLoading = true),
                ChangePasswordState(isLoading = false)
            ),
            states
        )
        assertEquals(listOf("Failed"), messages)
        assertTrue(navigation.isEmpty())
    }

    @Test
    fun onPasswordChanged_failureWithoutMessage_showsDefaultMessage() = runTest {
        whenever(resetPassword.execute(params)).thenReturn(Result.failure(Exception()))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.onPasswordChanged("oldPassword", "newPassword", "newPassword")
        advanceUntilIdle()

        assertEquals(listOf("Something went wrong"), messages)
    }
}
