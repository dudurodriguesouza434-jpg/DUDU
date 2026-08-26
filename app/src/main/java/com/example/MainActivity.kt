package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MiningViewModel
import com.example.ui.NavigationTab
import com.example.ui.dialogs.RigManagerDialog
import com.example.ui.screens.BenchmarkScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConfigGeneratorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PoolScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.HighDensityNavActive
import com.example.ui.theme.HighDensityNavBg
import com.example.ui.theme.HighDensityPurple
import com.example.ui.theme.HighDensityPurpleContainer
import com.example.ui.theme.HighDensityPurpleText
import com.example.ui.theme.MoneroOrange
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: MiningViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MiningViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val selectedRig by viewModel.selectedRig.collectAsState()
    val allRigs by viewModel.allRigs.collectAsState()
    val marketData by viewModel.marketData.collectAsState()
    val poolData by viewModel.poolData.collectAsState()
    val isRigManagerOpen by viewModel.isRigManagerOpen.collectAsState()

    // Calculator states
    val selectedPreset by viewModel.selectedPreset.collectAsState()
    val calcHashrateInput by viewModel.calcHashrateInput.collectAsState()
    val calcPowerInput by viewModel.calcPowerInput.collectAsState()
    val calcElectricityCostInput by viewModel.calcElectricityCostInput.collectAsState()
    val profitResult by viewModel.profitResult.collectAsState()

    // Generator states
    val generatorOptions by viewModel.generatorOptions.collectAsState()

    // Benchmark states
    val benchmarkState by viewModel.benchmarkState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBg,
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                color = DarkBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo & App Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.setRigManagerOpen(true) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(HighDensityPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "XMR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "XMRig",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "MOBILE",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityPurple
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (telemetry.isOnline) NeonGreen else NeonRed)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = selectedRig?.name ?: "No Rig Selected",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Action Controls
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.triggerRefresh() },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(DarkCard)
                                .border(1.dp, DarkCardBorder, CircleShape)
                                .testTag("topbar_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = HighDensityPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(HighDensityPurpleContainer)
                                .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                                .clickable { viewModel.setRigManagerOpen(true) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("open_rig_manager_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Dns,
                                    contentDescription = "Rigs",
                                    tint = HighDensityPurpleText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "RIGS (${allRigs.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityPurpleText
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                containerColor = HighDensityNavBg,
                tonalElevation = 2.dp
            ) {
                NavigationTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val icon = when (tab) {
                        NavigationTab.DASHBOARD -> if (isSelected) Icons.Filled.Speed else Icons.Outlined.Speed
                        NavigationTab.POOLS -> if (isSelected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                        NavigationTab.CALCULATOR -> if (isSelected) Icons.Filled.Calculate else Icons.Outlined.Calculate
                        NavigationTab.GENERATOR -> if (isSelected) Icons.Filled.Code else Icons.Outlined.Code
                        NavigationTab.BENCHMARK -> if (isSelected) Icons.Filled.Memory else Icons.Outlined.Memory
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = when (tab) {
                                    NavigationTab.DASHBOARD -> "Telemetry"
                                    NavigationTab.POOLS -> "Pools"
                                    NavigationTab.CALCULATOR -> "Calc"
                                    NavigationTab.GENERATOR -> "Config"
                                    NavigationTab.BENCHMARK -> "Benchmark"
                                },
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HighDensityPurpleText,
                            selectedTextColor = HighDensityPurpleText,
                            indicatorColor = HighDensityNavActive,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = selectedTab, label = "TabCrossfade") { currentTab ->
                when (currentTab) {
                    NavigationTab.DASHBOARD -> {
                        DashboardScreen(
                            telemetry = telemetry,
                            selectedRig = selectedRig,
                            onRefresh = { viewModel.triggerRefresh() },
                            onOpenRigManager = { viewModel.setRigManagerOpen(true) }
                        )
                    }
                    NavigationTab.POOLS -> {
                        PoolScreen(
                            poolData = poolData,
                            marketData = marketData,
                            supportedPools = viewModel.getSupportedPools(),
                            onQueryWallet = { poolId, wallet -> viewModel.queryPoolWallet(poolId, wallet) }
                        )
                    }
                    NavigationTab.CALCULATOR -> {
                        CalculatorScreen(
                            marketData = marketData,
                            selectedPreset = selectedPreset,
                            hashrateInput = calcHashrateInput,
                            powerInput = calcPowerInput,
                            costInput = calcElectricityCostInput,
                            profitResult = profitResult,
                            onSelectPreset = { viewModel.selectCpuPreset(it) },
                            onHashrateChange = { viewModel.updateCalcHashrate(it) },
                            onPowerChange = { viewModel.updateCalcPower(it) },
                            onCostChange = { viewModel.updateCalcElectricityCost(it) }
                        )
                    }
                    NavigationTab.GENERATOR -> {
                        ConfigGeneratorScreen(
                            options = generatorOptions,
                            onOptionsChange = { viewModel.updateGeneratorOptions(it) },
                            configJsonText = viewModel.generateConfigJson(),
                            cliCommandText = viewModel.generateCliCommand()
                        )
                    }
                    NavigationTab.BENCHMARK -> {
                        BenchmarkScreen(
                            benchmarkState = benchmarkState,
                            onStartBenchmark = { viewModel.startBenchmark(it) },
                            onStopBenchmark = { viewModel.stopBenchmark() }
                        )
                    }
                }
            }

            if (isRigManagerOpen) {
                RigManagerDialog(
                    rigs = allRigs,
                    selectedRig = selectedRig,
                    onSelectRig = { viewModel.selectRig(it) },
                    onSaveRig = { name, host, port, token, isDemo, isDefault ->
                        viewModel.saveRig(name, host, port, token, isDemo, isDefault)
                    },
                    onDeleteRig = { viewModel.deleteRig(it) },
                    onDismiss = { viewModel.setRigManagerOpen(false) }
                )
            }
        }
    }
}
