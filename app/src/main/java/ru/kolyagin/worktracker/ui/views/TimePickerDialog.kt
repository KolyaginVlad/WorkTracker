package ru.kolyagin.worktracker.ui.views

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.kolyagin.worktracker.R
import ru.kolyagin.worktracker.domain.models.Time

data class TimePickerRequest(
    val initialTime: Time,
    val onTimePicked: (Time) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkTimePickerDialog(
    request: TimePickerRequest,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = request.initialTime.hours,
        initialMinute = request.initialTime.minutes,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(id = R.string.select_time))
        },
        text = {
            TimePicker(state = state)
        },
        confirmButton = {
            TextButton(
                onClick = {
                    request.onTimePicked(Time(state.hour, state.minute))
                }
            ) {
                Text(text = stringResource(id = R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.cancel))
            }
        }
    )
}
