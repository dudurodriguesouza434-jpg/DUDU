package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BenchmarkState
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricStatBox
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.HighDensityPurple
import com.example.ui.theme.HighDensityPurpleContainer
import com.example.ui.theme.HighDensityPurpleText
import com.example.ui.theme.MoneroOrange
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun BenchmarkScreen(
    benchmarkState: BenchmarkState,
    onStartBenchmark: (threads: Int) -> Unit,
    onStopBenchmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedThreads by remember { mutableIntStateOf(16) }
    val threadOptions = listOf(1, 2, 4, 8, 12, 16, 24, 32)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // Benchmark Setup Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "RANDOMX BENCHMARK SUITE",
                        subtitle = "Measure virtual machine hashing throughput, memory bandwidth & L3 latency",
                        badgeText = "DIAGNOSTIC TEST"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "TEST THREADS ALLOCATION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        threadOptions.forEach { t ->
                            val isSelected = t == selectedThreads
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) HighDensityPurpleContainer else DarkSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) HighDensityPurple else DarkCardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !benchmarkState.isRunning) { selectedThreads = t }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${t}T",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) HighDensityPurpleText else TextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (benchmarkState.isRunning) {
                        Button(
                            onClick = onStopBenchmark,
                            modifier = Modifier.fillMaxWidth().testTag("stop_benchmark_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed)
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Abort Benchmark", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { onStartBenchmark(selectedThreads) },
                            modifier = Modifier.fillMaxWidth().testTag("start_benchmark_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPurple)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Run Benchmark (${selectedThreads} Threads)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Benchmark Progress & Gauges
        if (benchmarkState.isRunning || benchmarkState.isComplete) {
            item {
                CyberCard(glowEffect = benchmarkState.isComplete) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = if (benchmarkState.isComplete) "BENCHMARK RESULTS" else "TEST IN PROGRESS",
                                badgeText = "${benchmarkState.testedThreads} THREADS"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (benchmarkState.isComplete) "FINAL SCORE" else "CURRENT SPEED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                                Text(
                                    text = if (benchmarkState.isComplete) "${benchmarkState.finalScore} H/s" else String.format(Locale.US, "%,.1f H/s", benchmarkState.currentHashrateHps),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (benchmarkState.isComplete) NeonGreen else HighDensityPurpleText,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            if (benchmarkState.isRunning) {
                                CircularProgressIndicator(
                                    progress = { benchmarkState.progress },
                                    modifier = Modifier.size(48.dp),
                                    color = HighDensityPurple,
                                    trackColor = DarkSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { benchmarkState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (benchmarkState.isComplete) NeonGreen else HighDensityPurple,
                            trackColor = DarkSurface
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricStatBox(
                                title = "Memory Bandwidth",
                                value = String.format(Locale.US, "%.1f GB/s", benchmarkState.memoryBandwidthGbps),
                                accentColor = HighDensityPurple,
                                modifier = Modifier.weight(1f)
                            )
                            MetricStatBox(
                                title = "L3 Latency",
                                value = String.format(Locale.US, "%.1f ns", benchmarkState.latencyNs),
                                accentColor = MoneroOrange,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Live Diagnostic Logs
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "BENCHMARK DIAGNOSTIC TERMINAL",
                        badgeText = "RANDOMX VM"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141218))
                            .border(1.dp, Color(0xFF49454F), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            if (benchmarkState.logs.isEmpty()) {
                                item {
                                    Text(
                                        text = "Click 'Run Benchmark' to start CPU stress evaluation.",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            } else {
                                items(benchmarkState.logs) { log ->
                                    Text(
                                        text = "> $log",
                                        fontSize = 11.sp,
                                        color = if (log.contains("finished", ignoreCase = true)) Color(0xFF4ADE80) else Color(0xFFD0BCFF),
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
