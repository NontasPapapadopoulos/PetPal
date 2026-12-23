package nondas.pap.petpal.ui.composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import nondas.pap.petpal.ui.toDate

@Composable
fun DatePicker(
    onDismissRequest: () -> Unit,
    onDateChanged: (String) -> Unit,
    allowPreviousDates: Boolean = true,
    allowFutureDates: Boolean = true
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val today = System.currentTimeMillis()
                val todayStart = today - (today % (24 * 60 * 60 * 1000))

                if (!allowPreviousDates)
                    return utcTimeMillis >= todayStart

                if (!allowFutureDates)
                    return utcTimeMillis <= todayStart

                return true
            }
        }
    )
    datePickerState.selectedDateMillis?.let {
        onDateChanged(it.toDate())
    }

    Popup(
        onDismissRequest = onDismissRequest,
        alignment = Alignment.TopCenter,
        offset = IntOffset(x = 0, y = with(LocalDensity.current) { 72.dp.roundToPx() }),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().testTag(ComposableConstants.DATE_PICKER),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 6.dp
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            )
        }
    }
}