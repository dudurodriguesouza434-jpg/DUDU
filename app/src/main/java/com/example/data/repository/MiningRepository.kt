package com.example.data.repository

import com.example.data.local.RigDao
import com.example.data.model.CoreThreadStatus
import com.example.data.model.CryptoMarketData
import com.example.data.model.MiningPool
import com.example.data.model.PoolWalletData
import com.example.data.model.ProfitCalculationResult
import com.example.data.model.RigEntity
import com.example.data.model.RigTelemetry
import com.example.data.remote.MiningRemoteDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin
import kotlin.random.Random

class MiningRepository(
    private val rigDao: RigDao,
    private val remoteDataSource: MiningRemoteDataSource = MiningRemoteDataSource()
) {

    val allRigs: Flow<List<RigEntity>> = rigDao.getAllRigs()

    private var simulationTick = 0
    private val demoHashHistory = ArrayDeque<Double>(listOf(22800.0, 23100.0, 23450.0, 23200.0, 23600.0, 23550.0, 23780.0, 23620.0))

    val supportedPools = listOf(
        MiningPool("supportxmr", "SupportXMR", "pool.supportxmr.com:3333", 0.6, 0.1, "https://supportxmr.com"),
        MiningPool("moneroocean", "MoneroOcean (Algo Switching)", "gulf.moneroocean.stream:10128", 0.0, 0.003, "https://moneroocean.stream"),
        MiningPool("2miners", "2Miners XMR", "xmr.2miners.com:2222", 1.0, 0.01, "https://2miners.com/xmr-mining-pool"),
        MiningPool("nanopool", "Nanopool Monero", "xmr-us-east1.nanopool.org:14433", 1.0, 0.1, "https://xmr.nanopool.org"),
        MiningPool("hashvault", "HashVault Pro", "pool.hashvault.pro:443", 0.9, 0.05, "https://monero.hashvault.pro"),
        MiningPool("p2pool", "P2Pool (Decentralized / 0% Fee)", "127.0.0.1:3333", 0.0, 0.0001, "https://p2pool.io")
    )

    suspend fun getRigById(id: Long): RigEntity? = rigDao.getRigById(id)

    suspend fun saveRig(rig: RigEntity): Long {
        return if (rig.id == 0L) {
            rigDao.insertRig(rig)
        } else {
            rigDao.updateRig(rig)
            rig.id
        }
    }

    suspend fun deleteRig(rig: RigEntity) = rigDao.deleteRig(rig)

    suspend fun setDefaultRig(id: Long) {
        rigDao.clearDefaultFlags()
        rigDao.setDefaultRig(id)
    }

    suspend fun fetchRigTelemetry(rig: RigEntity): RigTelemetry = withContext(Dispatchers.IO) {
        if (rig.isDemo || rig.host.equals("demo", ignoreCase = true)) {
            return@withContext generateDemoTelemetry(rig.name)
        }
        remoteDataSource.fetchXMRigSummary(rig.host, rig.port, rig.bearerToken)
    }

    suspend fun fetchMarketData(): CryptoMarketData = remoteDataSource.fetchCryptoPrices()

    suspend fun queryPool(poolId: String, walletAddress: String): PoolWalletData =
        remoteDataSource.queryPoolStats(poolId, walletAddress)

    fun calculateProfitability(
        hashrateHps: Double,
        powerWatts: Double,
        electricityCostPerKwh: Double,
        marketData: CryptoMarketData
    ): ProfitCalculationResult {
        val netHashrateHps = marketData.networkHashrateGh * 1e9
        val dailyBlocks = 720.0 // 1 block every 2 minutes = 720 blocks/day
        val blockReward = marketData.blockRewardXmr

        val userFraction = if (netHashrateHps > 0) hashrateHps / netHashrateHps else 0.0
        val dailyXmr = userFraction * dailyBlocks * blockReward
        val weeklyXmr = dailyXmr * 7.0
        val monthlyXmr = dailyXmr * 30.4375

        val dailyRevenueUsd = dailyXmr * marketData.xmrUsd
        val monthlyRevenueUsd = monthlyXmr * marketData.xmrUsd

        val dailyKwh = (powerWatts * 24.0) / 1000.0
        val dailyPowerCostUsd = dailyKwh * electricityCostPerKwh
        val monthlyPowerCostUsd = dailyPowerCostUsd * 30.4375

        val dailyProfitUsd = dailyRevenueUsd - dailyPowerCostUsd
        val monthlyProfitUsd = monthlyRevenueUsd - monthlyPowerCostUsd
        val efficiency = if (powerWatts > 0) hashrateHps / powerWatts else 0.0

        return ProfitCalculationResult(
            hashrateHps = hashrateHps,
            powerWatts = powerWatts,
            electricityCostPerKwh = electricityCostPerKwh,
            dailyXmr = dailyXmr,
            weeklyXmr = weeklyXmr,
            monthlyXmr = monthlyXmr,
            dailyRevenueUsd = dailyRevenueUsd,
            dailyPowerCostUsd = dailyPowerCostUsd,
            dailyProfitUsd = dailyProfitUsd,
            monthlyRevenueUsd = monthlyRevenueUsd,
            monthlyPowerCostUsd = monthlyPowerCostUsd,
            monthlyProfitUsd = monthlyProfitUsd,
            hashrateEfficiency = efficiency
        )
    }

    private fun generateDemoTelemetry(name: String): RigTelemetry {
        simulationTick++
        val baseHps = 23650.0
        val variance = sin(simulationTick * 0.3) * 350.0 + (Random.nextDouble() * 200.0 - 100.0)
        val currentHps = (baseHps + variance).coerceAtLeast(100.0)

        demoHashHistory.addLast(currentHps)
        if (demoHashHistory.size > 20) {
            demoHashHistory.removeFirst()
        }

        val threadCount = 32
        val threads = (0 until threadCount).map { i ->
            val tVar = sin((simulationTick + i) * 0.4) * 25.0
            val tHps = (currentHps / threadCount) + tVar
            CoreThreadStatus(
                threadId = i,
                hashrate = tHps,
                intensity = 1,
                affinity = 1L shl (i % 64),
                temperature = 63f + (i % 4) * 2.1f + (sin((simulationTick + i).toDouble()) * 1.5f).toFloat(),
                loadPercent = 100
            )
        }

        val sharesGood = 1842L + (simulationTick / 3)
        val sharesRejected = 3L
        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

        return RigTelemetry(
            isOnline = true,
            rigName = if (name.isNotBlank()) name else "Ryzen 9 7950X Rig (Demo)",
            version = "6.22.2",
            kind = "CPU (x86_64)",
            cpuModel = "AMD Ryzen 9 7950X 16-Core Processor @ 4.50GHz",
            activeAlgo = "rx/0 (RandomX Monero)",
            hashrate10s = currentHps,
            hashrate60s = baseHps + 80.0,
            hashrate15m = 23420.0,
            hashrateHighest = 24150.0,
            acceptedShares = sharesGood,
            rejectedShares = sharesRejected,
            invalidShares = 0L,
            poolUrl = "pool.supportxmr.com:3333",
            poolPingMs = 24L + (Random.nextLong(6)),
            uptimeSeconds = 345600L + simulationTick * 3,
            hugePages = true,
            msrMod = true,
            memoryUsageMb = 2340,
            cpuTempCelsius = 67.2f + (sin(simulationTick.toDouble()) * 0.8f).toFloat(),
            powerWatts = 168.5f + (sin(simulationTick * 0.5) * 4.0f).toFloat(),
            threads = threads,
            hashrateHistory = demoHashHistory.toList(),
            recentLogs = listOf(
                "[$timeStr] cpu READY (threads $threadCount/32, 100% 2.0MB pages)",
                "[$timeStr] msr register values set successfully (Ryzen Zen4 mod)",
                "[$timeStr] net use pool pool.supportxmr.com:3333 (TLS active, ping 24ms)",
                "[$timeStr] accepted ($sharesGood/$sharesGood) diff 120000 (23ms)",
                "[$timeStr] speed 10s/60s/15m ${currentHps.toInt()} / ${(baseHps + 80).toInt()} / 23420 H/s max 24150 H/s"
            )
        )
    }
}
