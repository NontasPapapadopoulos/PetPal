package nondas.pap.petpal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nondas.pap.petpal.domain.interactor.user.ResetPassword
import javax.inject.Inject


@HiltViewModel
class ChangePasswordViewmodel @Inject constructor(
    private val resetPassword: ResetPassword
): ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordState())
    val uiState: StateFlow<ChangePasswordState> = _uiState

    private val _navigationFlow = MutableSharedFlow<Unit>()
    val navigationFlow: SharedFlow<Unit> = _navigationFlow

    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow: SharedFlow<String> = _messageFlow


    fun onPasswordChanged(
        oldPassword: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            resetPassword.execute(ResetPassword.Params(oldPassword, password, confirmPassword))
                .fold(
                    onSuccess = {
                        _messageFlow.emit("Password Changed")
                        _navigationFlow.emit(Unit)
                    },
                    onFailure = {
                        _messageFlow.emit(it.message?: "Something went wrong")
                        _uiState.update { it.copy(isLoading = false) }
                    }
                )


        }
    }


}




data class ChangePasswordState(
    val isLoading: Boolean = false,
    val error: String? = null
)


