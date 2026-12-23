package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.repository.UserRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class LoginWithGoogleTest {

    private lateinit var loginWithGoogle: LoginWithGoogle

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        loginWithGoogle = LoginWithGoogle(userRepository, dispatcher)
    }

    @Test
    fun execute_loginWithGoogle() = runTest {
        loginWithGoogle.execute(LoginWithGoogle.Params("token"))

        verify(userRepository).loginWithGoogle("token")
    }
}
