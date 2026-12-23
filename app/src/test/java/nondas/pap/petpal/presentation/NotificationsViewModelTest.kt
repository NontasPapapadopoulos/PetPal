package nondas.pap.petpal.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.interactor.GetAllNotifications
import nondas.pap.petpal.domain.model.Notification
import nondas.pap.petpal.domain.model.enums.MedicineType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class NotificationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getAllNotifications: GetAllNotifications

    private lateinit var viewModel: NotificationsViewModel

    private val notifications = listOf(
        Notification(MedicineType.Vaccine, "Rex", "10/01/2027"),
        Notification(MedicineType.Pill, "Luna", "11/01/2027")
    )

    private fun initViewModel() {
        viewModel = NotificationsViewModel(getAllNotifications)
    }

    @Test
    fun onFlowStart_getNotifications() = runTest {
        whenever(getAllNotifications.execute(Unit))
            .thenReturn(flowOf(Result.success(notifications)))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(emptyList(), notifications), states)
    }

    @Test
    fun onGetNotificationsFailure_keepsInitialState() = runTest {
        whenever(getAllNotifications.execute(Unit)).thenReturn(flowOf(Result.failure(Exception())))
        initViewModel()

        val states = collectStates(viewModel.state)
        advanceUntilIdle()

        assertEquals(listOf(emptyList<Notification>()), states)
    }
}
