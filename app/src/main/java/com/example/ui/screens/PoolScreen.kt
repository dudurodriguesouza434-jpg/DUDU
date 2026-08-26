package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CryptoMarketData
import com.example.data.model.MiningPool
import com.example.data.model.PoolWalletData
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricStatBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkCard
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
fun PoolScreen(
    poolData: PoolWalletData,
    marketData: CryptoMarketData,
    supportedPools: List<MiningPool>,
    onQueryWallet: (poolId: String, wallet: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPoolId by remember { mutableStateOf("supportxmr") }
    var walletInput by remember {
        mutableStateOf("48edfHu7V9Z84YzzMa6fUueoXZ6whngHAHgVCZeEs4GLS4LTD55fd355mnLJaR7m9g437NNDLkWq2423MhGLnJaK8g8x1iB")
    }
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // Pool Selector & Wallet Input Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "MINING POOL TRACKER",
                        subtitle = "Inspect wallet hashrates, worker nodes, and unpaid earnings",
                        badgeText = "STRATUM API"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "SELECT POOL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        supportedPools.forEach { pool ->
                            val isSelected = pool.id == selectedPoolId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) HighDensityPurpleContainer else DarkSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) HighDensityPurple else DarkCardBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedPoolId = pool.id }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = pool.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) HighDensityPurpleText else TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "MONERO (XMR) WALLET ADDRESS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = walletInput,
                        onValueChange = { walletInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_address_input"),
                        placeholder = { Text("Enter 95-char XMR address (4... or 8...)", color = TextMuted, fontSize = 12.sp) },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = TextPrimary
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPurple,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        ),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val clip = clipboardManager.getText()
                                    if (clip != null && clip.text.isNotBlank()) {
                                        walletInput = clip.text.trim()
                                    }
                                },
                                modifier = Modifier.testTag("paste_wallet_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste Address",
                                    tint = HighDensityPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                walletInput = "48edfHu7V9Z84YzzMa6fUueoXZ6whngHAHgVCZeEs4GLS4LTD55fd355mnLJaR7m9g437NNDLkWq2423MhGLnJaK8g8x1iB"
                                onQueryWallet(selectedPoolId, walletInput)
                            },
                            modifier = Modifier.weight(1f).testTag("sample_wallet_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HighDensityPurple)
                        ) {
                            Text("Sample Wallet", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onQueryWallet(selectedPoolId, walletInput) },
                            modifier = Modifier.weight(1f).testTag("query_pool_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPurple)
                        ) {
                            if (poolData.isQuerying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check Pool", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Live Pool Telemetry Cards
        item {
            CyberCard(glowEffect = poolData.currentHashrate > 0) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(
                            title = "POOL HASHRATE & SHARES",
                            badgeText = poolData.poolName
                        )
                        StatusBadge(
                            label = if (poolData.currentHashrate > 0) "MINING" else "IDLE",
                            isActive = poolData.currentHashrate > 0,
                            activeColor = NeonGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricStatBox(
                            title = "Current Hash",
                            value = "${poolData.currentHashrate.toInt()} H/s",
                            subtitle = "Real-time pool rate",
                            accentColor = HighDensityPurple,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatBox(
                            title = "24h Avg Hash",
                            value = "${poolData.averageHashrate24h.toInt()} H/s",
                            subtitle = "Calculated payout rate",
                            accentColor = MoneroOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricStatBox(
                            title = "Valid Shares",
                            value = String.format(Locale.US, "%,d", poolData.validShares),
                            subtitle = "${poolData.invalidShares} invalid",
                            accentColor = NeonGreen,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatBox(
                            title = "Total Paid",
                            value = String.format(Locale.US, "%.4f XMR", poolData.totalPaidXmr),
                            subtitle = String.format(Locale.US, "≈ $%.2f USD", poolData.totalPaidXmr * marketData.xmrUsd),
                            accentColor = HighDensityPurpleText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Payout Progress & Pending Balance Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "PAYOUT PROGRESS",
                        badgeText = "THRESHOLD: ${poolData.payoutThresholdXmr} XMR"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val progress = (poolData.pendingBalanceXmr / poolData.payoutThresholdXmr.coerceAtLeast(0.001)).toFloat().coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "PENDING BALANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            Text(
                                text = String.format(Locale.US, "%.5f XMR", poolData.pendingBalanceXmr),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityPurpleText,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "≈ $%.2f USD", poolData.pendingBalanceXmr * marketData.xmrUsd),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = HighDensityPurple,
                        trackColor = DarkSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}% towards threshold",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = if (poolData.estimatedPayoutHours > 0) "Est: ~${poolData.estimatedPayoutHours.toInt()}h remaining" else "Calculating...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityPurple
                        )
                    }
                }
            }
        }

        // Active Workers List
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "ACTIVE POOL WORKERS",
                        subtitle = "Online Rigs: ${poolData.activeWorkers.count { it.isOnline }}",
                        badgeText = "${poolData.activeWorkers.size} TOTAL"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (poolData.activeWorkers.isEmpty()) {
                        Text(
                            text = "No active workers detected on this wallet address.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            poolData.activeWorkers.forEach { worker ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DarkSurface)
                                        .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (worker.isOnline) NeonGreen else NeonRed)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = worker.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Last share: ${worker.lastShareTime}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${worker.hashrate.toInt()} H/s",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = HighDensityPurpleText,
                                        fontFamily = FontFamily.Monospace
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
