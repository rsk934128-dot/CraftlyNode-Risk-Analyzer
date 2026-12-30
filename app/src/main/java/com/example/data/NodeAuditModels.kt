package com.example.data

import kotlin.math.roundToInt

enum class AppTab {
  HOME,
  ARCHITECTURE,
  CHECKLIST,
  CALCULATOR,
  TOOLS,
}

enum class ToolsSection(val labelBn: String) {
  DIAGNOSTICS("ডায়াগনস্টিকস"),
  PLATFORMS("প্ল্যাটফর্ম"),
  BACKUP("ব্যাকআপ"),
  GUIDE("গাইড"),
  GLOSSARY("শব্দকোষ"),
}

enum class RiskSeverity(val labelBn: String) {
  CRITICAL("অতি উচ্চ"),
  HIGH("উচ্চ"),
  MEDIUM("মাঝারি"),
}

enum class CheckStatus(val labelBn: String) {
  PENDING("যাচাই বাকি"),
  VERIFIED("যাচাইকৃত"),
  FLAGGED("ঝুঁকিপূর্ণ"),
  NOT_APPLICABLE("প্রযোজ্য নয়"),
}

enum class CheckStatusFilter(val labelBn: String) {
  ALL("সব"),
  PENDING("বাকি"),
  VERIFIED("যাচাইকৃত"),
  FLAGGED("ঝুঁকিপূর্ণ"),
  NOT_APPLICABLE("N/A"),
}

enum class NodeHealth(val labelBn: String) {
  HEALTHY("স্বাভাবিক"),
  STRAGGLER("Straggler"),
  DROPPED("ড্রপআউট"),
}

enum class DecisionVerdict(val labelBn: String, val detailBn: String) {
  PROCEED_CAUTIOUSLY(
    labelBn = "সতর্কভাবে বিবেচনাযোগ্য",
    detailBn = "মূল ঝুঁকিগুলো যাচাইকৃত এবং খরচ নিয়ন্ত্রণের মধ্যে আছে।",
  ),
  HOLD_AND_VERIFY(
    labelBn = "আরও যাচাই প্রয়োজন",
    detailBn = "পাইলটে যুক্ত হওয়ার আগে বাকি প্রশ্ন ও খরচ ব্রেক-ইভেন নিশ্চিত করুন।",
  ),
  HIGH_RISK_AVOID(
    labelBn = "উচ্চ ঝুঁকি — এড়িয়ে চলুন",
    detailBn = "একাধিক ঝুঁকি চিহ্নিত অথবা নিট মাসিক ক্ষতি বড়।",
  ),
}

enum class NetworkProfile(
  val labelBn: String,
  val latencyMs: Int,
  val tickDelayMs: Long,
  val tokenSpeedEst: Float,
) {
  FIBER("ফাইবার", 18, 520L, 8.4f),
  RESIDENTIAL_WIFI("আবাসিক Wi-Fi", 65, 840L, 3.1f),
  SLOW_CONGESTED("ধীর সংযোগ", 210, 1420L, 0.9f),
}

enum class CurrencyMode(
  val symbol: String,
  val labelBn: String,
  val defaultRate: Float,
  val defaultDepreciation: Float,
  val maxRate: Float,
  val minRate: Float,
  val maxPayout: Float,
  val maxDepreciation: Float,
) {
  BDT("৳", "টাকা (BDT)", 9.5f, 450f, 25f, 3f, 10000f, 3000f),
  USD("$", "ডলার (USD)", 0.14f, 4.0f, 0.60f, 0.04f, 100f, 30f),
}

enum class HardwarePreset(val labelBn: String, val watts: Float) {
  MINI_PC("মিনি পিসি (45W)", 45f),
  LAPTOP("ল্যাপটপ (65W)", 65f),
  OFFICE_PC("অফিস পিসি (150W)", 150f),
  GAMING_PC("গেমিং পিসি (350W)", 350f),
  WORKSTATION("ওয়ার্কস্টেশন (500W)", 500f),
}

data class ProfileTemplate(
  val id: String,
  val labelBn: String,
  val defaultName: String,
  val platformName: String,
  val hardwareLabel: String,
  val defaultWatts: Float,
)

