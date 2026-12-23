package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.execute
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
class IsGoogleUserTest {

    private lateinit var isGoogleUser: IsGoogleUser

    @Mock
    private lateinit var userRepository: UserRepository

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        isGoogleUser = IsGoogleUser(userRepository, dispatcher)
    }

    @Test
    fun execute_isGoogleUser() = runTest {
        whenever(userRepository.isGoogleUser()).thenReturn(true)

        val result = isGoogleUser.execute()

        assertEquals(Result.success(true), result)
        verify(userRepository).isGoogleUser()
    }
}
