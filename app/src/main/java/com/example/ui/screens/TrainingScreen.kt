package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExpressCardResult
import com.example.data.TrainingMode
import com.example.ui.BuilderToken
import com.example.ui.TrainingSessionState
import com.example.ui.components.CompactTag
import com.example.ui.components.ErrorReviewCard
import com.example.ui.components.FormulaText
import com.example.ui.components.StreakBadge
import com.example.ui.components.normalizeTokenToFormula
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseSoftBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBuilder
import com.example.ui.theme.VioletSoftBg

@Composable
fun TrainingScreen(
    session: TrainingSessionState,
    streak: Int,
    onSelectChoice: (String) -> Unit,
    onAddToken: (BuilderToken) -> Unit,
    onRemoveToken: (BuilderToken) -> Unit,
    onPopToken: () -> Unit,
    onClearTokens: () -> Unit,
    onSubmitBuilder: () -> Unit,
    onToggleErrorReview: (Boolean) -> Unit,
    onAdvance: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        // Require exiting only via explicit action if user hasn't locked, or allow exiting back to home
        onExit()
    }

    if (session.isFinished) {
        SessionSummaryView(
            mode = session.mode,
            results = session.results,
            onRestart = onRestart,
            onExit = onExit,
            modifier = modifier,
        )
        return
    }

    val item = session.currentItem ?: return
    val progressTarget = (session.currentIndex + if (session.hasAnswered) 1 else 0).toFloat() / session.queue.size.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "session_progress")
    val isLastCard = session.currentIndex >= session.queue.size - 1
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("training_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TextPrimary,
                        )
                    }
                    Column {
                        Text(
                            text = session.mode.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Карточка ${session.currentIndex + 1} из ${session.queue.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
                StreakBadge(streak = streak)
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (session.mode == TrainingMode.MISTAKES) RoseError else CyanAccent,
                trackColor = SlateCardElevated,
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Question card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CompactTag(
                                text = item.grade.shortLabel,
                                color = CyanAccent,
                                backgroundColor = CyanSoftBg,
                            )
                            CompactTag(
                                text = item.topic,
                                color = TextSecondary,
                                backgroundColor = SlateCardElevated,
                            )
                            CompactTag(
                                text = if (session.isBuilderQuestion) "Сборка" else "Выбор",
                                color = if (session.isBuilderQuestion) VioletBuilder else EmeraldSuccess,
                                backgroundColor = if (session.isBuilderQuestion) VioletSoftBg else EmeraldSoftBg,
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent,
                        )
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }
                }

                // Interaction area: Choice vs Builder
                if (session.isBuilderQuestion) {
                    FormulaBuilderSection(
                        availableTokens = session.availableTokens,
                        assembledTokens = session.assembledTokens,
                        hasAnswered = session.hasAnswered,
                        isCorrect = session.isCorrect,
                        onAddToken = onAddToken,
                        onRemoveToken = onRemoveToken,
                        onPopToken = onPopToken,
                        onClearTokens = onClearTokens,
                        onSubmit = onSubmitBuilder,
                    )
                } else {
                    ChoiceOptionsSection(
                        options = session.shuffledOptions,
                        correctFormula = item.correctFormula,
                        selectedOption = session.selectedOption,
                        hasAnswered = session.hasAnswered,
                        onSelectOption = onSelectChoice,
                    )
                }

                // Feedback area
                AnimatedVisibility(
                    visible = session.hasAnswered && session.isCorrect,
                    enter = fadeIn() + expandVertically(),
                ) {
                    CorrectFeedbackCard(
                        formula = item.correctFormula,
                        siUnits = item.siUnits,
                        explanation = item.explanation,
                        isLastCard = isLastCard,
                        onContinue = onAdvance,
                    )
                }

                AnimatedVisibility(
                    visible = session.hasAnswered && !session.isCorrect,
                    enter = fadeIn() + expandVertically(),
                ) {
                    ErrorReviewCard(
                        item = item,
                        isChecked = session.errorReviewChecked,
                        onCheckedChange = onToggleErrorReview,
                        onContinue = onAdvance,
                        isLastCard = isLastCard,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoiceOptionsSection(
    options: List<String>,
    correctFormula: String,
    selectedOption: String?,
    hasAnswered: Boolean,
    onSelectOption: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selectedOption
            val isCorrectOption = option == correctFormula

            val bgColor = when {
                hasAnswered && isCorrectOption -> EmeraldSoftBg
                hasAnswered && isSelected && !isCorrectOption -> RoseSoftBg
                else -> SlateCard
            }
            val borderColor = when {
                hasAnswered && isCorrectOption -> EmeraldSuccess
                hasAnswered && isSelected && !isCorrectOption -> RoseError
                else -> HairlineBorder
            }
            val formulaColor = when {
                hasAnswered && isCorrectOption -> EmeraldSuccess
                hasAnswered && isSelected && !isCorrectOption -> RoseError
                else -> TextPrimary
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !hasAnswered) { onSelectOption(option) }
                    .testTag("choice_option_$index"),
                shape = RoundedCornerShape(18.dp),
                color = bgColor,
                border = BorderStroke(if (hasAnswered && (isCorrectOption || isSelected)) 1.5.dp else 1.dp, borderColor),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(SlateCardElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ('A' + index).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center,
                    ) {
                        FormulaText(
                            formula = option,
                            fontSize = 21.sp,
                            color = formulaColor,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        if (hasAnswered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.cd_check),
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(22.dp),
                            )
                        } else if (hasAnswered && isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = stringResource(R.string.cd_warning),
                                tint = RoseError,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormulaBuilderSection(
    availableTokens: List<BuilderToken>,
    assembledTokens: List<BuilderToken>,
    hasAnswered: Boolean,
    isCorrect: Boolean,
    onAddToken: (BuilderToken) -> Unit,
    onRemoveToken: (BuilderToken) -> Unit,
    onPopToken: () -> Unit,
    onClearTokens: () -> Unit,
    onSubmit: () -> Unit,
) {
    val assembledIds = assembledTokens.map { it.id }.toSet()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Tray label + controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Твоя формула",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPopToken,
                    enabled = !hasAnswered && assembledTokens.isNotEmpty(),
                    modifier = Modifier.testTag("builder_backspace_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_delete_token),
                        tint = if (!hasAnswered && assembledTokens.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onClearTokens,
                    enabled = !hasAnswered && assembledTokens.isNotEmpty(),
                    modifier = Modifier.testTag("builder_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_clear),
                        tint = if (!hasAnswered && assembledTokens.isNotEmpty()) RoseError else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Assembly tray
        val trayBorder = when {
            hasAnswered && isCorrect -> EmeraldSuccess
            hasAnswered && !isCorrect -> RoseError
            assembledTokens.isNotEmpty() -> VioletBuilder.copy(alpha = 0.7f)
            else -> HairlineBorder
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .testTag("builder_tray"),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianBg,
            border = BorderStroke(1.3.dp, trayBorder),
        ) {
            if (assembledTokens.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Нажимай на блоки ниже, чтобы собрать формулу",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    assembledTokens.forEach { token ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !hasAnswered) { onRemoveToken(token) },
                            shape = RoundedCornerShape(12.dp),
                            color = VioletSoftBg,
                            border = BorderStroke(1.dp, VioletBuilder.copy(alpha = 0.65f)),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                FormulaText(
                                    formula = normalizeTokenToFormula(token.text),
                                    fontSize = 19.sp,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Token pool
        Text(
            text = "Блоки величин и знаков",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            availableTokens.forEach { token ->
                val used = token.id in assembledIds
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !hasAnswered && !used) { onAddToken(token) }
                        .testTag("builder_token_${token.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (used) SlateCard.copy(alpha = 0.4f) else SlateCardElevated,
                    border = BorderStroke(
                        1.dp,
                        if (used) HairlineBorder.copy(alpha = 0.4f) else HairlineBorder,
                    ),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        FormulaText(
                            formula = normalizeTokenToFormula(token.text),
                            fontSize = 19.sp,
                            color = if (used) TextSecondary.copy(alpha = 0.35f) else TextPrimary,
                        )
                    }
                }
            }
        }

        if (!hasAnswered) {
            Button(
                onClick = onSubmit,
                enabled = assembledTokens.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(top = 4.dp)
                    .testTag("builder_check_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanAccent,
                    contentColor = ObsidianBg,
                    disabledContainerColor = SlateCardElevated,
                    disabledContentColor = TextSecondary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.action_check),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CorrectFeedbackCard(
    formula: String,
    siUnits: String,
    explanation: String,
    isLastCard: Boolean,
    onContinue: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("correct_feedback_card"),
        shape = RoundedCornerShape(22.dp),
        color = EmeraldSoftBg,
        border = BorderStroke(1.2.dp, EmeraldSuccess.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.cd_check),
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(26.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.correct_badge),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess,
                    )
                    Text(
                        text = "${stringResource(R.string.label_si_units)}: $siUnits",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg.copy(alpha = 0.6f))
                    .padding(12.dp)
                    .horizontalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                FormulaText(formula = formula, fontSize = 22.sp, color = TextPrimary)
            }
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("correct_continue_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSuccess,
                    contentColor = ObsidianBg,
                ),
            ) {
                Text(
                    text = if (isLastCard) stringResource(R.string.action_finish) else stringResource(R.string.action_next),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SessionSummaryView(
    mode: TrainingMode,
    results: List<ExpressCardResult>,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = results.size.coerceAtLeast(1)
    val correctCount = results.count { it.isCorrect }
    val percent = ((correctCount.toFloat() / total) * 100f).toInt()
    val accent = when {
        percent >= 80 -> EmeraldSuccess
        percent >= 50 -> CyanAccent
        else -> RoseError
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = SlateCardElevated,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke,
                                )
                                drawArc(
                                    color = accent,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (correctCount.toFloat() / total),
                                    useCenter = false,
                                    style = stroke,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$correctCount / ${results.size}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                )
                            }
                        }
                        Text(
                            text = when {
                                percent == 100 -> "Безупречно! Все формулы на отлично."
                                percent >= 80 -> "Сильный результат! Продолжай в том же духе."
                                percent >= 50 -> "Хорошая база. Разбери промахи во вкладке «Ошибки»."
                                else -> "Не страшно — повтори формулы в режиме работы над ошибками."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onExit,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("summary_home_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder),
                            ) {
                                Text(text = "На главную", color = TextPrimary)
                            }
                            Button(
                                onClick = onRestart,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("summary_retry_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanAccent,
                                    contentColor = ObsidianBg,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = stringResource(R.string.action_retry), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Итог по карточкам",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
            }

            items(results) { res ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SlateCard,
                    border = BorderStroke(
                        1.dp,
                        if (res.isCorrect) EmeraldSuccess.copy(alpha = 0.35f) else RoseError.copy(alpha = 0.45f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (res.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (res.isCorrect) EmeraldSuccess else RoseError,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${res.item.topic} · СИ: ${res.item.siUnits}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            FormulaText(
                                formula = res.item.correctFormula,
                                fontSize = 16.sp,
                                color = if (res.isCorrect) EmeraldSuccess else CyanAccent,
                            )
                        }
                    }
                }
            }
        }
    }
}
