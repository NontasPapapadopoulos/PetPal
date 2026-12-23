package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.execute
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.UserRepository
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SignOutTest {

    private lateinit var signOut: SignOut

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var reminderManager: ReminderManager


    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        signOut = SignOut(userRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_signOut() = runTest {
        signOut.execute()

        verify(reminderManager).cancelAll()
        verify(userRepository).signOut()
    }
}