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
class PerformLoginTest {

    private lateinit var performLogin: PerformLogin

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        performLogin = PerformLogin(userRepository, dispatcher)
    }

    @Test
    fun execute_performLogin() = runTest {
        performLogin.execute(PerformLogin.Params("john@example.com", "password"))

        verify(userRepository).login("john@example.com", "password")
    }
}
