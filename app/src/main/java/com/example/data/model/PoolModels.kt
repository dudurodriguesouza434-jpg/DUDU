package com.example.data.model

data class MiningPool(
    val id: String,
    val name: String,
    val stratumUrl: String,
    val feePercent: Double,
    val payoutThreshold: Double,
    val apiDocUrl: String
)

data class WorkerStat(
    val name: String,
    val hashrate: Double,
    val lastShareTime: String,
    val isOnline: Boolean
)

data class PoolWalletData(
    val walletAddress: String = "",
    val poolName: String = "SupportXMR",
    val currentHashrate: Double = 0.0,
    val averageHashrate24h: Double = 0.0,
    val validShares: Long = 0,
    val invalidShares: Long = 0,
    val pendingBalanceXmr: Double = 0.0,
    val totalPaidXmr: Double = 0.0,
    val payoutThresholdXmr: Double = 0.1,
    val estimatedPayoutHours: Double = 34.5,
    val activeWorkers: List<WorkerStat> = emptyList(),
    val isQuerying: Boolean = false,
    val lastUpdated: Long = 0L,
    val error: String? = null
)

data class CryptoMarketData(
    val xmrUsd: Double = 168.45,
    val xmrBtc: Double = 0.00268,
    val xmrEur: Double = 155.20,
    val change24h: Double = +3.42,
    val networkDifficulty: Double = 345290192834.0,
    val networkHashrateGh: Double = 2.88,
    val blockRewardXmr: Double = 0.60
)
