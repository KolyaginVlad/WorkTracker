package ru.kolyagin.worktracker.ui.main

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kolyagin.worktracker.R
import ru.kolyagin.worktracker.domain.models.Time
import ru.kolyagin.worktracker.ui.main.content.DinneringScreenContent
import ru.kolyagin.worktracker.ui.main.content.PauseScreenContent
import ru.kolyagin.worktracker.ui.main.content.ResultsScreenContent
import ru.kolyagin.worktracker.ui.main.content.WorkStartScreenContent
import ru.kolyagin.worktracker.ui.main.content.WorkingScreenContent
import ru.kolyagin.worktracker.ui.settings.models.PeriodPart
import ru.kolyagin.worktracker.ui.statistic.StatisticBottomSheet
import ru.kolyagin.worktracker.ui.theme.OnPrimaryHighEmphasis
import ru.kolyagin.worktracker.ui.views.Spacer
import ru.kolyagin.worktracker.ui.views.NavigationBarsSpacer
import ru.kolyagin.worktracker.ui.views.TimePickerRequest
import ru.kolyagin.worktracker.ui.views.TopBar
import ru.kolyagin.worktracker.ui.views.WorkTimePickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenSettings: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    var timePickerRequest by remember { mutableStateOf<TimePickerRequest?>(null) }
    var showStatistic by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is MainEvent.OpenSettings -> {
                    onOpenSettings()
                }

                is MainEvent.AddEventTime -> {
                    timePickerRequest = TimePickerRequest(Time(12, 0)) { start ->
                        viewModel.onTimePicked(start, PeriodPart.START)
                        timePickerRequest = TimePickerRequest(Time(14, 0)) { end ->
                            viewModel.onTimePicked(end, PeriodPart.END)
                            timePickerRequest = null
                        }
                    }
                }

                is MainEvent.ChangeEventTime -> {
                    timePickerRequest = TimePickerRequest(event.timeStart) { start ->
                        viewModel.onTimeChanging(start, PeriodPart.START)
                        timePickerRequest = TimePickerRequest(event.timeEnd) { end ->
                            viewModel.onTimeChanging(end, PeriodPart.END)
                            timePickerRequest = null
                        }
                    }
                }
            }
        }
    }

    val goToStatistic = remember {
        {
            showStatistic = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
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
                modifier = Modifier
                    .fillMaxWidth(),
                title = stringResource(id = R.string.work_periods)
            ) {
                IconButton(
                    onClick = goToStatistic
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_date_range),
                        contentDescription = null,
                        tint = OnPrimaryHighEmphasis
                    )
                }

                IconButton(onClick = onOpenSettings) {
                    Icon(
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                }
            }
            Spacer(size = 40.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 56.dp, topEnd = 56.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = 16.dp)
            ) {
                state.days.forEach {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        shape = RoundedCornerShape(40.dp),
                        colors = CardDefaults.cardColors(containerColor = OnPrimaryHighEmphasis),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        when (val currentState = it) {
                            is CardState.WorkStart -> WorkStartScreenContent(
                                state = currentState,
                                onClickStartWork = viewModel::onClickStartWork,
                                onClickDeleteEvent = viewModel::onClickDeleteEvent,
                                onAddPeriod = viewModel::onClickAddEvent,
                                onClickEvent = viewModel::onClickEvent,
                                onClickShowMore = goToStatistic,
                            )

                            is CardState.Dinnering -> DinneringScreenContent(
                                state = currentState,
                                onClickReturnFromDinner = viewModel::onClickReturnFromDinner,
                                onClickDeleteEvent = viewModel::onClickDeleteEvent,
                                onClickEvent = viewModel::onClickEvent,
                                onAddPeriod = viewModel::onClickAddEvent,
                                onClickEndWork = viewModel::onClickFinishWork,
                                onClickShowMore = goToStatistic,
                            )

                            is CardState.Working -> WorkingScreenContent(
                                state = currentState,
                                onClickStartPause = viewModel::onClickStartPause,
                                onClickGoToDinner = viewModel::onClickGoToDinner,
                                onClickDeleteEvent = viewModel::onClickDeleteEvent,
                                onClickEvent = viewModel::onClickEvent,
                                onAddPeriod = viewModel::onClickAddEvent,
                                onClickEndWork = viewModel::onClickFinishWork,
                                onClickShowMore = goToStatistic,
                            )

                            is CardState.Pause -> PauseScreenContent(
                                state = currentState,
                                onClickEndPause = viewModel::onClickEndPause,
                                onClickDeleteEvent = viewModel::onClickDeleteEvent,
                                onClickEvent = viewModel::onClickEvent,
                                onAddPeriod = viewModel::onClickAddEvent,
                                onClickEndWork = viewModel::onClickFinishWork,
                                onClickShowMore = goToStatistic,
                            )

                            is CardState.Results -> ResultsScreenContent(
                                state = currentState,
                                onClickStartWork = viewModel::onClickStartWork,
                                onClickDeleteEvent = viewModel::onClickDeleteEvent,
                                onClickEvent = viewModel::onClickEvent,
                                onAddPeriod = viewModel::onClickAddEvent,
                                onClickShowMore = goToStatistic,
                            )
                        }
                    }
                }
                NavigationBarsSpacer()
            }
        }
    }

    timePickerRequest?.let { request ->
        key(request.initialTime.hours, request.initialTime.minutes) {
            WorkTimePickerDialog(
                request = request,
                onDismiss = { timePickerRequest = null }
            )
        }
    }

    if (showStatistic) {
        ModalBottomSheet(
            onDismissRequest = { showStatistic = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            StatisticBottomSheet()
        }
    }
}
