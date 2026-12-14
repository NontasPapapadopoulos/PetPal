package nondas.pap.petpal.ui.composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import nondas.pap.petpal.ui.toDate

@Composable
fun DatePicker(
    onDismissRequest: () -> Unit,
    onDateChanged: (String) -> Unit
) {
    val datePickerState = rememberDatePickerState()
    datePickerState.selectedDateMillis?.let {
        onDateChanged(it.toDate())
    }

    Popup(
        onDismissRequest = onDismissRequest,
        alignment = Alignment.TopCenter,
        offset = IntOffset(x = 0, y = with(LocalDensity.current) { 72.dp.roundToPx() }),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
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