package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rigs")
data class RigEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val host: String, // e.g. 192.168.1.100 or xmrig.local or demo
    val port: Int = 38080,
    val bearerToken: String = "",
    val isDemo: Boolean = false,
    val isDefault: Boolean = false
)

data class CoreThreadStatus(
    val threadId: Int,
    val hashrate: Double,
    val intensity: Int,
    val affinity: Long,
    val temperature: Float,
    val loadPercent: Int
)

data class RigTelemetry(
    val isOnline: Boolean = false,
    val rigName: String = "",
    val version: String = "6.22.2",
    val kind: String = "CPU",
    val cpuModel: String = "AMD Ryzen 9 7950X 16-Core Processor",
    val activeAlgo: String = "rx/0 (RandomX)",
    val hashrate10s: Double = 0.0,
    val hashrate60s: Double = 0.0,
    val hashrate15m: Double = 0.0,
    val hashrateHighest: Double = 0.0,
    val acceptedShares: Long = 0,
    val rejectedShares: Long = 0,
    val invalidShares: Long = 0,
    val poolUrl: String = "pool.supportxmr.com:3333",
    val poolPingMs: Long = 28,
    val uptimeSeconds: Long = 0,
    val hugePages: Boolean = true,
    val msrMod: Boolean = true,
    val memoryUsageMb: Int = 2320,
    val cpuTempCelsius: Float = 67.5f,
    val powerWatts: Float = 142.0f,
    val threads: List<CoreThreadStatus> = emptyList(),
    val hashrateHistory: List<Double> = emptyList(),
    val recentLogs: List<String> = emptyList(),
    val errorMessage: String? = null
)
