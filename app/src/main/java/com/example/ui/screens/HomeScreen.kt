package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FormulaItem
import com.example.data.GradeLevel
import com.example.data.TrainingMode
import com.example.ui.PhysicsUiState
import com.example.ui.components.AppBrandHeader
import com.example.ui.components.CompactTag
import com.example.ui.components.FormulaText
import com.example.ui.components.GradeSelectorBar
import com.example.ui.components.TopicFilterRow
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.AmberStreak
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
fun HomeScreen(
    state: PhysicsUiState,
    onSelectGrade: (GradeLevel) -> Unit,
    onSelectTopic: (String?) -> Unit,
    onStartMode: (TrainingMode) -> Unit,
    onOpenMistakes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedFormulaId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AppBrandHeader(
                    streak = state.progress.currentStreak,
                    subtitle = "${state.selectedGrade.fullLabel} · ${state.filteredFormulas.size} формул",
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.label_select_level),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                    GradeSelectorBar(
                        selectedGrade = state.selectedGrade,
                        onSelectGrade = onSelectGrade,
                    )
                    TopicFilterRow(
                        topics = state.availableTopics,
                        selectedTopic = state.selectedTopic,
                        onSelectTopic = onSelectTopic,
                    )
                }
            }

            item {
                StatsStrip(
                    streak = state.progress.currentStreak,
                    accuracy = state.progress.overallAccuracyPercent,
                    solved = state.progress.totalAnswered,
                    mistakes = state.progress.mistakeIds.size,
                )
            }

            item {
                Text(
                    text = "Режимы тренировки",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TrainingModeCard(
                        title = stringResource(R.string.mode_express_title),
                        description = stringResource(R.string.mode_express_desc),
                        badgeText = "10 шт",
                        icon = Icons.Rounded.Bolt,
                        accentColor = CyanAccent,
                        accentBg = CyanSoftBg,
                        isHero = true,
                        testTag = "start_express_button",
                        onClick = { onStartMode(TrainingMode.EXPRESS) },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TrainingModeGridCard(
                            title = stringResource(R.string.mode_choice_title),
                            description = "Тест из 4 вариантов",
                            icon = Icons.Rounded.Quiz,
                            accentColor = EmeraldSuccess,
                            accentBg = EmeraldSoftBg,
                            testTag = "start_choice_button",
                            onClick = { onStartMode(TrainingMode.CHOICE) },
                            modifier = Modifier.weight(1f),
                        )
                        TrainingModeGridCard(
                            title = stringResource(R.string.mode_builder_title),
                            description = "Собери из блоков",
                            icon = Icons.Rounded.Construction,
                            accentColor = VioletBuilder,
                            accentBg = VioletSoftBg,
                            testTag = "start_builder_button",
                            onClick = { onStartMode(TrainingMode.BUILDER) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Work on mistakes card
                    val mistakeCount = state.progress.mistakeIds.size
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (mistakeCount > 0) onStartMode(TrainingMode.MISTAKES)
                                else onOpenMistakes()
                            }
                            .testTag("start_mistakes_button"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (mistakeCount > 0) RoseSoftBg else SlateCard,
                        border = BorderStroke(
                            1.dp,
                            if (mistakeCount > 0) RoseError.copy(alpha = 0.45f) else HairlineBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (mistakeCount > 0) RoseError.copy(alpha = 0.16f) else SlateCardElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (mistakeCount > 0) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = if (mistakeCount > 0) RoseError else EmeraldSuccess,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.mode_mistakes_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = if (mistakeCount > 0) {
                                        "К повторению: $mistakeCount"
                                    } else {
                                        "Ошибок нет — отличная серия!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (mistakeCount > 0) RoseError else TextSecondary,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (mistakeCount > 0) RoseError else TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Формулы по фильтру",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    CompactTag(
                        text = "${state.filteredFormulas.size} шт",
                        color = CyanAccent,
                        backgroundColor = CyanSoftBg,
                    )
                }
            }

            items(state.filteredFormulas, key = { it.id }) { item ->
                FormulaReferenceCard(
                    item = item,
                    hasMistake = item.id in state.progress.mistakeIds,
                    expanded = expandedFormulaId == item.id,
                    onToggle = {
                        expandedFormulaId = if (expandedFormulaId == item.id) null else item.id
                    },
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatsStrip(
    streak: Int,
    accuracy: Int,
    solved: Int,
    mistakes: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatMetric(value = "$streak", label = stringResource(R.string.label_streak), color = AmberStreak)
            VerticalDividerThin()
            StatMetric(value = "$accuracy%", label = stringResource(R.string.label_accuracy), color = CyanAccent)
            VerticalDividerThin()
            StatMetric(value = "$solved", label = stringResource(R.string.label_solved), color = EmeraldSuccess)
            VerticalDividerThin()
            StatMetric(value = "$mistakes", label = "Ошибки", color = if (mistakes > 0) RoseError else TextSecondary)
        }
    }
}

@Composable
private fun VerticalDividerThin() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(HairlineBorder),
    )
}

@Composable
private fun StatMetric(
    value: String,
    label: String,
    color: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun TrainingModeCard(
    title: String,
    description: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    isHero: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val backgroundBrush = if (isHero) {
        Brush.linearGradient(listOf(Color(0xFF132C42), SlateCard))
    } else {
        Brush.linearGradient(listOf(SlateCard, SlateCard))
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .background(backgroundBrush)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    CompactTag(text = badgeText, color = accentColor, backgroundColor = accentBg)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = stringResource(R.string.action_start),
                    tint = ObsidianBg,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun TrainingModeGridCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
fun FormulaReferenceCard(
    item: FormulaItem,
    hasMistake: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (hasMistake) RoseError.copy(alpha = 0.4f) else HairlineBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactTag(
                        text = item.grade.shortLabel,
                        color = CyanAccent,
                        backgroundColor = CyanSoftBg,
                    )
                    Text(
                        text = item.topic,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    if (hasMistake) {
                        CompactTag(
                            text = "ошибка",
                            color = RoseError,
                            backgroundColor = RoseSoftBg,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    FormulaText(
                        formula = item.correctFormula,
                        fontSize = 18.sp,
                        color = CyanAccent,
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(HairlineBorder),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${stringResource(R.string.label_si_units)}: ${item.siUnits}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                        )
                    }
                    Text(
                        text = item.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Пример: ${item.example}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Surface(
                        color = AmberSoftBg,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "Частая ошибка: ${item.commonMistake}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberStreak,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}
