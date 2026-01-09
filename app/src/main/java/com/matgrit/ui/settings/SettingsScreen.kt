package com.matgrit.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.userSettings.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Header
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Test Duration
        TestDurationSetting(
            durationSeconds = settings.testDurationSeconds,
            onDurationChange = { viewModel.updateTestDuration(it) }
        )

        Divider(color = MaterialTheme.colorScheme.outline)

        // Matrix Benchmark Toggle
        MatrixBenchmarkSetting(
            enabled = settings.matrixEnabled,
            onEnabledChange = { viewModel.updateMatrixEnabled(it) }
        )

        Divider(color = MaterialTheme.colorScheme.outline)

        // Operation Mix
        OperationMixSettings(
            addPercent = settings.addPercent,
            subtractPercent = settings.subtractPercent,
            multiplyPercent = settings.multiplyPercent,
            dividePercent = settings.dividePercent,
            matrixPercent = settings.matrixPercent,
            onMixChange = { add, sub, mul, div, mat ->
                viewModel.updateOperationPercents(add, sub, mul, div, mat)
            }
        )

        Divider(color = MaterialTheme.colorScheme.outline)

        // About Section
        AboutSection()
    }
}

@Composable
private fun TestDurationSetting(
    durationSeconds: Int,
    onDurationChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Test Duration",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${durationSeconds}s (${durationSeconds / 60}:${String.format("%02d", durationSeconds % 60)})",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Slider(
            value = durationSeconds.toFloat(),
            onValueChange = { onDurationChange(it.roundToInt()) },
            valueRange = 30f..300f,
            steps = 53, // 30, 60, 90, ..., 300 (every 5 seconds roughly)
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("30s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("5min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MatrixBenchmarkSetting(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Matrix Benchmarks",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Include matrix multiplication questions",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}

@Composable
private fun OperationMixSettings(
    addPercent: Float,
    subtractPercent: Float,
    multiplyPercent: Float,
    dividePercent: Float,
    matrixPercent: Float,
    onMixChange: (Float, Float, Float, Float, Float) -> Unit
) {
    var localAdd by remember(addPercent) { mutableStateOf(addPercent) }
    var localSub by remember(subtractPercent) { mutableStateOf(subtractPercent) }
    var localMul by remember(multiplyPercent) { mutableStateOf(multiplyPercent) }
    var localDiv by remember(dividePercent) { mutableStateOf(dividePercent) }
    var localMat by remember(matrixPercent) { mutableStateOf(matrixPercent) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Operation Mix",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Adjust the frequency of each operation type",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OperationSlider(
            label = "Addition (+)",
            percent = localAdd,
            onPercentChange = {
                localAdd = it
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            }
        )

        OperationSlider(
            label = "Subtraction (−)",
            percent = localSub,
            onPercentChange = {
                localSub = it
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            }
        )

        OperationSlider(
            label = "Multiplication (×)",
            percent = localMul,
            onPercentChange = {
                localMul = it
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            }
        )

        OperationSlider(
            label = "Division (÷)",
            percent = localDiv,
            onPercentChange = {
                localDiv = it
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            }
        )

        OperationSlider(
            label = "Matrix",
            percent = localMat,
            onPercentChange = {
                localMat = it
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            }
        )

        Button(
            onClick = {
                // Reset to defaults
                localAdd = 0.40f
                localSub = 0.20f
                localMul = 0.20f
                localDiv = 0.10f
                localMat = 0.10f
                onMixChange(localAdd, localSub, localMul, localDiv, localMat)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset to Defaults")
        }
    }
}

@Composable
private fun OperationSlider(
    label: String,
    percent: Float,
    onPercentChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${(percent * 100).roundToInt()}%",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Slider(
            value = percent,
            onValueChange = onPercentChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun AboutSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "About",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edge Mental Math Trainer",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "INTOS (Integer Operations Per Second) measures your mental math speed based on the complexity of operations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "The app automatically adjusts difficulty to keep you at the edge of your ability, aiming for ~10% harder than your recent performance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Version 1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
