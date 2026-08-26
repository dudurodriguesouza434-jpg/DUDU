package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CpuDatabase
import com.example.data.model.CpuHardwarePreset
import com.example.data.model.CryptoMarketData
import com.example.data.model.ProfitCalculationResult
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
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    marketData: CryptoMarketData,
    selectedPreset: CpuHardwarePreset,
    hashrateInput: String,
    powerInput: String,
    costInput: String,
    profitResult: ProfitCalculationResult?,
    onSelectPreset: (CpuHardwarePreset) -> Unit,
    onHashrateChange: (String) -> Unit,
    onPowerChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // Live Market Price Header Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(
                            title = "MONERO MARKET METRICS",
                            badgeText = "RANDOMX RX/0"
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (marketData.change24h >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint = if (marketData.change24h >= 0) NeonGreen else NeonRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%+.2f%%", marketData.change24h),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (marketData.change24h >= 0) NeonGreen else NeonRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricStatBox(
                            title = "XMR / USD",
                            value = String.format(Locale.US, "$%.2f", marketData.xmrUsd),
                            subtitle = String.format(Locale.US, "€%.2f EUR", marketData.xmrEur),
                            accentColor = HighDensityPurpleText,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatBox(
                            title = "XMR / BTC",
                            value = String.format(Locale.US, "%.5f", marketData.xmrBtc),
                            subtitle = "Sats ratio",
                            accentColor = MoneroOrange,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatBox(
                            title = "Network Hash",
                            value = String.format(Locale.US, "%.2f GH/s", marketData.networkHashrateGh),
                            subtitle = "Global difficulty",
                            accentColor = HighDensityPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Hardware Presets Selector
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "CPU HARDWARE PRESETS",
                        subtitle = "Select benchmarked processor or input custom hashrate",
                        badgeText = "${CpuDatabase.presets.size} MODELS"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CpuDatabase.presets.forEach { preset ->
                            val isSelected = preset.modelName == selectedPreset.modelName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) HighDensityPurpleContainer else DarkSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) HighDensityPurple else DarkCardBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectPreset(preset) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Column {
                                    Text(
                                        text = preset.modelName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) HighDensityPurpleText else TextPrimary
                                    )
                                    Text(
                                        text = "${preset.defaultHashrateHps.toInt()} H/s • ${preset.powerWatts.toInt()}W",
                                        fontSize = 10.sp,
                                        color = if (isSelected) HighDensityPurple else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Calculator Parameters Form
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "CALCULATOR PARAMETERS",
                        badgeText = "CUSTOM TUNING"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = hashrateInput,
                            onValueChange = onHashrateChange,
                            label = { Text("Hashrate (H/s)") },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("calc_hashrate_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPurple,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )

                        OutlinedTextField(
                            value = powerInput,
                            onValueChange = onPowerChange,
                            label = { Text("Power (Watts)") },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("calc_power_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPurple,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = costInput,
                        onValueChange = onCostChange,
                        label = { Text("Electricity Cost ($ / kWh)") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().testTag("calc_cost_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPurple,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        )
                    )
                }
            }
        }

        // Net Earnings & Profitability Results
        if (profitResult != null) {
            item {
                CyberCard(glowEffect = profitResult.monthlyProfitUsd > 0) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = "ESTIMATED PROFITABILITY",
                                badgeText = String.format(Locale.US, "%.1f H/W EFFICIENCY", profitResult.hashrateEfficiency)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Period Breakdown Table Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfitPeriodCard(
                                period = "DAILY",
                                xmr = profitResult.dailyXmr,
                                revenueUsd = profitResult.dailyRevenueUsd,
                                powerCostUsd = profitResult.dailyPowerCostUsd,
                                profitUsd = profitResult.dailyProfitUsd,
                                modifier = Modifier.weight(1f)
                            )
                            ProfitPeriodCard(
                                period = "MONTHLY",
                                xmr = profitResult.monthlyXmr,
                                revenueUsd = profitResult.monthlyRevenueUsd,
                                powerCostUsd = profitResult.monthlyPowerCostUsd,
                                profitUsd = profitResult.monthlyProfitUsd,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        ProfitPeriodCard(
                            period = "ANNUAL (365 DAYS)",
                            xmr = profitResult.monthlyXmr * 12.0,
                            revenueUsd = profitResult.monthlyRevenueUsd * 12.0,
                            powerCostUsd = profitResult.monthlyPowerCostUsd * 12.0,
                            profitUsd = profitResult.monthlyProfitUsd * 12.0,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun ProfitPeriodCard(
    period: String,
    xmr: Double,
    revenueUsd: Double,
    powerCostUsd: Double,
    profitUsd: Double,
    modifier: Modifier = Modifier
) {
    val isProfitable = profitUsd >= 0
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurface)
            .border(
                1.dp,
                if (isProfitable) DarkCardBorder else NeonRed.copy(alpha = 0.5f),
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = period,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = String.format(Locale.US, "%.5f XMR", xmr),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Revenue", fontSize = 11.sp, color = TextSecondary)
            Text(String.format(Locale.US, "$%.2f", revenueUsd), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Electricity", fontSize = 11.sp, color = TextSecondary)
            Text(String.format(Locale.US, "-$%.2f", powerCostUsd), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = NeonRed)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Net Profit", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                text = String.format(Locale.US, "%s$%.2f", if (isProfitable) "+" else "", profitUsd),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isProfitable) NeonGreen else NeonRed,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
