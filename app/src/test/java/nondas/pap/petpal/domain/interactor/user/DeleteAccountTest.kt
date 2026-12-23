package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.ReAuthCredential
import nondas.pap.petpal.domain.reminder.ReminderManager
import nondas.pap.petpal.domain.repository.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class DeleteAccountTest {

    private lateinit var deleteAccount: DeleteAccount

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var reminderManager: ReminderManager

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        deleteAccount = DeleteAccount(userRepository, reminderManager, dispatcher)
    }

    @Test
    fun execute_deleteAccount() = runTest {
        val credential = ReAuthCredential.Password("password")

        deleteAccount.execute(DeleteAccount.Params(credential))

        verify(userRepository).deleteAccount(credential)
        verify(reminderManager).cancelAll()
    }

    @Test
    fun execute_deleteAccount_whenRepositoryFails_doesNotCancelReminders() = runTest {
        val credential = ReAuthCredential.Password("password")
        val exception = RuntimeException()
        whenever(userRepository.deleteAccount(credential)).thenThrow(exception)

        val result = deleteAccount.execute(DeleteAccount.Params(credential))

        assertEquals(exception, result.exceptionOrNull())
        verifyNoInteractions(reminderManager)
    }
}
