package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FormulaItem
import com.example.ui.components.CompactTag
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.FormulaText
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseSoftBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MistakesScreen(
    mistakes: List<FormulaItem>,
    onStartMistakesTraining: () -> Unit,
    onMarkResolved: (String) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.mode_mistakes_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = if (mistakes.isEmpty()) {
                            "Здесь собираются формулы, в которых были промахи"
                        } else {
                            "Сохранено карточек: ${mistakes.size}. Верный ответ в тренировке автоматически уберёт формулу из списка."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }

            if (mistakes.isEmpty()) {
                item {
                    EmptyPlaceholderCard(
                        title = stringResource(R.string.empty_mistakes_title),
                        description = stringResource(R.string.empty_mistakes_desc),
                        action = {
                            Button(
                                onClick = onGoHome,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanAccent,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_mistakes_go_home"),
                            ) {
                                Text(text = "К тренировкам", fontWeight = FontWeight.Bold)
                            }
                        },
                    )
                }
            } else {
                item {
                    Button(
                        onClick = onStartMistakesTraining,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("mistakes_practice_now_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseError,
                            contentColor = ObsidianBg,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Разобрать все (${mistakes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                items(mistakes, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.4f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CompactTag(
                                        text = item.grade.shortLabel,
                                        color = RoseError,
                                        backgroundColor = RoseSoftBg,
                                    )
                                    CompactTag(
                                        text = item.topic,
                                        color = TextSecondary,
                                        backgroundColor = ObsidianBg,
                                    )
                                }
                                IconButton(
                                    onClick = { onMarkResolved(item.id) },
                                    modifier = Modifier.testTag("resolve_mistake_${item.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Отметить изученным",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ObsidianBg)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .horizontalScroll(rememberScrollState()),
                                contentAlignment = Alignment.Center,
                            ) {
                                FormulaText(
                                    formula = item.correctFormula,
                                    fontSize = 22.sp,
                                    color = CyanAccent,
                                )
                            }

                            CompactTag(
                                text = "${stringResource(R.string.label_si_units)}: ${item.siUnits}",
                                color = CyanAccent,
                                backgroundColor = CyanSoftBg,
                            )

                            Surface(
                                color = AmberSoftBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.28f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = AmberStreak,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = item.commonMistake,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                    )
                                }
                            }

                            Text(
                                text = "Пример: ${item.example}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
