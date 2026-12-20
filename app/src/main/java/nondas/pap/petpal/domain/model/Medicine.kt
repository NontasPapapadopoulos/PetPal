package nondas.pap.petpal.domain.model

import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.Repeat

data class Medicine(
    val id: String = "",
    val ownerId: String = "",
    val petId: String = "",
    val name: String = "",
    val type: MedicineType = MedicineType.Vaccine,
    val date: String = "",
    val notes: String = "",
    val repeat: Repeat = Repeat.Once,
    val dose: String = "",
    val done: Boolean = false
)
