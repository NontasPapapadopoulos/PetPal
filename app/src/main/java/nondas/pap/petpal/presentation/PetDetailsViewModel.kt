package nondas.pap.petpal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nondas.pap.petpal.domain.interactor.medicine.GetMedicines
import nondas.pap.petpal.domain.interactor.medicine.UpdateMedicine
import nondas.pap.petpal.domain.interactor.pet.DeletePet
import nondas.pap.petpal.domain.interactor.pet.GetPet
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie


@HiltViewModel(assistedFactory = PetDetailsViewModel.Factory::class)
class PetDetailsViewModel @AssistedInject constructor(
    private val getMedicines: GetMedicines,
    private val getPet: GetPet,
    private val deletePet: DeletePet,
    private val updateMedicine: UpdateMedicine,
    @Assisted private val petId: String
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(petId: String): PetDetailsViewModel
    }

    private val _navigationFlow = MutableSharedFlow<Unit>()
    val navigationFlow: SharedFlow<Unit> = _navigationFlow

    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow: SharedFlow<String> = _messageFlow

    private val petFlow = getPet.execute(GetPet.Params(petId))
        .map { it.getOrThrow() }
        .catch {  }

    private val medicinesFlow = getMedicines.execute(GetMedicines.Params(petId))
        .map { it.getOrThrow() }
        .catch {  }


    val state: StateFlow<PetState> = combine(
        petFlow,
        medicinesFlow
    ) { pet, medicines ->
        PetState(
            pet,
            medicines
        )
    }.stateIn(
        scope = viewModelScope,
        initialValue = PetState(),
        started = SharingStarted.WhileSubscribed()
    )


    fun deletePet() {
        viewModelScope.launch {
            deletePet.execute(DeletePet.Params(petId))
                .fold(
                    onSuccess = {
                        _navigationFlow.emit(Unit)
                        _messageFlow.emit("Pet deleted")

                    },
                    onFailure = {
                        _messageFlow.emit(it.message ?: "Something when wrong")
                    }
                )
        }
    }

    fun updateMedicine(medicine: Medicine) {
        val updatedMedicine = medicine.copy(done = !medicine.done)
        viewModelScope.launch {
            updateMedicine.execute(UpdateMedicine.Params(updatedMedicine))
                .fold(
                    onSuccess = {},
                    onFailure = {
                        _messageFlow.emit(it.message ?: "Something when wrong")
                    }
                )
        }

    }

}


data class PetState(
    val pet: Pet = Pet(name = "", breed = "", birthday = "", sex = Sex.Male, specie = Specie.Dog, weight = ""),
    val medicines: List<Medicine> = listOf()
)