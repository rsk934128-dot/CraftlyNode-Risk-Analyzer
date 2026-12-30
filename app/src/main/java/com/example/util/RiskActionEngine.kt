package com.example.util

import com.example.data.AppTab
import com.example.data.AuditProfile
import com.example.data.CheckStatus
import com.example.data.CurrencyMode
import com.example.data.DeviceDiagnosticsSnapshot
import com.example.data.NetworkProbeResult
import com.example.data.RiskSeverity
import com.example.data.ToolsSection
import java.util.Locale

data class ActionRecommendation(
  val id: String,
  val severity: RiskSeverity,
  val titleBn: String,
  val detailBn: String,
  val actionLabelBn: String,
  val targetTab: AppTab,
  val targetToolsSection: ToolsSection? = null,
)

/**
 * Deterministic 100% offline rule engine returning the Top 3 prioritized risk fixes for the active audit.
 */
object RiskActionEngine {

  fun buildTopActions(
    profile: AuditProfile,
    deviceDiagnostics: DeviceDiagnosticsSnapshot? = null,
    lastProbe: NetworkProbeResult? = null,
    lastBackupTimestampMs: Long = 0L,
  ): List<ActionRecommendation> {
    val candidates = mutableListOf<Pair<Float, ActionRecommendation>>()

    // 1. Flagged checklist items (highest priority)
    profile.allItems
      .filter { profile.checkStatuses[it.id] == CheckStatus.FLAGGED }
      .sortedByDescending { it.severityWeight * profile.categoryMultiplier(it.categoryId) }
      .take(2)
      .forEach { item ->
        val score = 100f + item.severityWeight * profile.categoryMultiplier(item.categoryId)
        candidates.add(
          score to
            ActionRecommendation(
              id = "flag_${item.id}",
              severity = RiskSeverity.CRITICAL,
              titleBn = "চিহ্নিত ঝুঁকি সমাধান করুন: ${item.questionBn.take(48)}",
              detailBn = item.guidanceBn.ifBlank { "এই প্রশ্নটি ঝুঁকিপূর্ণ হিসেবে চিহ্নিত — পাইলটে যুক্ত হওয়ার আগে সমাধান নিশ্চিত করুন।" },
              actionLabelBn = "চেকলিস্ট দেখুন",
              targetTab = AppTab.CHECKLIST,
            )
        )
      }

    // 2. Unchecked critical financial / isolation items
    val criticalPending =
      profile.allItems
        .filter { (profile.checkStatuses[it.id] ?: CheckStatus.PENDING) == CheckStatus.PENDING }
        .sortedByDescending { it.severityWeight * profile.categoryMultiplier(it.categoryId) }
        .firstOrNull()
    if (criticalPending != null) {
      candidates.add(
        (65f + criticalPending.severityWeight) to
          ActionRecommendation(
            id = "pend_${criticalPending.id}",
            severity = RiskSeverity.HIGH,
            titleBn = "গুরুত্বপূর্ণ যাচাই বাকি: ${criticalPending.questionBn.take(46)}",
            detailBn = criticalPending.guidanceBn,
            actionLabelBn = "যাচাই করুন",
            targetTab = AppTab.CHECKLIST,
          )
      )
    }

    // 3. Financial loss / Break-even gap
    val calc = profile.calculator
    if (calc.netMonthlyBalance < 0f && calc.monthlyTotalCost > 0f) {
      val fmt = if (calc.currency == CurrencyMode.USD) "%.2f" else "%.0f"
      val be = String.format(Locale.US, fmt, calc.breakEvenMonthlyPayout)
      val weight = if (calc.monthlyPayout > 0f) 92f else 72f
      candidates.add(
        weight to
          ActionRecommendation(
            id = "calc_breakeven",
            severity = if (calc.monthlyPayout > 0f) RiskSeverity.CRITICAL else RiskSeverity.HIGH,
            titleBn = "খরচ উঠাতে মাসে কমপক্ষে ${calc.currency.symbol}$be আয় প্রয়োজন",
            detailBn = "বর্তমান নিট ব্যালেন্স ঋণাত্মক। স্ল্যাব ভিত্তিক বিদ্যুৎ দর ও 8h/12h/24h তুলনা যাচাই করুন।",
            actionLabelBn = "হিসাব দেখুন",
            targetTab = AppTab.CALCULATOR,
          )
      )
    }

    // 4. High thermal load
    if (calc.thermalLoadScore >= 72) {
      candidates.add(
        85f to
          ActionRecommendation(
            id = "thermal_high",
            severity = RiskSeverity.HIGH,
            titleBn = "উচ্চ থার্মাল চাপ (${calc.thermalLoadScore}%)",
            detailBn = "দৈনিক চালানোর সময় বা পাওয়ার লিমিট কমিয়ে ল্যাপটপ/পিসির তাপমাত্রা নিরাপদ রাখুন।",
            actionLabelBn = "ক্যালকুলেটর",
            targetTab = AppTab.CALCULATOR,
          )
      )
    }

    // 5. Real device battery temperature
    if (deviceDiagnostics != null && deviceDiagnostics.batteryTempC >= 38.5f) {
      candidates.add(
        88f to
          ActionRecommendation(
            id = "dev_temp",
            severity = RiskSeverity.HIGH,
            titleBn = "ডিভাইসের ব্যাটারি তাপমাত্রা বেশি (${String.format(Locale.US, "%.1f", deviceDiagnostics.batteryTempC)}°C)",
            detailBn = "অতিরিক্ত গরম অবস্থায় দীর্ঘক্ষণ ব্যাকগ্রাউন্ড কম্পিউট চালালে ব্যাটারি ক্ষয় দ্রুত হয়।",
            actionLabelBn = "ডায়াগনস্টিকস",
            targetTab = AppTab.TOOLS,
            targetToolsSection = ToolsSection.DIAGNOSTICS,
          )
      )
    }

    // 6. Real network jitter / packet loss
    if (lastProbe != null && lastProbe.errorBn == null && (lastProbe.jitterMs >= 35 || lastProbe.packetLossPercent > 0)) {
      candidates.add(
        84f to
          ActionRecommendation(
            id = "net_instability",
            severity = if (lastProbe.packetLossPercent > 0) RiskSeverity.CRITICAL else RiskSeverity.HIGH,
            titleBn = "নেটওয়ার্কে অস্থিরতা (জিটার ${lastProbe.jitterMs}ms, লস ${lastProbe.packetLossPercent}%)",
            detailBn = "এ ধরনের সংযোগে P2P পাইপলাইনে Straggler ও ড্রপআউট রিস্টার্টের সম্ভাবনা বেশি।",
            actionLabelBn = "সিমুলেটর",
            targetTab = AppTab.ARCHITECTURE,
          )
      )
    }

    // 7. Backup reminder
    val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
    if (lastBackupTimestampMs == 0L || (System.currentTimeMillis() - lastBackupTimestampMs) > sevenDaysMs) {
      candidates.add(
        40f to
          ActionRecommendation(
            id = "backup_reminder",
            severity = RiskSeverity.MEDIUM,
            titleBn = if (lastBackupTimestampMs == 0L) "এখনো JSON ব্যাকআপ নেওয়া হয়নি" else "৭ দিনের বেশি সময় ব্যাকআপ নেওয়া হয়নি",
            detailBn = "সব প্রোফাইল ও কাস্টম নোট নিরাপদ রাখতে অফলাইন JSON ব্যাকআপ সংরক্ষণ করুন।",
            actionLabelBn = "ব্যাকআপ",
            targetTab = AppTab.TOOLS,
            targetToolsSection = ToolsSection.BACKUP,
          )
      )
    }

    return candidates
      .sortedByDescending { it.first }
      .take(3)
      .map { it.second }
  }
}
