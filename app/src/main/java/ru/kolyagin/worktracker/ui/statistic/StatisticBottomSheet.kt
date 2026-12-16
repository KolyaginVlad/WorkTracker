package ru.kolyagin.worktracker.ui.statistic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kolyagin.worktracker.R
import ru.kolyagin.worktracker.ui.theme.PrimaryVariant
import ru.kolyagin.worktracker.ui.theme.WorkTrackerTheme
import ru.kolyagin.worktracker.ui.views.BottomSheetBaseContent
import ru.kolyagin.worktracker.ui.views.Spacer
import ru.kolyagin.worktracker.ui.views.WorkTimer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticBottomSheet(
    viewModel: StatisticViewModel = hiltViewModel(),
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    Content(
        state = state,
        onShowDatePicker = { showDatePicker = true },
    )

    if (showDatePicker) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = state.startDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli(),
            initialSelectedEndDateMillis = state.endDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis
                        if (start != null && end != null) {
                            viewModel.onSelectRange(
                                start.toUtcLocalDate(),
                                end.toUtcLocalDate()
                            )
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(id = R.string.apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(id = R.string.cancel))
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            )
        }
    }
}

private fun Long.toUtcLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

private const val RANGE_FORMAT = "dd.MM.yy"

@Composable
private fun Content(
    state: StatisticScreenState,
    onShowDatePicker: () -> Unit,
) {
    val formatter = remember(Locale.getDefault()) {
        DateTimeFormatter.ofPattern(RANGE_FORMAT, Locale.getDefault())
    }
    BottomSheetBaseContent(isLoading = state.isLoading) {
        Column {
            Spacer(size = 16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.statistic_for_date,
                        formatter.format(state.startDate),
                        formatter.format(state.endDate)
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryVariant,
                    textAlign = TextAlign.Center,
                )
                IconButton(onClick = onShowDatePicker) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_date_range),
                        contentDescription = null,
                        tint = PrimaryVariant
                    )
                }
            }
            Spacer(size = 36.dp)
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                WorkTimer(
                    time = state.workTime,
                    title = stringResource(id = R.string.time_for_working),
                    titleStyle = MaterialTheme.typography.bodyMedium,
                )
                Spacer(size = 16.dp)
                WorkTimer(
                    time = state.plannedPauseTime,
                    title = stringResource(id = R.string.time_for_plan_break),
                    titleStyle = MaterialTheme.typography.bodyMedium,
                )
                Spacer(size = 16.dp)
                WorkTimer(
                    time = state.unplannedPauseTime,
                    title = stringResource(id = R.string.time_for_unplan_break),
                    titleStyle = MaterialTheme.typography.bodyMedium,
                )
                Spacer(size = 16.dp)
            }
        }
    }
}

@Preview
@Composable
private fun StatisticBottomSheetPreview() {
    WorkTrackerTheme {
        Content(state = StatisticScreenState(), onShowDatePicker = {})
    }
}
