package ru.kolyagin.worktracker.ui.notificationSettings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kolyagin.worktracker.R
import ru.kolyagin.worktracker.domain.models.Time
import ru.kolyagin.worktracker.ui.notificationSettings.content.DinnerCard
import ru.kolyagin.worktracker.ui.notificationSettings.content.EndWorkCard
import ru.kolyagin.worktracker.ui.notificationSettings.content.MorningCard
import ru.kolyagin.worktracker.ui.notificationSettings.content.StartWorkCard
import ru.kolyagin.worktracker.ui.theme.WorkTrackerTheme
import ru.kolyagin.worktracker.ui.views.PickerDialog
import ru.kolyagin.worktracker.ui.views.Spacer
import ru.kolyagin.worktracker.ui.views.NavigationBarsSpacer
import ru.kolyagin.worktracker.ui.views.TimePickerRequest
import ru.kolyagin.worktracker.ui.views.TopBar
import ru.kolyagin.worktracker.ui.views.WorkTimePickerDialog

@Composable
fun NotificationSettingsScreen(
    onBack: () -> Unit,
    viewModel: NotificationSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    var timePickerRequest by remember { mutableStateOf<TimePickerRequest?>(null) }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is NotificationSettingsEvent.ShowTimePicker -> {
                    timePickerRequest = TimePickerRequest(event.time) { picked ->
                        event.onTimePick(picked)
                        timePickerRequest = null
                    }
                }
            }
        }
    }

    if (timePickerRequest != null) {
        val request = timePickerRequest!!
        key(request.initialTime.hours, request.initialTime.minutes) {
            WorkTimePickerDialog(
                request = request,
                onDismiss = { timePickerRequest = null }
            )
        }
    }

    if (state.morningOffsetDialogVisible) {
        PickerDialog(
            time = state.morningOffset,
            onTimePicked = viewModel::onMorningOffsetPicked,
            onCancel = viewModel::onMorningOffsetClose,
            max = remember {
                Time(6, 0)
            },
            title = stringResource(id = R.string.morning_offset)
        )
    }
    if (state.startWorkOffsetDialogVisible) {
        PickerDialog(
            time = state.startWorkOffset,
            onTimePicked = viewModel::onStartWorkOffsetPicked,
            onCancel = viewModel::onStartWorkOffsetClose,
            max = remember {
                Time(6, 0)
            },
            title = stringResource(id = R.string.start_offset)
        )
    }
    if (state.endWorkOffsetDialogVisible) {
        PickerDialog(
            time = state.endWorkOffset,
            onTimePicked = viewModel::onEndWorkOffsetPicked,
            onCancel = viewModel::onEndWorkOffsetClose,
            max = remember {
                Time(6, 0)
            },
            title = stringResource(id = R.string.end_offset)
        )
    }
    NotificationSettingsScreenContent(
        state = state,
        onBack = onBack,
        onMorningNotificationEnableChange = viewModel::onMorningNotificationEnableChange,
        onMorningStartTimeClick = viewModel::onMorningStartTimeClick,
        onMorningEndTimeClick = viewModel::onMorningEndTimeClick,
        onMorningOffsetClick = viewModel::onMorningOffsetClick,
        onDinnerNotificationEnableChange = viewModel::onDinnerNotificationEnableChange,
        onDinnerTimeClick = viewModel::onDinnerTimeClick,
        onStartWorkNotificationEnableChange = viewModel::onStartWorkNotificationEnableChange,
        onStartWorkOffsetClick = viewModel::onStartWorkOffsetClick,
        onEndWorkNotificationEnableChange = viewModel::onEndWorkNotificationEnableChange,
        onEndWorkOffsetClick = viewModel::onEndWorkOffsetClick,
    )
}

@Composable
private fun NotificationSettingsScreenContent(
    state: NotificationSettingsScreenState,
    onBack: () -> Unit,
    onMorningNotificationEnableChange: (Boolean) -> Unit,
    onMorningStartTimeClick: () -> Unit,
    onMorningEndTimeClick: () -> Unit,
    onMorningOffsetClick: () -> Unit,
    onDinnerNotificationEnableChange: (Boolean) -> Unit,
    onDinnerTimeClick: () -> Unit,
    onStartWorkNotificationEnableChange: (Boolean) -> Unit,
    onStartWorkOffsetClick: () -> Unit,
    onEndWorkNotificationEnableChange: (Boolean) -> Unit,
    onEndWorkOffsetClick: () -> Unit,
) {
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        Image(
            modifier = Modifier
                .fillMaxSize(),
            painter = painterResource(id = R.drawable.header),
            contentScale = ContentScale.FillBounds,
            contentDescription = null
        )
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
        ) {
            TopBar(
                modifier = Modifier
                    .fillMaxWidth(),
                title = stringResource(id = R.string.notification_settings),
                onBackPressed = onBack
            )
            Spacer(size = 40.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 56.dp, topEnd = 56.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MorningCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    isEnable = state.isMorningNotificationEnable,
                    startTime = state.morningNotificationRange.start,
                    endTime = state.morningNotificationRange.endInclusive,
                    offset = state.morningOffset,
                    onEnableChange = onMorningNotificationEnableChange,
                    onStartTimeClick = onMorningStartTimeClick,
                    onEndTimeClick = onMorningEndTimeClick,
                    onOffsetClick = onMorningOffsetClick,
                )

                DinnerCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    time = state.dinnerTime,
                    isEnable = state.isDinnerNotificationEnable,
                    onTimeClick = onDinnerTimeClick,
                    onEnableChange = onDinnerNotificationEnableChange
                )

                StartWorkCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    offset = state.startWorkOffset,
                    isEnable = state.isStartWorkNotificationEnable,
                    onOffsetClick = onStartWorkOffsetClick,
                    onEnableChange = onStartWorkNotificationEnableChange
                )

                EndWorkCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    offset = state.endWorkOffset,
                    isEnable = state.isEndWorkNotificationEnable,
                    onOffsetClick = onEndWorkOffsetClick,
                    onEnableChange = onEndWorkNotificationEnableChange
                )
                NavigationBarsSpacer()
            }
        }
    }
}

@Preview
@Composable
private fun NotificationSettingsPreview() {
    WorkTrackerTheme {
        NotificationSettingsScreenContent(
            state = NotificationSettingsScreenState(),
            onBack = {},
            onMorningNotificationEnableChange = {},
            onMorningStartTimeClick = {},
            onMorningEndTimeClick = {},
            onMorningOffsetClick = {},
            onDinnerNotificationEnableChange = {},
            onDinnerTimeClick = {},
            onStartWorkNotificationEnableChange = {},
            onStartWorkOffsetClick = {},
            onEndWorkNotificationEnableChange = {},
            onEndWorkOffsetClick = {},
        )
    }
}
