package nondas.pap.petpal.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.ui.graphics.vector.ImageVector
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.ReminderDay
import nondas.pap.petpal.ui.theme.icon.pill
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs


fun String.getAge(): String {
    if (this.isEmpty()) return ""
    val birthDate = LocalDate.parse(this, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    val today = LocalDate.now()

    val period = Period.between(birthDate, today)
    return period.years.toString()
}



fun Long.toDate(): String {
    return Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
}


fun String.isValidDecimalInput(): Boolean {
    return this.all { it.isDigit() || it == '.' } &&
            this.count { it == '.' } <= 1
}


fun String.daysLeft(): String {
    if (this.isEmpty()) return ""
    val medicineDate = LocalDate.parse(this, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    val today = LocalDate.now()

    val period = Period.between(medicineDate, today)
    if (period.months == 0) {
        if (period.days == 0)
            return "Today"
        if (period.days > 0)
            return period.days.toString() + " Days overdue"
        return abs(period.days).toString() + " Days left"
    }
    else if (period.months > 0) {
        return period.months.toString() + " Months overdue"
    }
    else return abs(period.months).toString() + " Months left"
}

fun String.isOverdue(): Boolean {
    if (this.isEmpty()) return true
    val medicineDate = LocalDate.parse(this, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    return medicineDate < LocalDate.now()
}

//fun String.daysLeft(): String {
//    if (this.isEmpty()) return ""
//
//    val medicineDate = LocalDate.parse(this, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
//    val today = LocalDate.now()
//    val period = Period.between(medicineDate, today)
//
//    return when {
//        period.months == 0 -> {
//            when (period.days) {
//                0 -> "Today"
//                in Int.MIN_VALUE..-1 -> "${period.days.absoluteValue} day${if (period.days.absoluteValue > 1) "s" else ""} left"
//                else -> "${period.days} day${if (period.days > 1) "s" else ""} overdue"
//            }
//        }
//        period.months > 0 -> "${period.months} month${if (period.months > 1) "s" else ""} overdue"
//        else -> "${period.months.absoluteValue} month${if (period.months.absoluteValue > 1) "s" else ""} left"
//    }
//}


fun ReminderDay.getText(): String {
    return when(this) {
        ReminderDay.ONE_DAY_BEFORE -> "One day before"
        ReminderDay.TWO_DAYS_BEFORE -> "Two days before"
        ReminderDay.SAME_DAY -> "Same day"
    }
}


fun MedicineType.getImage(): ImageVector =
    when(this) {
        MedicineType.Vaccine -> Icons.Outlined.Vaccines
        MedicineType.Pill -> pill
        MedicineType.Treatment -> Icons.Outlined.Healing
        MedicineType.Other -> Icons.Outlined.LocalHospital
    }



