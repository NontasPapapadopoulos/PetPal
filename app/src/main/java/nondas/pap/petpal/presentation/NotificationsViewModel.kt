package nondas.pap.petpal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import nondas.pap.petpal.domain.interactor.GetAllNotifications
import nondas.pap.petpal.domain.model.Notification
import javax.inject.Inject


@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val getAllNotifications: GetAllNotifications
): ViewModel() {

    val state: StateFlow<List<Notification>> = getAllNotifications.execute(Unit)
        .map { it.getOrThrow() }
        .catch {  }
        .stateIn(
            scope = viewModelScope,
            initialValue = emptyList(),
            started = SharingStarted.WhileSubscribed()
        )


}