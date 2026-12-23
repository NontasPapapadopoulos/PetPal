package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.execute
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.domain.repository.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class GetUserTest {

    private lateinit var getUser: GetUser

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        getUser = GetUser(userRepository, dispatcher)
    }

    @Test
    fun execute_getUser() = runTest {
        val user = User(fullName = "John Doe", email = "john@example.com")
        whenever(userRepository.get()).thenReturn(flowOf(user))

        val result = getUser.execute().first()

        assertEquals(Result.success(user), result)
        verify(userRepository).get()
    }
}
