package com.matgrit.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.component.shapeComponent
import com.patrykandpatrick.vico.compose.component.textComponent
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.chart.values.AxisValuesOverrider
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.ChartEntryModel
import com.patrykandpatrick.vico.core.entry.FloatEntry
import com.matgrit.ui.theme.MatgritBlue
import com.matgrit.ui.theme.MatgritWhite

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        Text(
            text = "Progress",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Current stats card
        StatsCard(
            currentIntos = uiState.currentIntos,
            bestIntos = uiState.bestIntos,
            testCount = uiState.testCount
        )

        // Time range selector
        TimeRangeSelector(
            selectedRange = uiState.timeRange,
            onRangeSelected = { viewModel.setTimeRange(it) }
        )

        // View mode toggle
        ViewModeToggle(
            selectedMode = uiState.viewMode,
            onModeSelected = { viewModel.setViewMode(it) }
        )

        // Chart
        if (uiState.dailyStats.isNotEmpty()) {
            IntosChart(
                stats = uiState.dailyStats,
                viewMode = uiState.viewMode
            )
        } else {
            EmptyStateMessage()
        }
    }
}

@Composable
private fun StatsCard(
    currentIntos: Float,
    bestIntos: Float,
    testCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatColumn(label = "Current INTOS", value = String.format("%.2f", currentIntos))
            StatColumn(label = "Best INTOS", value = String.format("%.2f", bestIntos))
            StatColumn(label = "Total Tests", value = testCount.toString())
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeRangeSelector(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimeRange.values().forEach { range ->
            FilterChip(
                selected = selectedRange == range,
                onClick = { onRangeSelected(range) },
                label = {
                    Text(
                        text = range.label,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewModeToggle(
    selectedMode: ViewMode,
    onModeSelected: (ViewMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ViewMode.values().forEach { mode ->
            FilterChip(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                label = {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        }
    }
}

@Composable
private fun IntosChart(
    stats: List<com.matgrit.data.database.TestSessionDao.DailyStat>,
    viewMode: ViewMode
) {
    // Prepare chart data
    val entries = remember(stats, viewMode) {
        stats.mapIndexed { index, stat ->
            val value = when (viewMode) {
                ViewMode.BEST -> stat.bestIntos
                ViewMode.AVERAGE -> stat.avgIntos
            }
            FloatEntry(index.toFloat(), value)
        }
    }

    val chartEntryModelProducer = remember(entries) {
        ChartEntryModelProducer(entries)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (entries.isNotEmpty()) {
                ProvideChartStyle {
                    Chart(
                        chart = lineChart(
                            axisValuesOverrider = AxisValuesOverrider.fixed(
                                minY = 0f,
                                maxY = entries.maxOfOrNull { it.y }?.times(1.2f) ?: 10f
                            )
                        ),
                        model = chartEntryModelProducer.getModel() as ChartEntryModel,
                        startAxis = rememberStartAxis(
                            label = textComponent(
                                color = MatgritWhite
                            ),
                            guideline = null
                        ),
                        bottomAxis = rememberBottomAxis(
                            label = textComponent(
                                color = MatgritWhite
                            ),
                            guideline = null
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateMessage() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No test data yet.\nComplete a test to see your progress!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
