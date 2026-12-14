package ru.kolyagin.worktracker.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kolyagin.worktracker.R
import ru.kolyagin.worktracker.domain.models.Time
import ru.kolyagin.worktracker.domain.models.WorkPeriod
import ru.kolyagin.worktracker.ui.settings.models.PeriodPart
import ru.kolyagin.worktracker.ui.settings.views.ListOfWorkDays
import ru.kolyagin.worktracker.ui.theme.WorkTrackerTheme
import ru.kolyagin.worktracker.ui.views.Spacer
import ru.kolyagin.worktracker.ui.views.NavigationBarsSpacer
import ru.kolyagin.worktracker.ui.views.TimePickerRequest
import ru.kolyagin.worktracker.ui.views.TopBar
import ru.kolyagin.worktracker.ui.views.WorkTimePickerDialog
import java.time.DayOfWeek

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    var timePickerRequest by remember { mutableStateOf<TimePickerRequest?>(null) }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is SettingsEvent.ShowTimePicker -> {
                    timePickerRequest = TimePickerRequest(event.time) { picked ->
                        viewModel.onTimePicked(picked)
                        timePickerRequest = null
                    }
                }
            }
        }
    }

    SettingsScreenContent(
        state = state,
        onClickPeriod = viewModel::onClickPeriod,
        onDeletePeriod = viewModel::onDeletePeriod,
        onAddPeriod = viewModel::onAddPeriod,
        onDinnerChange = viewModel::onDinnerChange,
        onClickNotificationsSettings = onOpenNotificationSettings,
        onBack = onBack
    )

    timePickerRequest?.let { request ->
        key(request.initialTime.hours, request.initialTime.minutes) {
            WorkTimePickerDialog(
                request = request,
                onDismiss = { timePickerRequest = null }
            )
        }
    }
}

@Composable
private fun SettingsScreenContent(
    state: SettingsScreenState,
    onClickPeriod: (DayOfWeek, WorkPeriod, PeriodPart) -> Unit,
    onDeletePeriod: (WorkPeriod) -> Unit,
    onAddPeriod: (DayOfWeek) -> Unit,
    onDinnerChange: (DayOfWeek, Boolean) -> Unit,
    onClickNotificationsSettings: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        val scrollState = rememberScrollState()
        Image(
            modifier = Modifier
                .fillMaxSize(),
            painter = painterResource(id = R.drawable.header),
            contentScale = ContentScale.FillBounds,
            contentDescription = null
        )
        Column(Modifier.verticalScroll(scrollState)) {
            TopBar(
                title = stringResource(id = R.string.work_schedule),
                onBackPressed = onBack,
                modifier = Modifier
                    .fillMaxWidth(),
                icons = {
                    IconButton(onClick = onClickNotificationsSettings) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notifications),
                            contentDescription = null,
                            tint = Color.White,
                        )
                    }
                }
            )
            Spacer(size = 40.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 56.dp, topEnd = 56.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = 16.dp),
            ) {
                ListOfWorkDays(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    listOfWorkPeriods = state.listOfWorkPeriods,
                    onClickPeriod = onClickPeriod,
                    onDeletePeriod = onDeletePeriod,
                    onAddPeriod = onAddPeriod,
                    onDinnerChange = onDinnerChange,
                    totalTime = state.totalTime
                )
                Spacer(size = 12.dp)
                NavigationBarsSpacer()
            }
        }
    }
}

@Preview
@Composable
private fun SettingsPreview() {
    WorkTrackerTheme {
        SettingsScreenContent(
            state = SettingsScreenState(),
            onClickPeriod = { _, _, _ -> },
            onDeletePeriod = { _ -> },
            onAddPeriod = { },
            onDinnerChange = { _, _ -> },
            onClickNotificationsSettings = {},
            onBack = {}
        )
    }
}
