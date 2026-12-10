package com.fastingtracker.presentation.home

import android.app.Activity
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.domain.model.ShareCardBuilder
import com.fastingtracker.domain.model.ShareCardPayload
import com.fastingtracker.domain.usecase.fasting.EndFastingUseCase
import com.fastingtracker.presentation.components.DateTimePickerFlow
import com.fastingtracker.presentation.components.FastingVisuals
import com.fastingtracker.presentation.share.ShareCardPeekDialog
import com.fastingtracker.presentation.share.ShareCardPreviewSheet
import com.fastingtracker.ui.theme.LocalFastingColors
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    endFastTriggerCount: Int = 0,
    onEndFastTriggerConsumed: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current

    var showPlanSheet by remember { mutableStateOf(false) }
    var showCreatePlanDialog by remember { mutableStateOf(false) }
    var pendingDeletePlan by remember { mutableStateOf<Plan?>(null) }
    var showStartTimeSheet by remember { mutableStateOf(false) }
    var isAdjustingNewFast by remember { mutableStateOf(false) }
    var showEndFastSheet by remember { mutableStateOf(false) }
    var showTimelineSheet by remember { mutableStateOf(false) }
    var completionSummary by remember { mutableStateOf<CompletionSummary?>(null) }
    var showElapsedMode by remember { mutableStateOf(false) }
    var selectedMilestoneHours by remember { mutableStateOf<Int?>(null) }
    var sharePeekPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var sharePreviewPayload by remember { mutableStateOf<ShareCardPayload?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                is HomeEffect.ShowPlanSwitched -> snackbarHostState.showSnackbar(
                    context.getString(R.string.plan_switched_toast, effect.planName)
                )
                is HomeEffect.ShowCompletionSummary -> {
                    val hapticFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                    view.performHapticFeedback(hapticFlag)
                    completionSummary = effect.summary
                }
                is HomeEffect.RequestInAppReview -> {
                    (context as? Activity)?.let { viewModel.requestInAppReview(it) }
                }
                is HomeEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(endFastTriggerCount, uiState) {
        if (endFastTriggerCount > 0 && uiState is HomeUiState.ActiveFasting) {
            showEndFastSheet = true
            onEndFastTriggerConsumed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is HomeUiState.Idle -> {
                val eatingProgress = if (state.lastEndedTime != null && state.eatingTargetSeconds != null && state.eatingTargetSeconds > 0) {
                    (state.eatingElapsedSeconds.toFloat() / state.eatingTargetSeconds.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val secondaryReadout = if (state.lastEndedTime != null && state.eatingTargetSeconds != null && state.eatingTargetSeconds > 0) {
                    "${(eatingProgress * 100f).roundToInt()}%"
                } else null

                TimerScreenBody(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    isFasting = false,
                    plan = state.selectedPlan,
                    currentStreak = state.currentStreak,
                    progressFraction = eatingProgress,
                    mainTimeText = if (state.lastEndedTime != null) formatHMS(state.eatingElapsedSeconds) else "00:00:00",
                    subLabel = if (state.lastEndedTime != null) stringResource(R.string.eating_elapsed_label) else stringResource(R.string.ready_to_fast),
                    secondaryReadout = secondaryReadout,
                    phasePillText = stringResource(R.string.eating_window_label),
                    phaseIconRes = R.drawable.ic_ft_eating,
                    isGoalReached = false,
                    elapsedHours = 0.0,
                    leftCardLabel = stringResource(R.string.last_ended_label),
                    leftCardValue = state.lastEndedTime?.let { formatShortClock(it) } ?: "—",
                    leftCardEditable = false,
                    rightCardLabel = stringResource(R.string.suggested_next_label),
                    rightCardValue = if (state.lastEndedTime != null && state.eatingTargetSeconds != null) {
                        formatSmartClock(state.lastEndedTime.plusSeconds(state.eatingTargetSeconds))
                    } else "—",
                    selectedMilestoneHours = null,
                    onPlanPillClick = { showPlanSheet = true },
                    onPhasePillClick = { showTimelineSheet = true },
                    onRingTap = {},
                    onMilestoneTap = {},
                    onLeftCardClick = {},
                    onPrimaryAction = {
                        val id = state.selectedPlan?.id ?: state.plans.firstOrNull()?.id ?: 1L
                        viewModel.onStartFasting(id, 0L)
                    },
                    onSecondaryAction = {
                        isAdjustingNewFast = true
                        showStartTimeSheet = true
                    }
                )
            }
            is HomeUiState.ActiveFasting -> {
                val p = state.progress
                val displaySeconds = if (p.isGoalReached || showElapsedMode) {
                    p.elapsedTimeSeconds
                } else {
                    p.remainingTimeSeconds
                }
                val subLabel = when {
                    p.isGoalReached -> stringResource(R.string.goal_reached_badge, formatHM(p.overtimeSeconds))
                    showElapsedMode -> stringResource(R.string.elapsed_label)
                    else -> stringResource(R.string.remaining_label)
                }
                val secondaryReadout = when {
                    p.isGoalReached -> "100%"
                    showElapsedMode -> stringResource(
                        R.string.remaining_compact_percent,
                        formatHM(p.remainingTimeSeconds),
                        p.progressPercent
                    )
                    else -> stringResource(
                        R.string.elapsed_compact_percent,
                        formatHM(p.elapsedTimeSeconds),
                        p.progressPercent
                    )
                }
                val phaseIconRes = if (p.isGoalReached) {
                    R.drawable.ic_ft_goal_reached
                } else {
                    FastingVisuals.phaseIconRes(p.phaseMilestone)
                }
                val phaseTitleRes = FastingVisuals.phaseTitleRes(p.phaseMilestone)

                TimerScreenBody(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    isFasting = true,
                    plan = state.selectedPlan,
                    currentStreak = state.currentStreak,
                    progressFraction = (p.progressPercent / 100f).coerceIn(0f, 1f),
                    mainTimeText = formatHMS(displaySeconds),
                    subLabel = subLabel,
                    secondaryReadout = secondaryReadout,
                    phasePillText = stringResource(phaseTitleRes),
                    phaseIconRes = phaseIconRes,
                    isGoalReached = p.isGoalReached,
                    elapsedHours = p.elapsedTimeSeconds / 3600.0,
                    leftCardLabel = stringResource(R.string.started_at_label),
                    leftCardValue = formatSmartClock(p.startTime),
                    leftCardEditable = true,
                    rightCardLabel = stringResource(R.string.target_end_label),
                    rightCardValue = formatSmartClock(p.expectedEndTime),
                    selectedMilestoneHours = selectedMilestoneHours,
                    onPlanPillClick = { showPlanSheet = true },
                    onPhasePillClick = { showTimelineSheet = true },
                    onRingTap = {
                        if (!p.isGoalReached) {
                            showElapsedMode = !showElapsedMode
                        }
                    },
                    onRingLongPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        sharePeekPayload = ShareCardBuilder.inProgress(
                            progress = p,
                            plan = state.selectedPlan,
                            currentStreak = state.currentStreak
                        )
                    },
                    onMilestoneTap = { hrs ->
                        selectedMilestoneHours = if (selectedMilestoneHours == hrs) null else hrs
                    },
                    onLeftCardClick = {
                        isAdjustingNewFast = false
                        showStartTimeSheet = true
                    },
                    onPrimaryAction = { showEndFastSheet = true },
                    onSecondaryAction = null
                )
            }
        }
    }

    // 1. Grouped Plan Management BottomSheet (supports switching both in Idle & mid-fast)
    if (showPlanSheet) {
        val plans = when (val s = uiState) {
            is HomeUiState.Idle -> s.plans
            is HomeUiState.ActiveFasting -> s.plans
            else -> emptyList()
        }
        val selectedId = when (val s = uiState) {
            is HomeUiState.Idle -> s.selectedPlan?.id
            is HomeUiState.ActiveFasting -> s.selectedPlan?.id
            else -> null
        }
        val activePlanId = (uiState as? HomeUiState.ActiveFasting)?.selectedPlan?.id

        PlanManagementSheet(
            plans = plans,
            selectedPlanId = selectedId,
            activePlanId = activePlanId,
            onSelectPlan = { plan ->
                viewModel.onSelectPlan(plan)
                showPlanSheet = false
            },
            onCreateClick = {
                showPlanSheet = false
                showCreatePlanDialog = true
            },
            onDeleteClick = { plan ->
                pendingDeletePlan = plan
            },
            onDismiss = { showPlanSheet = false }
        )
    }

    if (showCreatePlanDialog) {
        CreatePlanDialog(
            onDismiss = { showCreatePlanDialog = false },
            onCreate = { name, fastingHours, eatingHours ->
                viewModel.onCreatePlan(name, fastingHours, eatingHours)
                showCreatePlanDialog = false
            }
        )
    }

    pendingDeletePlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { pendingDeletePlan = null },
            title = { Text(stringResource(R.string.delete_plan_title)) },
            text = { Text(stringResource(R.string.delete_plan_message, plan.name)) },
            confirmButton = {
                TextButton(onClick = {
                    plan.id?.let { viewModel.onDeletePlan(it) }
                    pendingDeletePlan = null
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePlan = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // 2. Metabolic Timeline Sheet (0h -> 72h)
    if (showTimelineSheet) {
        val activeProgress = (uiState as? HomeUiState.ActiveFasting)?.progress
        MetabolicTimelineSheet(
            elapsedSeconds = activeProgress?.elapsedTimeSeconds,
            onDismiss = { showTimelineSheet = false }
        )
    }

    // 3. Start Time Adjust Sheet (Quick Chips + M3 Date/Time Picker)
    if (showStartTimeSheet) {
        val currentStart = (uiState as? HomeUiState.ActiveFasting)?.progress?.startTime ?: Instant.now()
        val selectedPlanId = when (val s = uiState) {
            is HomeUiState.Idle -> s.selectedPlan?.id ?: s.plans.firstOrNull()?.id ?: 1L
            is HomeUiState.ActiveFasting -> s.selectedPlan?.id ?: 1L
            else -> 1L
        }
        StartTimeAdjustSheet(
            initialInstant = currentStart,
            onQuickOffsetSelected = { offsetMinutes ->
                showStartTimeSheet = false
                if (isAdjustingNewFast) {
                    viewModel.onStartFasting(selectedPlanId, offsetMinutes)
                } else {
                    viewModel.onUpdateActiveStartTime(Instant.now().minusSeconds(offsetMinutes * 60L))
                }
            },
            onExactInstantSelected = { instant ->
                showStartTimeSheet = false
                if (isAdjustingNewFast) {
                    viewModel.onStartFastingAt(selectedPlanId, instant)
                } else {
                    viewModel.onUpdateActiveStartTime(instant)
                }
            },
            onDismiss = { showStartTimeSheet = false }
        )
    }

    // 4. End Fast Confirmation Sheet (<1h discard guard + optional Vector Mood & Note)
    if (showEndFastSheet) {
        val activeState = uiState as? HomeUiState.ActiveFasting
        if (activeState != null) {
            EndFastConfirmationSheet(
                progress = activeState.progress,
                onConfirmEnd = { endTime, mood, notes ->
                    showEndFastSheet = false
                    viewModel.onEndFasting(endTime = endTime, mood = mood, notes = notes)
                },
                onDismiss = { showEndFastSheet = false }
            )
        } else {
            showEndFastSheet = false
        }
    }

    // 5. Calm Completion Summary Card (duration, highest phase reached, updated streak)
    completionSummary?.let { summary ->
        CompletionSummarySheet(
            summary = summary,
            onShareClick = {
                sharePreviewPayload = summary.toSharePayload()
            },
            onDismiss = {
                completionSummary = null
                viewModel.onCompletionSummaryDismissed(summary)
            }
        )
    }

    // 6. Calm Share Cards Peek Dialog & Preview Sheet (SPEC.md §3.8 Direction A)
    sharePeekPayload?.let { payload ->
        ShareCardPeekDialog(
            payload = payload,
            onDismiss = { sharePeekPayload = null },
            onCustomize = { sharePreviewPayload = it }
        )
    }

    sharePreviewPayload?.let { payload ->
        ShareCardPreviewSheet(
            payload = payload,
            onDismiss = { sharePreviewPayload = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimerScreenBody(
    modifier: Modifier,
    isFasting: Boolean,
    plan: Plan?,
    currentStreak: Int,
    progressFraction: Float,
    mainTimeText: String,
    subLabel: String,
    secondaryReadout: String?,
    phasePillText: String,
    @DrawableRes phaseIconRes: Int,
    isGoalReached: Boolean,
    elapsedHours: Double,
    leftCardLabel: String,
    leftCardValue: String,
    leftCardEditable: Boolean,
    rightCardLabel: String,
    rightCardValue: String,
    selectedMilestoneHours: Int?,
    onPlanPillClick: () -> Unit,
    onPhasePillClick: () -> Unit,
    onRingTap: () -> Unit,
    onRingLongPress: (() -> Unit)? = null,
    onMilestoneTap: (Int) -> Unit,
    onLeftCardClick: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: (() -> Unit)?
) {
    val fastingColors = LocalFastingColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 600),
        label = "ring_progress"
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Plan Pill + Streak Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onPlanPillClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, fastingColors.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isFasting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
                    )
                    Text(
                        text = plan?.name ?: "16:8",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ft_phase_fat_burning),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.streak_days_short, currentStreak),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Clickable Phase Status Pill -> opens 0h..72h Metabolic Timeline Sheet
        val pillTint = when {
            !isFasting -> MaterialTheme.colorScheme.secondary
            isGoalReached -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.primary
        }
        Surface(
            onClick = onPhasePillClick,
            shape = CircleShape,
            color = if (isFasting) fastingColors.fastSoftBg else fastingColors.eatSoftBg
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(phaseIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = pillTint
                )
                Text(
                    text = phasePillText,
                    style = MaterialTheme.typography.labelMedium,
                    color = pillTint,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = pillTint.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Organic Minimal 360° Ring with Clickable Circumference Milestone Nodes & Canvas Halo
        val targetHours = (plan?.fastingHours ?: 16).coerceAtLeast(1)
        val visibleMilestones = remember(isFasting, targetHours) {
            if (!isFasting) emptyList()
            else FastingVisuals.RING_MILESTONES.filter { it.hours <= targetHours }
        }

        val shareActionLabel = stringResource(R.string.share_card_title)
        Box(
            modifier = Modifier
                .size(292.dp)
                .clip(CircleShape)
                .then(
                    if (isFasting && onRingLongPress != null) {
                        Modifier.semantics {
                            customActions = listOf(
                                CustomAccessibilityAction(shareActionLabel) {
                                    onRingLongPress()
                                    true
                                }
                            )
                        }
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    enabled = isFasting,
                    onClick = onRingTap,
                    onLongClick = if (isFasting) onRingLongPress else null
                ),
            contentAlignment = Alignment.Center
        ) {
            val startColor = if (isFasting) fastingColors.fastGradientStart else fastingColors.eatGradientStart
            val endColor = if (isFasting) fastingColors.fastGradientEnd else fastingColors.eatGradientEnd
            val trackColor = fastingColors.ringTrack
            val canvasBg = MaterialTheme.colorScheme.background

            Canvas(modifier = Modifier.size(252.dp)) {
                val strokeWidth = 18.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                if (animatedProgress > 0f) {
                    rotate(degrees = -90f) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(startColor, endColor, startColor)),
                            startAngle = 0f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // Clickable Metabolic Milestone Nodes on the 360° circumference
            // Goal node (hours == targetHours) sits cleanly at exact 12 o'clock (-90°) with a 3dp canvas halo.
            visibleMilestones.forEach { ms ->
                val isGoalNode = ms.hours == targetHours
                val angleDeg = if (isGoalNode) {
                    -90.0
                } else {
                    val fraction = (ms.hours.toFloat() / targetHours.toFloat()).coerceIn(0.06f, 0.94f)
                    fraction * 360.0 - 90.0
                }
                val angleRad = Math.toRadians(angleDeg)
                val radiusDp = 117f // (252 - 18) / 2
                val xDp = (radiusDp * cos(angleRad)).toFloat()
                val yDp = (radiusDp * sin(angleRad)).toFloat()
                val unlocked = elapsedHours >= ms.hours
                val isSelected = selectedMilestoneHours == ms.hours

                val badgeAccent = when {
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiary
                    unlocked -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val badgeBg = when {
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiaryContainer
                    unlocked -> MaterialTheme.colorScheme.surfaceContainerLow
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }
                val badgeBorder = when {
                    isSelected -> MaterialTheme.colorScheme.onSurface
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiary
                    unlocked -> MaterialTheme.colorScheme.primary
                    else -> fastingColors.cardBorder
                }

                // 3dp canvas-colored outer halo (36dp outer around 30dp node)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (xDp * density).roundToInt(),
                                y = (yDp * density).roundToInt()
                            )
                        }
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(canvasBg),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = { onMilestoneTap(ms.hours) },
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = badgeBg,
                        border = BorderStroke(
                            width = if (unlocked || isSelected) 2.dp else 1.dp,
                            color = badgeBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(
                                    if (isGoalNode && isGoalReached) R.drawable.ic_ft_goal_reached else ms.iconRes
                                ),
                                contentDescription = stringResource(ms.titleRes),
                                modifier = Modifier.size(16.dp),
                                tint = badgeAccent
                            )
                        }
                    }
                }
            }

            // Center Readout (clean, zero permanent "Tap to switch" clutter)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isGoalReached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mainTimeText,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (secondaryReadout != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = secondaryReadout,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isGoalReached) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isGoalReached -> MaterialTheme.colorScheme.tertiary
                            isFasting -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Expandable Metabolic Milestone Explanation Card
        val activeMs = FastingVisuals.RING_MILESTONES.firstOrNull { it.hours == selectedMilestoneHours }
        AnimatedVisibility(visible = activeMs != null && isFasting) {
            activeMs?.let { ms ->
                val unlocked = elapsedHours >= ms.hours
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, fastingColors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(ms.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${ms.hours}h · ${stringResource(ms.titleRes)}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Text(
                                        text = stringResource(if (unlocked) R.string.milestone_unlocked else R.string.milestone_locked),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(ms.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onMilestoneTap(ms.hours) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Start / Target Time Info Pair
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = leftCardEditable, onClick = onLeftCardClick),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, fastingColors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = leftCardLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (leftCardEditable) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = leftCardValue,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, fastingColors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = rightCardLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rightCardValue,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Centered Primary CTA
        if (isFasting) {
            Button(
                onClick = onPrimaryAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(
                    text = stringResource(R.string.end_fast),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Button(
                onClick = onPrimaryAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(R.string.start_fasting),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            onSecondaryAction?.let {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = it) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.adjust_start_time),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetabolicTimelineSheet(
    elapsedSeconds: Long?,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stages = FastingVisuals.ALL_METABOLIC_STAGES
    val elapsedHours = elapsedSeconds?.let { it / 3600.0 }
    val currentIndex = if (elapsedHours != null) {
        stages.indexOfLast { elapsedHours >= it.hours }.coerceAtLeast(0)
    } else -1
    val nextStage = if (elapsedSeconds != null) {
        stages.firstOrNull { it.hours * 3600L > elapsedSeconds }
    } else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.metabolic_timeline_title),
                style = MaterialTheme.typography.titleLarge
            )

            if (elapsedSeconds != null) {
                val bannerText = if (nextStage != null) {
                    val remainingToNext = (nextStage.hours * 3600L - elapsedSeconds).coerceAtLeast(0L)
                    stringResource(
                        R.string.metabolic_next_countdown,
                        stringResource(nextStage.titleRes),
                        formatHM(remainingToNext)
                    )
                } else {
                    stringResource(R.string.metabolic_all_reached)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = fastingColors.fastSoftBg
                ) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            stages.forEachIndexed { idx, stage ->
                val isCurrent = idx == currentIndex
                val isUnlocked = elapsedHours != null && elapsedHours >= stage.hours

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCurrent) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else fastingColors.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(stage.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${stage.hours}h · ${stringResource(stage.titleRes)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (elapsedHours != null) {
                                    val statusText = when {
                                        isCurrent -> stringResource(R.string.metabolic_current_badge)
                                        isUnlocked -> stringResource(R.string.milestone_unlocked)
                                        else -> stringResource(R.string.milestone_locked)
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent || isUnlocked) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrent || isUnlocked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(stage.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompletionSummarySheet(
    summary: CompletionSummary,
    onShareClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (summary.goalReached) MaterialTheme.colorScheme.tertiaryContainer else fastingColors.fastSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            if (summary.goalReached) R.drawable.ic_ft_goal_reached
                            else FastingVisuals.phaseIconRes(summary.highestPhase)
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (summary.goalReached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                }

                // Single subtle frameless discovery anchor (SPEC.md §3.8)
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.share_card_title),
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.completion_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summary.planName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (summary.goalReached) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.completion_goal_reached),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = formatHM(summary.durationSeconds),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, fastingColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.completion_highest_phase),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(FastingVisuals.phaseIconRes(summary.highestPhase)),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(FastingVisuals.phaseTitleRes(summary.highestPhase)),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, fastingColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.completion_streak),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ft_phase_fat_burning),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.streak_days_short, summary.updatedStreak),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.completion_continue),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanManagementSheet(
    plans: List<Plan>,
    selectedPlanId: Long?,
    activePlanId: Long?,
    onSelectPlan: (Plan) -> Unit,
    onCreateClick: () -> Unit,
    onDeleteClick: (Plan) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dailyPresets = plans.filter { it.isDefault && it.eatingHours != null }.sortedBy { it.fastingHours }
    val extendedPresets = plans.filter { it.isDefault && it.eatingHours == null }.sortedBy { it.fastingHours }
    val customPlans = plans.filter { !it.isDefault }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.plans_sheet_title),
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onCreateClick) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.new_custom_plan))
                }
            }

            // Daily Intermittent (2-column grid)
            if (dailyPresets.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.plan_group_daily),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dailyPresets.chunked(2).forEach { rowPlans ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPlans.forEach { plan ->
                                PlanOptionCard(
                                    plan = plan,
                                    isSelected = plan.id == selectedPlanId,
                                    onSelect = { onSelectPlan(plan) },
                                    onDelete = null,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowPlans.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Extended Fasts (24h, 48h, 72h)
            if (extendedPresets.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.plan_group_extended),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    extendedPresets.forEach { plan ->
                        PlanOptionCard(
                            plan = plan,
                            isSelected = plan.id == selectedPlanId,
                            onSelect = { onSelectPlan(plan) },
                            onDelete = null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Custom Plans
            if (customPlans.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.plan_group_custom),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    customPlans.forEach { plan ->
                        val isActivePlan = activePlanId != null && plan.id == activePlanId
                        PlanOptionCard(
                            plan = plan,
                            isSelected = plan.id == selectedPlanId,
                            onSelect = { onSelectPlan(plan) },
                            onDelete = if (isActivePlan) null else { { onDeleteClick(plan) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanOptionCard(
    plan: Plan,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val fastingColors = LocalFastingColors.current
    Surface(
        onClick = onSelect,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else fastingColors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (plan.eatingHours != null) {
                        stringResource(R.string.plan_daily_desc, plan.fastingHours, plan.eatingHours)
                    } else {
                        stringResource(R.string.plan_extended_desc, plan.fastingHours)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartTimeAdjustSheet(
    initialInstant: Instant,
    onQuickOffsetSelected: (Long) -> Unit,
    onExactInstantSelected: (Instant) -> Unit,
    onDismiss: () -> Unit
) {
    var showDateTimePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.adjust_start_sheet_title),
                style = MaterialTheme.typography.titleLarge
            )

            val quickOptions = listOf(
                0L to R.string.quick_now,
                30L to R.string.quick_30m_ago,
                60L to R.string.quick_1h_ago,
                120L to R.string.quick_2h_ago
            )
            quickOptions.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { (mins, labelRes) ->
                        OutlinedButton(
                            onClick = { onQuickOffsetSelected(mins) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(labelRes))
                        }
                    }
                }
            }

            Button(
                onClick = { showDateTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.pick_exact_time))
            }
        }
    }

    if (showDateTimePicker) {
        DateTimePickerFlow(
            initialInstant = initialInstant,
            onConfirm = { picked ->
                showDateTimePicker = false
                onExactInstantSelected(picked)
            },
            onDismiss = { showDateTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EndFastConfirmationSheet(
    progress: com.fastingtracker.domain.usecase.statistics.FastingProgress,
    onConfirmEnd: (Instant, Int?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    var endTime by remember { mutableStateOf(Instant.now()) }
    var showEndPicker by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }

    val elapsedSeconds = Duration.between(progress.startTime, endTime).seconds.coerceAtLeast(0L)
    val isUnderOneHour = elapsedSeconds < EndFastingUseCase.MIN_SAVE_SECONDS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isUnderOneHour) {
                Text(
                    text = stringResource(R.string.end_fast_short_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = stringResource(R.string.end_fast_short_desc, formatHM(elapsedSeconds)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.keep_fasting))
                    }
                    Button(
                        onClick = { onConfirmEnd(endTime, null, null) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.discard_fast))
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.end_fast_confirm_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = formatHM(elapsedSeconds),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                // Editable End Time Row
                Surface(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.end_time_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = formatSmartClock(endTime),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Optional 5 Organic Minimal Vector Mood Chips
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.mood_optional_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FastingVisuals.MOOD_OPTIONS.forEach { moodOption ->
                            val selected = selectedMood == moodOption.value
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedMood = if (selected) null else moodOption.value }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(moodOption.iconRes),
                                    contentDescription = stringResource(moodOption.labelRes),
                                    modifier = Modifier.size(22.dp),
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(moodOption.labelRes),
                                    fontSize = 10.sp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Optional 1-line note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text(stringResource(R.string.note_optional_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = { onConfirmEnd(endTime, selectedMood, note.ifBlank { null }) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.save_fast))
                    }
                }
            }
        }
    }

    if (showEndPicker) {
        DateTimePickerFlow(
            initialInstant = endTime,
            onConfirm = { picked ->
                endTime = picked
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }
}

@Composable
private fun CreatePlanDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, fastingHours: Int, eatingHours: Int?) -> Unit
) {
    var planName by remember { mutableStateOf("") }
    var fastingHours by remember { mutableStateOf("16") }
    var eatingHours by remember { mutableStateOf("8") }
    var isExtended by remember { mutableStateOf(false) }

    val fh = fastingHours.toIntOrNull()
    val eh = if (isExtended) null else eatingHours.toIntOrNull()
    val eatingValid = isExtended || eatingHours.isBlank() || (eh != null && eh in 0..24)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_plan_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = planName,
                    onValueChange = { planName = it },
                    label = { Text(stringResource(R.string.plan_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fastingHours,
                    onValueChange = { fastingHours = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.fasting_hours_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isExtended) {
                    OutlinedTextField(
                        value = eatingHours,
                        onValueChange = { eatingHours = it.filter(Char::isDigit) },
                        label = { Text(stringResource(R.string.eating_hours_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isExtended = !isExtended }
                ) {
                    Checkbox(checked = isExtended, onCheckedChange = { isExtended = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.extended_fast_checkbox), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val f = fh ?: 16
                    onCreate(planName, f, eh)
                },
                enabled = planName.trim().length in 1..50 && fh != null && fh in 1..72 && eatingValid
            ) {
                Text(stringResource(R.string.create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

private fun formatHMS(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val r = s % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, r)
}

private fun formatHM(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    return "${h}h ${m}m"
}

private fun formatShortClock(instant: Instant): String {
    return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
}

@Composable
private fun formatSmartClock(instant: Instant): String {
    val zone = ZoneId.systemDefault()
    val zdt = instant.atZone(zone)
    val today = LocalDate.now(zone)
    val clock = zdt.format(DateTimeFormatter.ofPattern("HH:mm"))
    return when (zdt.toLocalDate()) {
        today -> clock
        today.plusDays(1) -> stringResource(R.string.tomorrow_prefix, clock)
        today.minusDays(1) -> stringResource(R.string.yesterday_prefix, clock)
        else -> zdt.format(DateTimeFormatter.ofPattern("MM/dd HH:mm"))
    }
}
