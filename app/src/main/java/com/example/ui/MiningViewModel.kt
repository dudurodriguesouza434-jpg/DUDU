package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RigDatabase
import com.example.data.model.CpuDatabase
import com.example.data.model.CpuHardwarePreset
import com.example.data.model.CryptoMarketData
import com.example.data.model.GeneratorOptions
import com.example.data.model.MiningPool
import com.example.data.model.PoolWalletData
import com.example.data.model.ProfitCalculationResult
import com.example.data.model.RigEntity
import com.example.data.model.RigTelemetry
import com.example.data.repository.MiningRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class NavigationTab(val title: String) {
    DASHBOARD("Rig Telemetry"),
    POOLS("Pool Tracker"),
    CALCULATOR("Profit Calc"),
    GENERATOR("Config Gen"),
    BENCHMARK("Benchmark")
}

data class BenchmarkState(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val currentHashrateHps: Double = 0.0,
    val testedThreads: Int = 8,
    val memoryBandwidthGbps: Double = 0.0,
    val latencyNs: Double = 0.0,
    val finalScore: Int = 0,
    val isComplete: Boolean = false,
    val logs: List<String> = emptyList()
)

class MiningViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MiningRepository

    val allRigs: StateFlow<List<RigEntity>>

    private val _selectedRig = MutableStateFlow<RigEntity?>(null)
    val selectedRig: StateFlow<RigEntity?> = _selectedRig.asStateFlow()

    private val _telemetry = MutableStateFlow(RigTelemetry())
    val telemetry: StateFlow<RigTelemetry> = _telemetry.asStateFlow()

    private val _marketData = MutableStateFlow(CryptoMarketData())
    val marketData: StateFlow<CryptoMarketData> = _marketData.asStateFlow()

    private val _poolData = MutableStateFlow(PoolWalletData())
    val poolData: StateFlow<PoolWalletData> = _poolData.asStateFlow()

    private val _selectedTab = MutableStateFlow(NavigationTab.DASHBOARD)
    val selectedTab: StateFlow<NavigationTab> = _selectedTab.asStateFlow()

    // Calculator State
    private val _selectedPreset = MutableStateFlow<CpuHardwarePreset>(CpuDatabase.presets[0])
    val selectedPreset: StateFlow<CpuHardwarePreset> = _selectedPreset.asStateFlow()

    private val _calcHashrateInput = MutableStateFlow("23500")
    val calcHashrateInput: StateFlow<String> = _calcHashrateInput.asStateFlow()

    private val _calcPowerInput = MutableStateFlow("170")
    val calcPowerInput: StateFlow<String> = _calcPowerInput.asStateFlow()

    private val _calcElectricityCostInput = MutableStateFlow("0.10")
    val calcElectricityCostInput: StateFlow<String> = _calcElectricityCostInput.asStateFlow()

    private val _profitResult = MutableStateFlow<ProfitCalculationResult?>(null)
    val profitResult: StateFlow<ProfitCalculationResult?> = _profitResult.asStateFlow()

    // Config Generator State
    private val _generatorOptions = MutableStateFlow(GeneratorOptions())
    val generatorOptions: StateFlow<GeneratorOptions> = _generatorOptions.asStateFlow()

    // Benchmark State
    private val _benchmarkState = MutableStateFlow(BenchmarkState())
    val benchmarkState: StateFlow<BenchmarkState> = _benchmarkState.asStateFlow()

    // UI Dialog State
    private val _isRigManagerOpen = MutableStateFlow(false)
    val isRigManagerOpen: StateFlow<Boolean> = _isRigManagerOpen.asStateFlow()

    private var pollingJob: Job? = null
    private var benchmarkJob: Job? = null

    init {
        val database = RigDatabase.getDatabase(application)
        repository = MiningRepository(database.rigDao())
        allRigs = repository.allRigs.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            emptyList()
        )

        // Select default or first rig when available
        viewModelScope.launch {
            allRigs.collect { rigs ->
                if (_selectedRig.value == null && rigs.isNotEmpty()) {
                    val defaultRig = rigs.find { it.isDefault } ?: rigs.first()
                    selectRig(defaultRig)
                }
            }
        }

        // Fetch market price
        viewModelScope.launch {
            _marketData.value = repository.fetchMarketData()
            recalculateProfit()
        }

        // Initialize pool query with standard sample or active wallet
        queryPoolWallet("supportxmr", "48edfHu7V9Z84YzzMa6fUueoXZ6whngHAHgVCZeEs4GLS4LTD55fd355mnLJaR7m9g437NNDLkWq2423MhGLnJaK8g8x1iB")
    }

    fun selectTab(tab: NavigationTab) {
        _selectedTab.value = tab
    }

    fun setRigManagerOpen(open: Boolean) {
        _isRigManagerOpen.value = open
    }

    fun selectRig(rig: RigEntity) {
        _selectedRig.value = rig
        restartPolling()
    }

    fun saveRig(name: String, host: String, port: Int, token: String, isDemo: Boolean, isDefault: Boolean) {
        viewModelScope.launch {
            val entity = RigEntity(
                name = name.trim(),
                host = host.trim(),
                port = port,
                bearerToken = token.trim(),
                isDemo = isDemo,
                isDefault = isDefault
            )
            val newId = repository.saveRig(entity)
            if (isDefault) {
                repository.setDefaultRig(newId)
            }
            _selectedRig.value = entity.copy(id = newId)
            restartPolling()
        }
    }

    fun deleteRig(rig: RigEntity) {
        viewModelScope.launch {
            repository.deleteRig(rig)
            if (_selectedRig.value?.id == rig.id) {
                _selectedRig.value = null
            }
        }
    }

    private fun restartPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                val rig = _selectedRig.value
                if (rig != null) {
                    val telemetryData = repository.fetchRigTelemetry(rig)
                    _telemetry.value = telemetryData
                }
                delay(3000L)
            }
        }
    }

    fun triggerRefresh() {
        viewModelScope.launch {
            _selectedRig.value?.let { rig ->
                _telemetry.value = repository.fetchRigTelemetry(rig)
            }
            _marketData.value = repository.fetchMarketData()
            recalculateProfit()
        }
    }

    fun getSupportedPools(): List<MiningPool> = repository.supportedPools

    fun queryPoolWallet(poolId: String, walletAddress: String) {
        viewModelScope.launch {
            _poolData.value = _poolData.value.copy(isQuerying = true)
            val res = repository.queryPool(poolId, walletAddress)
            _poolData.value = res.copy(isQuerying = false)
        }
    }

    // Profit Calculator Actions
    fun selectCpuPreset(preset: CpuHardwarePreset) {
        _selectedPreset.value = preset
        _calcHashrateInput.value = preset.defaultHashrateHps.toInt().toString()
        _calcPowerInput.value = preset.powerWatts.toInt().toString()
        recalculateProfit()
    }

    fun updateCalcHashrate(hps: String) {
        _calcHashrateInput.value = hps
        recalculateProfit()
    }

    fun updateCalcPower(watts: String) {
        _calcPowerInput.value = watts
        recalculateProfit()
    }

    fun updateCalcElectricityCost(cost: String) {
        _calcElectricityCostInput.value = cost
        recalculateProfit()
    }

    private fun recalculateProfit() {
        val hps = _calcHashrateInput.value.toDoubleOrNull() ?: 0.0
        val watts = _calcPowerInput.value.toDoubleOrNull() ?: 0.0
        val cost = _calcElectricityCostInput.value.toDoubleOrNull() ?: 0.10
        _profitResult.value = repository.calculateProfitability(
            hashrateHps = hps,
            powerWatts = watts,
            electricityCostPerKwh = cost,
            marketData = _marketData.value
        )
    }

    // Config Generator Actions
    fun updateGeneratorOptions(newOptions: GeneratorOptions) {
        _generatorOptions.value = newOptions
    }

    fun generateConfigJson(): String {
        val opt = _generatorOptions.value
        val root = JSONObject()
        root.put("autosave", true)
        root.put("cpu", JSONObject().apply {
            put("enabled", true)
            put("huge-pages", opt.enableHugePages)
            put("huge-pages-jit", opt.enableHugePages)
            put("hw-aes", null)
            put("priority", opt.priority)
            put("memory-pool", true)
            put("yield", true)
            put("max-threads-hint", opt.maxCpuUsagePercent)
            put("asm", true)
            put("argon2-impl", null)
            put("astrobwt-max-threads", 0)
            put("cn-heavy/0", false)
            put("randomx", JSONObject().apply {
                put("init", -1)
                put("init-avx2", -1)
                put("mode", "auto")
                put("1gb-pages", opt.enable1GbPages)
                put("rdmsr", opt.enableMsrMod)
                put("wrmsr", opt.enableMsrMod)
                put("cache_qos", false)
            })
        })

        root.put("opencl", JSONObject().apply { put("enabled", false) })
        root.put("cuda", JSONObject().apply { put("enabled", false) })

        val poolArray = JSONArray()
        val poolObj = JSONObject().apply {
            put("algo", if (opt.coinOrAlgo == "monero") null else opt.coinOrAlgo)
            put("coin", if (opt.coinOrAlgo == "monero") "monero" else null)
            put("url", opt.poolUrl)
            put("user", opt.walletAddress)
            put("pass", "${opt.workerName}:${opt.password}")
            put("rig-id", opt.workerName)
            put("nicehash", false)
            put("keepalive", true)
            put("enabled", true)
            put("tls", opt.useTls)
            put("tls-fingerprint", null)
            put("daemon", false)
            put("socks5", null)
            put("self-select", null)
            put("submit-to-origin", false)
        }
        poolArray.put(poolObj)
        root.put("pools", poolArray)

        root.put("http", JSONObject().apply {
            put("enabled", opt.enableHttpApi)
            put("host", "0.0.0.0")
            put("port", opt.httpPort)
            put("access-token", if (opt.httpAccessToken.isNotBlank()) opt.httpAccessToken else null)
            put("restricted", opt.httpRestricted)
        })

        root.put("donate-level", opt.donateLevel)
        root.put("donate-over-proxy", 1)
        root.put("log-file", null)
        root.put("print-time", 60)
        root.put("retries", 5)
        root.put("retry-pause", 5)

        return root.toString(2)
    }

    fun generateCliCommand(): String {
        val opt = _generatorOptions.value
        val sb = StringBuilder("./xmrig")
        sb.append(" -o ${opt.poolUrl}")
        sb.append(" -u ${opt.walletAddress}")
        sb.append(" -p ${opt.workerName}:${opt.password}")
        sb.append(" --rig-id=${opt.workerName}")
        if (opt.coinOrAlgo == "monero") {
            sb.append(" --coin=monero")
        } else {
            sb.append(" -a ${opt.coinOrAlgo}")
        }
        if (opt.useTls) sb.append(" --tls")
        sb.append(" --donate-level=${opt.donateLevel}")
        if (opt.enableHttpApi) {
            sb.append(" --http-host=0.0.0.0 --http-port=${opt.httpPort}")
            if (opt.httpAccessToken.isNotBlank()) {
                sb.append(" --http-access-token=${opt.httpAccessToken}")
            }
        }
        if (opt.enable1GbPages) sb.append(" --randomx-1gb-pages")
        if (!opt.enableMsrMod) sb.append(" --randomx-no-rdmsr")
        return sb.toString()
    }

    // Benchmark Simulator
    fun startBenchmark(threadCount: Int) {
        if (_benchmarkState.value.isRunning) return
        benchmarkJob?.cancel()
        benchmarkJob = viewModelScope.launch {
            _benchmarkState.value = BenchmarkState(
                isRunning = true,
                progress = 0.05f,
                currentHashrateHps = 0.0,
                testedThreads = threadCount,
                logs = listOf("Initializing RandomX virtual machine context...", "Allocating 2080 MB scratchpad memory...")
            )
            delay(800L)

            val maxHps = threadCount * 750.0 + (threadCount * 80.0)
            val totalSteps = 10
            for (step in 1..totalSteps) {
                delay(600L)
                val currentProgress = step / totalSteps.toFloat()
                val currentHps = (maxHps * currentProgress) + (kotlin.random.Random.nextDouble() * 120.0 - 60.0)
                val bandwidth = 28.5 + (step * 2.8)
                val latency = 68.0 - (step * 2.5)

                _benchmarkState.value = _benchmarkState.value.copy(
                    progress = currentProgress,
                    currentHashrateHps = currentHps,
                    memoryBandwidthGbps = bandwidth,
                    latencyNs = latency,
                    logs = _benchmarkState.value.logs + "Testing thread set [0..${step * threadCount / totalSteps}] -> ${currentHps.toInt()} H/s (L3 hit rate: 98.4%)"
                )
            }

            val finalScore = (maxHps * 1.08).toInt()
            _benchmarkState.value = _benchmarkState.value.copy(
                isRunning = false,
                isComplete = true,
                progress = 1.0f,
                finalScore = finalScore,
                logs = _benchmarkState.value.logs + "Benchmark finished successfully! Score: $finalScore H/s. Power efficiency rating: A+"
            )
        }
    }

    fun stopBenchmark() {
        benchmarkJob?.cancel()
        _benchmarkState.value = _benchmarkState.value.copy(isRunning = false)
    }
}
