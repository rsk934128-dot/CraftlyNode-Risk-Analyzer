package com.example

import com.example.data.AuditProfile
import com.example.data.CalculatorState
import com.example.data.CheckStatus
import com.example.data.ChecklistItem
import com.example.data.CurrencyMode
import com.example.data.DecisionVerdict
import com.example.data.DePinDirectory
import com.example.data.NetworkProbeResult
import com.example.data.NodeAuditContent
import com.example.data.NodeHealth
import com.example.data.PipelineSimulationState
import com.example.util.BangladeshTariffHelper
import com.example.util.ReportExporter
import com.example.util.RiskActionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NodeAuditSuiteTest {

  @Test
  fun `calculator break even and depreciation math is accurate`() {
    val calc =
      CalculatorState(
        watts = 200f,
        dailyHours = 10f,
        electricityRate = 10f,
        monthlyPayout = 1000f,
        currency = CurrencyMode.BDT,
        includeDepreciation = true,
        monthlyDepreciation = 200f,
      )

    assertEquals(60f, calc.monthlyKwh, 0.01f)
    assertEquals(600f, calc.monthlyElectricityCost, 0.01f)
    assertEquals(800f, calc.monthlyTotalCost, 0.01f)
    assertEquals(800f, calc.breakEvenMonthlyPayout, 0.01f)
    assertEquals(200f, calc.netMonthlyBalance, 0.01f)
    assertEquals(25, calc.roiPercent)
    assertNotNull(calc.breakEvenElectricityRate)
    assertEquals(13.33f, calc.breakEvenElectricityRate!!, 0.05f)
    assertEquals(12, calc.cumulativeCostSeries.size)
    assertEquals(9600f, calc.cumulativeCostSeries.last(), 0.1f)
  }

  @Test
  fun `profile verdict and custom checklist item weight calculation`() {
    val customItem =
      ChecklistItem(
        id = "custom_docker",
        categoryId = "sandbox_isolation",
        questionBn = "Docker container active?",
        guidanceBn = "Isolation check",
        severityWeight = 10,
        isCustom = true,
      )
    val verifiedStatuses =
      (NodeAuditContent.allChecklistItems + customItem).associate { it.id to CheckStatus.VERIFIED }

    val safeProfile =
      AuditProfile(
        id = "p_safe",
        name = "Test Safe",
        checkStatuses = verifiedStatuses,
        customChecklistItems = listOf(customItem),
        calculator = CalculatorState(monthlyPayout = 1000f, watts = 100f, dailyHours = 6f, electricityRate = 8f),
      )

    assertEquals(100, safeProfile.readinessPercent)
    assertEquals(DecisionVerdict.PROCEED_CAUTIOUSLY, safeProfile.verdict)

    val flaggedStatuses =
      NodeAuditContent.allChecklistItems.associate { it.id to CheckStatus.FLAGGED }
    val riskyProfile =
      AuditProfile(id = "p_risk", name = "Test Risk", checkStatuses = flaggedStatuses)
    assertEquals(DecisionVerdict.HIGH_RISK_AVOID, riskyProfile.verdict)
  }

  @Test
  fun `simulator throughput responds to straggler and failover`() {
    val healthy = PipelineSimulationState(layerCount = 4)
    val withStraggler =
      healthy.copy(nodeStates = listOf(NodeHealth.HEALTHY, NodeHealth.STRAGGLER, NodeHealth.HEALTHY, NodeHealth.HEALTHY, NodeHealth.HEALTHY, NodeHealth.HEALTHY))
    val withDropNoBackup =
      healthy.copy(
        nodeStates = listOf(NodeHealth.HEALTHY, NodeHealth.DROPPED, NodeHealth.HEALTHY, NodeHealth.HEALTHY, NodeHealth.HEALTHY, NodeHealth.HEALTHY),
        hasBackupFailover = false,
      )
    val withDropBackup = withDropNoBackup.copy(hasBackupFailover = true)

    assertTrue(withStraggler.effectiveTokPerSec < healthy.effectiveTokPerSec)
    assertTrue(withDropBackup.effectiveTokPerSec > withDropNoBackup.effectiveTokPerSec)
  }

  @Test
  fun `markdown report includes comparison table when multiple profiles passed`() {
    val p1 = AuditProfile(id = "a", name = "Craftly Rig", platformName = "Craftly Robot")
    val p2 = AuditProfile(id = "b", name = "Petals Rig", platformName = "Petals")
    val md = ReportExporter.buildMarkdownReport(p1, listOf(p1, p2))

    assertTrue(md.contains("# নোডঅডিট"))
    assertTrue(md.contains("প্রোফাইল তুলনা"))
    assertTrue(md.contains("Craftly Rig"))
    assertTrue(md.contains("Petals Rig"))
  }

  @Test
  fun `not applicable items are excluded from readiness denominator`() {
    val allItems = NodeAuditContent.allChecklistItems
    val statuses =
      allItems.mapIndexed { idx, item ->
        item.id to if (idx == 0) CheckStatus.VERIFIED else CheckStatus.NOT_APPLICABLE
      }.toMap()

    val profile = AuditProfile(checkStatuses = statuses)
    assertEquals(1, profile.verifiedCount)
    assertEquals(allItems.size - 1, profile.naCount)
    assertEquals(0, profile.pendingCount)
    assertEquals(100, profile.readinessPercent)
  }

  @Test
  fun `category weight multiplier shifts readiness score and radar axes stay normalized`() {
    val statuses =
      NodeAuditContent.allChecklistItems.associate { item ->
        item.id to if (item.categoryId == "sandbox_isolation") CheckStatus.VERIFIED else CheckStatus.PENDING
      }
    val defaultProfile = AuditProfile(checkStatuses = statuses)
    val weightedProfile = defaultProfile.copy(categoryWeights = mapOf("sandbox_isolation" to 2.0f))

    assertTrue(weightedProfile.readinessPercent > defaultProfile.readinessPercent)
    val axes = weightedProfile.radarAxes()
    assertEquals(5, axes.size)
    assertTrue(axes.all { it in 0f..1f })
  }

  @Test
  fun `bangladesh tiered tariff helper computes incremental slab cost accurately`() {
    val breakdown = BangladeshTariffHelper.computeIncremental(baseHouseholdUnits = 380f, nodeMonthlyUnits = 50f)
    // 20 units in 381..400 @ 8.02 = 160.40, 30 units in 401..430 @ 12.67 = 380.10 => 540.50
    assertEquals(540.5f, breakdown.incrementalNodeCost, 0.2f)
    assertEquals(10.81f, breakdown.effectiveNodeRate, 0.05f)
    assertTrue(breakdown.slabs.size >= 5)

    val tieredCalc =
      CalculatorState(
        watts = 200f,
        dailyHours = 8f,
        electricityRate = 6f,
        currency = CurrencyMode.BDT,
        useTieredSlab = true,
        householdBaseUnits = 400f,
      )
    // 48 kWh in 401..600 slab @ 12.67 => much higher than flat 6.00
    assertTrue(tieredCalc.effectiveRatePerKwh > 12f)
    assertEquals(48f * 12.67f, tieredCalc.monthlyElectricityCost, 0.5f)
  }

  @Test
  fun `risk action engine prioritizes flagged items and returns at most three actions`() {
    val firstItem = NodeAuditContent.allChecklistItems.first()
    val profile =
      AuditProfile(
        checkStatuses = NodeAuditContent.allChecklistItems.associate {
          it.id to if (it.id == firstItem.id) CheckStatus.FLAGGED else CheckStatus.PENDING
        },
        calculator = CalculatorState(watts = 500f, dailyHours = 20f, monthlyPayout = 100f),
      )
    val actions =
      RiskActionEngine.buildTopActions(
        profile = profile,
        lastProbe = NetworkProbeResult(host = "1.1.1.1", jitterMs = 45, packetLossPercent = 10),
        lastBackupTimestampMs = 0L,
      )
    assertEquals(3, actions.size)
    assertEquals("flag_${firstItem.id}", actions.first().id)
  }

  @Test
  fun `csv export includes utf8 bom, headers, and properly escaped quotes`() {
    val p1 = AuditProfile(id = "p1", name = "Rig \"Alpha\"", platformName = "Craftly Robot")
    val p2 = AuditProfile(id = "p2", name = "Rig Beta", platformName = "Salad")
    val csv = ReportExporter.buildCsvContent(listOf(p1, p2))

    assertTrue(csv.startsWith("\uFEFF"))
    assertTrue(csv.contains("\"Profile\",\"Platform\""))
    assertTrue(csv.contains("\"Rig \"\"Alpha\"\"\""))
    assertTrue(csv.contains("\"Salad\""))
  }

  @Test
  fun `depin directory contains six curated platforms with unique ids`() {
    val platforms = DePinDirectory.platforms
    assertEquals(6, platforms.size)
    assertEquals(platforms.size, platforms.map { it.id }.toSet().size)
    assertTrue(platforms.any { it.name == "Salad" })
    assertTrue(platforms.any { it.name == "Vast.ai" })
    assertTrue(platforms.any { it.name == "io.net" })
  }
}