val defaultProfileTemplates =
  listOf(
    ProfileTemplate(
      id = "craftly",
      labelBn = "Craftly Robot",
      defaultName = "Craftly Robot পাইলট",
      platformName = "Craftly Robot",
      hardwareLabel = "অফিস পিসি (150W)",
      defaultWatts = 150f,
    ),
    ProfileTemplate(
      id = "petals",
      labelBn = "Petals (OSS)",
      defaultName = "Petals সোয়ার্ম নোড",
      platformName = "Petals",
      hardwareLabel = "গেমিং পিসি (350W)",
      defaultWatts = 350f,
    ),
    ProfileTemplate(
      id = "hivemind",
      labelBn = "Hivemind (DHT)",
      defaultName = "Hivemind প্রাইভেট ক্লাস্টার",
      platformName = "Hivemind",
      hardwareLabel = "ওয়ার্কস্টেশন (500W)",
      defaultWatts = 500f,
    ),
    ProfileTemplate(
      id = "custom",
      labelBn = "কাস্টম",
      defaultName = "নতুন প্ল্যাটফর্ম অডিট",
      platformName = "Custom P2P AI",
      hardwareLabel = "ল্যাপটপ (65W)",
      defaultWatts = 65f,
    ),
  )

data class VulnerabilitySpec(
  val id: String,
  val titleBn: String,
  val shortTitleBn: String,
  val englishTag: String,
  val severity: RiskSeverity,
  val summaryBn: String,
  val deepDiveBn: String,
  val metricHighlight: String,
  val metricLabelBn: String,
  val mitigationPointsBn: List<String>,
)

data class ChecklistCategory(
  val id: String,
  val indexNumber: Int,
  val titleBn: String,
  val englishTag: String,
  val items: List<ChecklistItem>,
)

data class ChecklistItem(
  val id: String,
  val categoryId: String,
  val questionBn: String,
  val guidanceBn: String,
  val severityWeight: Int,
  val isCustom: Boolean = false,
)

data class AuditSnapshot(
  val id: String,
  val timestampMs: Long,
  val readinessPercent: Int,
  val verifiedCount: Int,
  val flaggedCount: Int,
  val naCount: Int,
  val monthlyTotalCost: Float,
  val netMonthlyBalance: Float,
  val verdict: DecisionVerdict,
  val note: String = "",
)

data class OpenSourceAlternative(
  val name: String,
  val taglineBn: String,
  val licenseOrType: String,
  val strengthsBn: List<String>,
  val limitationsBn: List<String>,
)

