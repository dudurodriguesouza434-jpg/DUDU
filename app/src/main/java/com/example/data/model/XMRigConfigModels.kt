package com.example.data.model

data class GeneratorOptions(
    val poolUrl: String = "pool.supportxmr.com:3333",
    val walletAddress: String = "48edfHu7V9Z84YzzMa6fUueoXZ6whngHAHgVCZeEs4GLS4LTD55fd355mnLJaR7m9g437NNDLkWq2423MhGLnJaK8g8x1iB",
    val workerName: String = "Rig-01",
    val password: String = "x",
    val useTls: Boolean = true,
    val coinOrAlgo: String = "monero", // monero, rx/0, ghostrider, cn-heavy
    val donateLevel: Int = 1, // %
    val maxCpuUsagePercent: Int = 100,
    val enableHugePages: Boolean = true,
    val enableMsrMod: Boolean = true,
    val enable1GbPages: Boolean = false,
    val enableHttpApi: Boolean = true,
    val httpPort: Int = 38080,
    val httpAccessToken: String = "secretToken123",
    val httpRestricted: Boolean = false,
    val priority: Int = 2 // 1: below normal, 2: normal, 3: above normal
)
