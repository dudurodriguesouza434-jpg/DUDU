package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GeneratorOptions
import com.example.ui.components.CyberCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.HighDensityPurple
import com.example.ui.theme.HighDensityPurpleContainer
import com.example.ui.theme.HighDensityPurpleText
import com.example.ui.theme.MoneroOrange
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ConfigGeneratorScreen(
    options: GeneratorOptions,
    onOptionsChange: (GeneratorOptions) -> Unit,
    configJsonText: String,
    cliCommandText: String,
    modifier: Modifier = Modifier
) {
    var outputMode by remember { mutableIntStateOf(0) } // 0: config.json, 1: CLI command
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // Generator Settings Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "XMRIG CONFIG GENERATOR",
                        subtitle = "Generate production-grade config.json or bash launch script",
                        badgeText = "V6.22 COMPATIBLE"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = options.poolUrl,
                        onValueChange = { onOptionsChange(options.copy(poolUrl = it)) },
                        label = { Text("Mining Pool Stratum (URL:Port)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("config_pool_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPurple,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = options.walletAddress,
                        onValueChange = { onOptionsChange(options.copy(walletAddress = it)) },
                        label = { Text("Wallet Address") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("config_wallet_input"),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPurple,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = options.workerName,
                            onValueChange = { onOptionsChange(options.copy(workerName = it)) },
                            label = { Text("Rig ID / Worker") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("config_worker_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPurple,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )
                        OutlinedTextField(
                            value = options.password,
                            onValueChange = { onOptionsChange(options.copy(password = it)) },
                            label = { Text("Password") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.7f).testTag("config_password_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPurple,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Switches for Optimizations
                    ConfigSwitchRow(
                        title = "Enable TLS / SSL Encryption",
                        subtitle = "Encrypted pool stratum handshake",
                        checked = options.useTls,
                        onCheckedChange = { onOptionsChange(options.copy(useTls = it)) }
                    )

                    ConfigSwitchRow(
                        title = "Huge Pages (2MB)",
                        subtitle = "Recommended for +40% RandomX performance",
                        checked = options.enableHugePages,
                        onCheckedChange = { onOptionsChange(options.copy(enableHugePages = it)) }
                    )

                    ConfigSwitchRow(
                        title = "1GB Huge Pages (Linux)",
                        subtitle = "Zero TLB miss memory mapping",
                        checked = options.enable1GbPages,
                        onCheckedChange = { onOptionsChange(options.copy(enable1GbPages = it)) }
                    )

                    ConfigSwitchRow(
                        title = "MSR Register Mod (Zen / Intel)",
                        subtitle = "Applies wrmsr hardware prefetch tweak",
                        checked = options.enableMsrMod,
                        onCheckedChange = { onOptionsChange(options.copy(enableMsrMod = it)) }
                    )

                    ConfigSwitchRow(
                        title = "HTTP Daemon API Server",
                        subtitle = "Allows this app to monitor rig on port ${options.httpPort}",
                        checked = options.enableHttpApi,
                        onCheckedChange = { onOptionsChange(options.copy(enableHttpApi = it)) }
                    )
                }
            }
        }

        // Output Code Card
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Selector Tabs
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkSurface)
                                .padding(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (outputMode == 0) HighDensityPurple else Color.Transparent)
                                    .clickable { outputMode = 0 }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "config.json",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (outputMode == 0) Color.White else TextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (outputMode == 1) HighDensityPurple else Color.Transparent)
                                    .clickable { outputMode = 1 }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "CLI Command",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (outputMode == 1) Color.White else TextSecondary
                                )
                            }
                        }

                        // Actions
                        Row {
                            OutlinedButton(
                                onClick = {
                                    val textToShare = if (outputMode == 0) configJsonText else cliCommandText
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, textToShare)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share XMRig Configuration"))
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(36.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = HighDensityPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Button(
                                onClick = {
                                    val textToCopy = if (outputMode == 0) configJsonText else cliCommandText
                                    clipboardManager.setText(AnnotatedString(textToCopy))
                                    Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("copy_config_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPurple)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val activeCode = if (outputMode == 0) configJsonText else cliCommandText

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141218))
                            .border(1.dp, Color(0xFF49454F), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            item {
                                Text(
                                    text = activeCode,
                                    fontSize = 11.sp,
                                    color = Color(0xFFD0BCFF),
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optimization Tips
        item {
            CyberCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = HighDensityPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RANDOMX OPTIMIZATION CHEAT SHEET",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = HighDensityPurpleText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Linux Hugepages: sudo sysctl -w vm.nr_hugepages=1280\n" +
                                "• Linux 1GB Pages: Add default_hugepagesz=1G to GRUB_CMDLINE_LINUX\n" +
                                "• Windows MSR Mod: Run xmrig.exe as Administrator to enable MSR tweak\n" +
                                "• Memory Speed: Dual-channel or Quad-channel low-latency RAM (CL14/CL16) yields up to +35% hashrate.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun ConfigSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = HighDensityPurple,
                uncheckedTrackColor = DarkSurface
            )
        )
    }
}
