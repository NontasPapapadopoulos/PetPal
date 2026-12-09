package nondas.pap.petpal.domain.interactor.user

import kotlinx.coroutines.CoroutineDispatcher
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.interactor.SuspendUseCase
import nondas.pap.petpal.domain.repository.UserRepository
import javax.inject.Inject

class ResetPassword @Inject constructor(
    private val userRepository: UserRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
): SuspendUseCase<Unit, ResetPassword.Params>(dispatcher) {


    override suspend fun invoke(params: Params) {
        if (params.password != params.confirmPassword)
            throw Exception("Passwords do not match")

        userRepository.changePassword(params.oldPassword, params.confirmPassword)
    }


    data class Params(
        val oldPassword: String,
        val password: String,
        val confirmPassword: String
    )
}