data class DeviceDiagnosticsSnapshot(
  val batteryLevelPercent: Int = 0,
  val batteryTempC: Float = 0f,
  val isCharging: Boolean = false,
  val batteryHealthBn: String = "অজানা",
  val totalRamMb: Long = 0L,
  val availableRamMb: Long = 0L,
  val cpuCores: Int = 0,
  val cpuArch: String = "",
  val storageFreeGb: Float = 0f,
  val storageTotalGb: Float = 0f,
  val androidVersion: String = "",
  val deviceModel: String = "",
  val networkTypeBn: String = "অফলাইন",
  val timestampMs: Long = System.currentTimeMillis(),
) {
  val ramUsedPercent: Int
    get() =
      if (totalRamMb <= 0L) 0
      else (((totalRamMb - availableRamMb).toFloat() / totalRamMb.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

  val storageUsedPercent: Int
    get() =
      if (storageTotalGb <= 0.1f) 0
      else (((storageTotalGb - storageFreeGb) / storageTotalGb) * 100f).roundToInt().coerceIn(0, 100)
}

data class NetworkProbeResult(
  val host: String,
  val port: Int = 443,
  val samplesMs: List<Int> = emptyList(),
  val avgMs: Int = 0,
  val minMs: Int = 0,
  val maxMs: Int = 0,
  val jitterMs: Int = 0,
  val packetLossPercent: Int = 0,
  val timestampMs: Long = System.currentTimeMillis(),
  val errorBn: String? = null,
)

data class CalculatorState(
  val watts: Float = 150f,
  val dailyHours: Float = 8f,
  val electricityRate: Float = 9.5f,
  val monthlyPayout: Float = 0f,
  val currency: CurrencyMode = CurrencyMode.BDT,
  val includeDepreciation: Boolean = false,
  val monthlyDepreciation: Float = 450f,
  val useTieredSlab: Boolean = false,
  val householdBaseUnits: Float = 150f,
) {
  val monthlyKwh: Float
    get() = (watts * dailyHours * 30f) / 1000f

  val tieredBreakdown: com.example.util.TieredTariffBreakdown
    get() = com.example.util.BangladeshTariffHelper.computeIncremental(householdBaseUnits, monthlyKwh)

  val monthlyElectricityCost: Float
    get() =
      if (useTieredSlab && currency == CurrencyMode.BDT) tieredBreakdown.incrementalNodeCost
      else monthlyKwh * electricityRate

  val effectiveRatePerKwh: Float
    get() =
      if (useTieredSlab && currency == CurrencyMode.BDT) tieredBreakdown.effectiveNodeRate
      else electricityRate

  val activeDepreciationCost: Float
    get() = if (includeDepreciation) monthlyDepreciation.coerceAtLeast(0f) else 0f

  val monthlyTotalCost: Float
    get() = monthlyElectricityCost + activeDepreciationCost

  val annualElectricityCost: Float
    get() = monthlyElectricityCost * 12f

  val annualTotalCost: Float
    get() = monthlyTotalCost * 12f

  val netMonthlyBalance: Float
    get() = monthlyPayout - monthlyTotalCost

  val annualNetBalance: Float
    get() = netMonthlyBalance * 12f

  val costPerHour: Float
    get() = (watts / 1000f) * effectiveRatePerKwh

  val breakEvenMonthlyPayout: Float
    get() = monthlyTotalCost

  val breakEvenElectricityRate: Float?
    get() {
      if (monthlyKwh <= 0.01f) return null
      val availableForPower = monthlyPayout - activeDepreciationCost
      if (availableForPower <= 0f) return 0f
      return availableForPower / monthlyKwh
    }

  val roiPercent: Int?
    get() {
      if (monthlyTotalCost <= 0.01f) return null
      return (((monthlyPayout - monthlyTotalCost) / monthlyTotalCost) * 100f).roundToInt()
    }

  val cumulativeCostSeries: List<Float>
    get() = (1..12).map { it * monthlyTotalCost }

  val cumulativePayoutSeries: List<Float>
    get() = (1..12).map { it * monthlyPayout }

  val thermalLoadScore: Int
    get() {
      val wattFactor = ((watts - 40f) / 560f).coerceIn(0f, 1f)
      val hourFactor = (dailyHours / 24f).coerceIn(0f, 1f)
      return ((wattFactor * 0.55f + hourFactor * 0.45f) * 100f).toInt().coerceIn(5, 100)
    }

  val thermalLabelBn: String
    get() =
      when {
        thermalLoadScore >= 72 -> "উচ্চ থার্মাল চাপ"
        thermalLoadScore >= 42 -> "মাঝারি লোড"
        else -> "সহনীয় লোড"
      }
}

data class AuditProfile(
  val id: String = "default_craftly",
  val name: String = "Craftly Robot পাইলট",
  val platformName: String = "Craftly Robot",
  val hardwareLabel: String = "অফিস পিসি (150W)",
  val createdAtMs: Long = System.currentTimeMillis(),
  val checkStatuses: Map<String, CheckStatus> =
    NodeAuditContent.allChecklistItems.associate { it.id to CheckStatus.PENDING },
  val categoryNotes: Map<String, String> = emptyMap(),
  val categoryWeights: Map<String, Float> = emptyMap(),
  val customChecklistItems: List<ChecklistItem> = emptyList(),
  val evidencePaths: Map<String, List<String>> = emptyMap(),
  val snapshots: List<AuditSnapshot> = emptyList(),
  val calculator: CalculatorState = CalculatorState(),
) {
  val allItems: List<ChecklistItem>
    get() = NodeAuditContent.allChecklistItems + customChecklistItems

  fun itemsForCategory(categoryId: String): List<ChecklistItem> {
    val base = NodeAuditContent.checklistCategories.firstOrNull { it.id == categoryId }?.items.orEmpty()
    val custom = customChecklistItems.filter { it.categoryId == categoryId }
    return base + custom
  }

  fun categoryMultiplier(categoryId: String): Float =
    (categoryWeights[categoryId] ?: 1.0f).coerceIn(0.5f, 2.0f)

  val totalItemsCount: Int
    get() = allItems.size

  val verifiedCount: Int
    get() = allItems.count { checkStatuses[it.id] == CheckStatus.VERIFIED }

  val flaggedCount: Int
    get() = allItems.count { checkStatuses[it.id] == CheckStatus.FLAGGED }

  val naCount: Int
    get() = allItems.count { checkStatuses[it.id] == CheckStatus.NOT_APPLICABLE }

  val pendingCount: Int
    get() = totalItemsCount - verifiedCount - flaggedCount - naCount

  val readinessPercent: Int
    get() {
      val applicable =
        allItems.filter { (checkStatuses[it.id] ?: CheckStatus.PENDING) != CheckStatus.NOT_APPLICABLE }
      if (applicable.isEmpty()) return 100
      val totalWeight = applicable.sumOf { (it.severityWeight * categoryMultiplier(it.categoryId)).toDouble() }
      if (totalWeight <= 0.0) return 0
      val earnedWeight =
        applicable.sumOf { item ->
          if (checkStatuses[item.id] == CheckStatus.VERIFIED) {
            (item.severityWeight * categoryMultiplier(item.categoryId)).toDouble()
          } else {
            0.0
          }
        }
      return ((earnedWeight / totalWeight) * 100.0).roundToInt().coerceIn(0, 100)
    }

  val verdict: DecisionVerdict
    get() =
      when {
        flaggedCount >= 2 || (readinessPercent < 30 && flaggedCount >= 1) ||
          (calculator.monthlyPayout > 0f && calculator.netMonthlyBalance < -calculator.monthlyTotalCost * 0.5f) ->
          DecisionVerdict.HIGH_RISK_AVOID
        readinessPercent >= 75 && flaggedCount == 0 && calculator.netMonthlyBalance >= 0f ->
          DecisionVerdict.PROCEED_CAUTIOUSLY
        readinessPercent >= 80 && flaggedCount == 0 ->
          DecisionVerdict.PROCEED_CAUTIOUSLY
        else -> DecisionVerdict.HOLD_AND_VERIFY
      }

  /** Normalized 5-axis profile scores (0f..1f) for visual radar comparison. */
  fun radarAxes(): List<Float> {
    val readiness = readinessPercent / 100f
    val costEfficiency =
      if (calculator.monthlyTotalCost <= 0f) 1f
      else (1f - (calculator.monthlyTotalCost / (if (calculator.currency == CurrencyMode.USD) 50f else 5000f))).coerceIn(0.1f, 1f)
    val thermalSafety = (1f - (calculator.thermalLoadScore / 100f)).coerceIn(0.05f, 1f)
    val completion =
      if (totalItemsCount == 0) 0f
      else ((totalItemsCount - pendingCount).toFloat() / totalItemsCount.toFloat()).coerceIn(0f, 1f)
    val riskFreedom = (1f - (flaggedCount * 0.25f)).coerceIn(0f, 1f)
    return listOf(readiness, costEfficiency, thermalSafety, completion, riskFreedom)
  }

  val readinessLabelBn: String
    get() =
      when {
        flaggedCount >= 2 || readinessPercent < 35 -> "উচ্চ ঝুঁকি — যুক্ত হওয়ার আগে যাচাই করুন"
        readinessPercent < 80 -> "আংশিক প্রস্তুত — সতর্কতার সাথে দেখুন"
        else -> "মূল ঝুঁকিগুলো যাচাই সম্পন্ন"
      }
}

data class PipelineSimulationState(
  val isRunning: Boolean = true,
  val layerCount: Int = 4,
  val activeStage: Int = 0,
  val progressInStage: Float = 0f,
  val networkProfile: NetworkProfile = NetworkProfile.RESIDENTIAL_WIFI,
  val measuredLatencyOverrideMs: Int? = null,
  val nodeStates: List<NodeHealth> = List(6) { NodeHealth.HEALTHY },
  val hasBackupFailover: Boolean = false,
  val stalledCycles: Int = 0,
  val completedJobs: Int = 0,
  val restartedJobs: Int = 0,
  val failoverSaves: Int = 0,
  val totalLostMs: Long = 0L,
  val latencyHistoryMs: List<Int> = List(16) { 65 },
  val lastEventMessageBn: String = "লেয়ার ১ → লেয়ার ৪ পাইপলাইন স্বাভাবিকভাবে চলছে",
) {
  val baseLatencyMs: Int
    get() = measuredLatencyOverrideMs ?: networkProfile.latencyMs

  val baseTickDelayMs: Long
    get() =
      measuredLatencyOverrideMs?.let { (it * 6L + 380L).coerceIn(360L, 1800L) }
        ?: networkProfile.tickDelayMs

  val activeNodeStates: List<NodeHealth>
    get() = nodeStates.take(layerCount)

  val stragglerCount: Int
    get() = activeNodeStates.count { it == NodeHealth.STRAGGLER }

  val droppedCount: Int
    get() = activeNodeStates.count { it == NodeHealth.DROPPED }

  val averageLatencyMs: Int
    get() = if (latencyHistoryMs.isEmpty()) baseLatencyMs else latencyHistoryMs.average().roundToInt()

  val effectiveTokPerSec: Float
    get() {
      val base =
        measuredLatencyOverrideMs?.let { lat ->
          (180f / lat.coerceAtLeast(15)).coerceIn(0.6f, 9.5f)
        } ?: networkProfile.tokenSpeedEst
      val layerPenalty = (4f / layerCount.coerceAtLeast(1)).coerceIn(0.6f, 1.2f)
      val stragglerPenalty = if (stragglerCount > 0) 1f / (1f + stragglerCount * 0.9f) else 1f
      val dropPenalty =
        when {
          droppedCount == 0 -> 1f
          hasBackupFailover -> 0.72f
          else -> 0.15f
        }
      return (base * layerPenalty * stragglerPenalty * dropPenalty).coerceAtLeast(0.1f)
    }

  val efficiencyPercent: Int
    get() {
      val totalAttempts = completedJobs + restartedJobs
      if (totalAttempts == 0) {
        return when {
          droppedCount > 0 && !hasBackupFailover -> 20
          stragglerCount > 0 -> (78 - stragglerCount * 16).coerceAtLeast(25)
          else -> 98
        }
      }
      return ((completedJobs.toFloat() / totalAttempts.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }
}
