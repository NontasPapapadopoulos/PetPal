package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.repository.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class ResetPasswordTest {

    private lateinit var resetPassword: ResetPassword

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        resetPassword = ResetPassword(userRepository, dispatcher)
    }

    @Test
    fun execute_resetPassword() = runTest {
        val result = resetPassword.execute(ResetPassword.Params("oldPassword", "newPassword", "newPassword"))

        assertTrue(result.isSuccess)
        verify(userRepository).changePassword("oldPassword", "newPassword")
    }

    @Test
    fun execute_resetPassword_whenPasswordsDoNotMatch_returnsFailure() = runTest {
        val result = resetPassword.execute(ResetPassword.Params("oldPassword", "newPassword", "different"))

        assertEquals("Passwords do not match", result.exceptionOrNull()?.message)
        verifyNoInteractions(userRepository)
    }
}
