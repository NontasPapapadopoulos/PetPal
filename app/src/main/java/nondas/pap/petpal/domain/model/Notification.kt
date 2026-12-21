package nondas.pap.petpal.domain.model

import nondas.pap.petpal.domain.model.enums.MedicineType

data class Notification(
    val medicineType: MedicineType,
    val pet: String,
    val date: String
)
