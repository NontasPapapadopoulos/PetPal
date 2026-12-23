package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.PasswordsDoNotMatchException
import nondas.pap.petpal.domain.model.User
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
class RegisterTest {

    private lateinit var register: Register

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        register = Register(userRepository, dispatcher)
    }

    @Test
    fun execute_register() = runTest {
        val params = Register.Params(
            name = "John Doe",
            email = "john@example.com",
            password = "password",
            confirmPassword = "password"
        )

        val result = register.execute(params)

        val expected = User(fullName = "John Doe", email = "john@example.com", password = "password")
        assertTrue(result.isSuccess)
        verify(userRepository).register(expected)
    }

    @Test
    fun execute_register_whenPasswordsDoNotMatch_returnsFailure() = runTest {
        val params = Register.Params(
            name = "John Doe",
            email = "john@example.com",
            password = "password",
            confirmPassword = "different"
        )

        val result = register.execute(params)

        assertEquals(PasswordsDoNotMatchException, result.exceptionOrNull())
        verifyNoInteractions(userRepository)
    }
}
