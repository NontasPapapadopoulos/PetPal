package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.user.SendResetPasswordLink
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class ForgotPasswordViewmodelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var sendResetPasswordLink: SendResetPasswordLink

    private lateinit var viewModel: ForgotPasswordViewmodel

    private val params = SendResetPasswordLink.Params("john@example.com")

    private fun initViewModel() {
        viewModel = ForgotPasswordViewmodel(sendResetPasswordLink)
    }

    @Test
    fun onSendResetLink_success_showsMessage() = runTest {
        whenever(sendResetPasswordLink.execute(params)).thenReturn(Result.success(Unit))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.onSendResetLink("john@example.com")
        advanceUntilIdle()

        assertEquals(listOf("Email sent"), messages)
    }

    @Test
    fun onSendResetLink_failure_showsError() = runTest {
        whenever(sendResetPasswordLink.execute(params))
            .thenReturn(Result.failure(Exception("Failed")))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.onSendResetLink("john@example.com")
        advanceUntilIdle()

        assertEquals(listOf("Failed"), messages)
    }

    @Test
    fun onSendResetLink_failureWithoutMessage_showsDefaultMessage() = runTest {
        whenever(sendResetPasswordLink.execute(params)).thenReturn(Result.failure(Exception()))
        initViewModel()

        val messages = collectStates(viewModel.messageFlow)
        viewModel.onSendResetLink("john@example.com")
        advanceUntilIdle()

        assertEquals(listOf("Something went wrong"), messages)
    }
}
