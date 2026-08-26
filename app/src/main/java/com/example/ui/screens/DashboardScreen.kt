package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RigEntity
import com.example.data.model.RigTelemetry
import com.example.ui.components.CyberCard
import com.example.ui.components.HighDensityHeroCard
import com.example.ui.components.MetricStatBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.SparklineChart
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalContainer
import com.example.ui.theme.CryptoOrange
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.HighDensityNavActive
import com.example.ui.theme.HighDensityPurple
import com.example.ui.theme.HighDensityPurpleBorder
import com.example.ui.theme.HighDensityPurpleContainer
import com.example.ui.theme.HighDensityPurpleText
import com.example.ui.theme.HighDensityTerminalBadge
import com.example.ui.theme.HighDensityTerminalBg
import com.example.ui.theme.HighDensityTerminalBorder
import com.example.ui.theme.HighDensityTerminalText
import com.example.ui.theme.MoneroOrange
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    telemetry: RigTelemetry,
    selectedRig: RigEntity?,
    onRefresh: () -> Unit,
    onOpenRigManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAllLogs by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // High Density Hero Hashrate Card (#EADDFF with #D0BCFF border & #21005D typography)
        item {
            HighDensityHeroCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.65f))
                                    .border(1.dp, Color.White, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (telemetry.isOnline) NeonGreen else NeonRed)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (telemetry.isOnline) "MINING ACTIVE" else "DISCONNECTED",
                                        color = HighDensityPurpleText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                            if (selectedRig?.isDemo == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(HighDensityPurple.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "DEMO",
                                        color = HighDensityPurpleText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${telemetry.version} • ${telemetry.activeAlgo}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = HighDensityPurpleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "REAL-TIME HASHRATE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityPurpleText.copy(alpha = 0.7f),
                        letterSpacing = 1.2.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = String.format(Locale.US, "%,.1f", telemetry.hashrate10s),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = HighDensityPurpleText,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "H/s",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityPurpleText.copy(alpha = 0.8f),
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SparklineChart(
                        data = telemetry.hashrateHistory,
                        lineColor = HighDensityPurple
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Translucent metric sub-cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricHeroPill(
                            title = "60S AVG",
                            value = "${telemetry.hashrate60s.toInt()} H/s",
                            modifier = Modifier.weight(1f)
                        )
                        MetricHeroPill(
                            title = "15M AVG",
                            value = "${telemetry.hashrate15m.toInt()} H/s",
                            modifier = Modifier.weight(1f)
                        )
                        MetricHeroPill(
                            title = "PEAK",
                            value = "${telemetry.hashrateHighest.toInt()} H/s",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Connection Error Card if offline
        if (!telemetry.isOnline && telemetry.errorMessage != null) {
            item {
                CyberCard(borderColor = NeonRed.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Connection warning",
                            tint = NeonRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Unable to connect to daemon",
                                fontWeight = FontWeight.Bold,
                                color = NeonRed,
                                fontSize = 13.sp
                            )
                            Text(
                                text = telemetry.errorMessage ?: "Check IP address and XMRig HTTP API status.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenRigManager,
                            modifier = Modifier.testTag("manage_rigs_error_button")
                        ) {
                            Text("Edit", color = HighDensityPurple, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Hardware Vitals & Share Statistics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Hardware Vitals
                CyberCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = null,
                                tint = if (telemetry.cpuTempCelsius > 75) NeonRed else CryptoOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HARDWARE VITALS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        VitalsDataRow(
                            label = "CPU Temp",
                            value = "${String.format(Locale.US, "%.1f", telemetry.cpuTempCelsius)} °C",
                            valueColor = if (telemetry.cpuTempCelsius > 75) NeonRed else HighDensityPurpleText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VitalsDataRow(
                            label = "Package Power",
                            value = "${telemetry.powerWatts.toInt()} W",
                            valueColor = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VitalsDataRow(
                            label = "Huge Pages",
                            value = if (telemetry.hugePages) "100% OK" else "Disabled",
                            valueColor = if (telemetry.hugePages) NeonGreen else NeonRed
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VitalsDataRow(
                            label = "MSR Mod",
                            value = if (telemetry.msrMod) "Active" else "Off",
                            valueColor = if (telemetry.msrMod) NeonGreen else TextMuted
                        )
                    }
                }

                // Share Statistics
                CyberCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SHARE STATS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        VitalsDataRow(
                            label = "Accepted",
                            value = "${telemetry.acceptedShares}",
                            valueColor = NeonGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VitalsDataRow(
                            label = "Rejected",
                            value = "${telemetry.rejectedShares}",
                            valueColor = if (telemetry.rejectedShares > 0) NeonRed else TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VitalsDataRow(
                            label = "Pool Ping",
                            value = "${telemetry.poolPingMs} ms",
                            valueColor = HighDensityPurple
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val total = (telemetry.acceptedShares + telemetry.rejectedShares).coerceAtLeast(1)
                        val eff = (telemetry.acceptedShares.toDouble() / total) * 100.0
                        VitalsDataRow(
                            label = "Efficiency",
                            value = String.format(Locale.US, "%.1f%%", eff),
                            valueColor = NeonGreen
                        )
                    }
                }
            }
        }

        // Multi-Core Thread Activity Grid
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "CPU THREAD MATRIX",
                        subtitle = "Active Threads: ${telemetry.threads.size} / 32",
                        badgeText = "AFFINITY MAPPED"
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (telemetry.threads.isEmpty()) {
                        Text(
                            text = "No thread telemetry available. Connect to XMRig daemon.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            maxItemsInEachRow = 8
                        ) {
                            telemetry.threads.take(32).forEach { thread ->
                                val threadColor = when {
                                    thread.temperature > 72f -> NeonRed
                                    thread.temperature > 65f -> CryptoOrange
                                    else -> HighDensityPurple
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .width(36.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(threadColor.copy(alpha = 0.08f))
                                        .border(1.dp, threadColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "T${thread.threadId}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = threadColor,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "${thread.hashrate.toInt()}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Diagnostic Console Logs (High Density Dark Terminal Card)
        item {
            TerminalContainer {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = HighDensityTerminalBadge,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RIG EVENT LOGS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Text(
                            text = if (showAllLogs) "COLLAPSE" else "EXPAND",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTerminalBadge,
                            modifier = Modifier
                                .clickable { showAllLogs = !showAllLogs }
                                .padding(4.dp)
                                .testTag("toggle_logs_button")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141218))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val logsToShow = if (showAllLogs) telemetry.recentLogs else telemetry.recentLogs.takeLast(4)
                            if (logsToShow.isEmpty()) {
                                Text(
                                    text = "[DAEMON] Waiting for XMRig log events...",
                                    fontSize = 11.sp,
                                    color = HighDensityTerminalBorder,
                                    fontFamily = FontFamily.Monospace
                                )
                            } else {
                                logsToShow.forEach { logLine ->
                                    val logColor = when {
                                        logLine.contains("accepted", ignoreCase = true) -> Color(0xFF4ADE80)
                                        logLine.contains("speed", ignoreCase = true) -> Color(0xFFFACC15)
                                        logLine.contains("READY", ignoreCase = true) -> Color(0xFF60A5FA)
                                        logLine.contains("error", ignoreCase = true) -> Color(0xFFF87171)
                                        else -> HighDensityTerminalText
                                    }
                                    Text(
                                        text = logLine,
                                        fontSize = 11.sp,
                                        color = logColor,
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

@Composable
private fun MetricHeroPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.5f))
            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityPurpleText.copy(alpha = 0.7f),
            letterSpacing = 0.6.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityPurpleText,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun VitalsDataRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = TextSecondary)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            fontFamily = FontFamily.Monospace
        )
    }
}
