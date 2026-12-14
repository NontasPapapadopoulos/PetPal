package nondas.pap.petpal.ui

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter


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


