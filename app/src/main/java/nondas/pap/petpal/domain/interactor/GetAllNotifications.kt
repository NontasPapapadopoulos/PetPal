package nondas.pap.petpal.domain.interactor

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import nondas.pap.petpal.domain.FlowUseCase
import nondas.pap.petpal.domain.executor.IoDispatcher
import nondas.pap.petpal.domain.model.Notification
import nondas.pap.petpal.domain.repository.MedicineRepository
import nondas.pap.petpal.domain.repository.PetRepository
import javax.inject.Inject

class GetAllNotifications @Inject constructor(
    private val petRepository: PetRepository,
    private val medicineRepository: MedicineRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
): FlowUseCase<List<Notification>, Unit>(dispatcher) {

    override fun invoke(params: Unit): Flow<List<Notification>> {
            return petRepository.getAll().flatMapLatest { pets ->
                if (pets.isEmpty())
                    flowOf(listOf())
                else
                    combine(
                        pets.map { pet -> medicineRepository.getAll(pet.id)
                            .map { medicines -> pet to medicines }
                        }
                    ) { results ->
                        results.flatMap { (pet, medicines) ->
                            medicines.filter { !it.done }
                                .map { medicine ->
                                    Notification(
                                        medicineType = medicine.type,
                                        pet = pet.name,
                                        date = medicine.date
                                    )
                                }
                        }
                    }
            }
    }
}


