package com.example.data.model

data class CpuHardwarePreset(
    val modelName: String,
    val brand: String, // AMD, Intel, Apple, ARM
    val coreThreads: String,
    val defaultHashrateHps: Double,
    val powerWatts: Double,
    val l3CacheMb: Double,
    val recommendedThreads: Int
)

object CpuDatabase {
    val presets = listOf(
        CpuHardwarePreset("AMD Ryzen 9 7950X", "AMD", "16C / 32T", 23500.0, 170.0, 64.0, 32),
        CpuHardwarePreset("AMD Ryzen 9 7900X", "AMD", "12C / 24T", 18200.0, 140.0, 64.0, 24),
        CpuHardwarePreset("AMD Ryzen 7 7800X3D", "AMD", "8C / 16T", 12400.0, 85.0, 96.0, 16),
        CpuHardwarePreset("AMD Ryzen 9 5950X", "AMD", "16C / 32T", 21800.0, 145.0, 64.0, 32),
        CpuHardwarePreset("AMD Ryzen 9 5900X", "AMD", "12C / 24T", 16800.0, 125.0, 64.0, 24),
        CpuHardwarePreset("AMD Ryzen 7 5800X", "AMD", "8C / 16T", 10200.0, 105.0, 32.0, 16),
        CpuHardwarePreset("AMD Ryzen 5 5600X", "AMD", "6C / 12T", 7800.0, 65.0, 32.0, 12),
        CpuHardwarePreset("AMD Ryzen 5 3600", "AMD", "6C / 12T", 6900.0, 65.0, 32.0, 12),
        CpuHardwarePreset("AMD EPYC 7742 (Dual)", "AMD", "128C / 256T", 88000.0, 450.0, 512.0, 128),
        CpuHardwarePreset("Intel Core i9-14900K", "Intel", "24C / 32T", 15800.0, 240.0, 36.0, 24),
        CpuHardwarePreset("Intel Core i7-14700K", "Intel", "20C / 28T", 13200.0, 200.0, 33.0, 20),
        CpuHardwarePreset("Intel Core i5-14600K", "Intel", "14C / 20T", 9600.0, 140.0, 24.0, 14),
        CpuHardwarePreset("Intel Core i9-13900K", "Intel", "24C / 32T", 15200.0, 230.0, 36.0, 24),
        CpuHardwarePreset("Intel Core i7-12700K", "Intel", "12C / 20T", 10500.0, 160.0, 25.0, 16),
        CpuHardwarePreset("Apple M3 Max", "Apple", "16-Core", 9400.0, 40.0, 48.0, 12),
        CpuHardwarePreset("Apple M2 Pro", "Apple", "12-Core", 6800.0, 32.0, 32.0, 10),
        CpuHardwarePreset("Apple M1 Max", "Apple", "10-Core", 5900.0, 30.0, 24.0, 8),
        CpuHardwarePreset("ARM Cortex-A78 (Android/SBC)", "ARM", "8-Core", 620.0, 8.0, 4.0, 6),
        CpuHardwarePreset("Raspberry Pi 5 (Cortex-A76)", "ARM", "4-Core", 280.0, 6.0, 2.0, 4)
    )
}

data class ProfitCalculationResult(
    val hashrateHps: Double,
    val powerWatts: Double,
    val electricityCostPerKwh: Double,
    val dailyXmr: Double,
    val weeklyXmr: Double,
    val monthlyXmr: Double,
    val dailyRevenueUsd: Double,
    val dailyPowerCostUsd: Double,
    val dailyProfitUsd: Double,
    val monthlyRevenueUsd: Double,
    val monthlyPowerCostUsd: Double,
    val monthlyProfitUsd: Double,
    val hashrateEfficiency: Double // H/W
)
