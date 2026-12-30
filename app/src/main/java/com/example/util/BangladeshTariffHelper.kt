package com.example.util

import kotlin.math.roundToInt

data class TariffSlabLine(
  val rangeLabelBn: String,
  val unitsUsed: Float,
  val ratePerKwh: Float,
  val cost: Float,
)

data class TieredTariffBreakdown(
  val baseUnits: Float,
  val addedNodeUnits: Float,
  val baseBill: Float,
  val combinedBill: Float,
  val incrementalNodeCost: Float,
  val effectiveNodeRate: Float,
  val slabs: List<TariffSlabLine>,
)

/**
 * Progressive residential electricity slab estimator (approximate Bangladesh BERC/DESCO/DPDC reference tiers).
 */
object BangladeshTariffHelper {

  private data class Slab(val labelBn: String, val upperLimit: Float, val rate: Float)

  private val residentialSlabs =
    listOf(
      Slab("০–৭৫ ইউনিট", 75f, 5.26f),
      Slab("৭৬–২০০ ইউনিট", 200f, 7.20f),
      Slab("২০১–৩০০ ইউনিট", 300f, 7.59f),
      Slab("৩০১–৪০০ ইউনিট", 400f, 8.02f),
      Slab("৪০১–৬০০ ইউনিট", 600f, 12.67f),
      Slab("৬০১+ ইউনিট", Float.MAX_VALUE, 14.61f),
    )

  fun computeBill(totalUnits: Float): Pair<Float, List<TariffSlabLine>> {
    var remaining = totalUnits.coerceAtLeast(0f)
    var previousLimit = 0f
    var totalCost = 0f
    val lines = mutableListOf<TariffSlabLine>()

    for (slab in residentialSlabs) {
      if (remaining <= 0f) break
      val bandWidth = if (slab.upperLimit == Float.MAX_VALUE) remaining else (slab.upperLimit - previousLimit)
      val unitsInBand = remaining.coerceAtMost(bandWidth)
      val bandCost = unitsInBand * slab.rate
      if (unitsInBand > 0.01f) {
        lines.add(TariffSlabLine(slab.labelBn, unitsInBand, slab.rate, bandCost))
      }
      totalCost += bandCost
      remaining -= unitsInBand
      previousLimit = slab.upperLimit
    }
    return totalCost to lines
  }

  fun computeIncremental(baseHouseholdUnits: Float, nodeMonthlyUnits: Float): TieredTariffBreakdown {
    val safeBase = baseHouseholdUnits.coerceAtLeast(0f)
    val safeNode = nodeMonthlyUnits.coerceAtLeast(0f)
    val (baseBill, _) = computeBill(safeBase)
    val (combinedBill, combinedSlabs) = computeBill(safeBase + safeNode)
    val incremental = (combinedBill - baseBill).coerceAtLeast(0f)
    val effectiveRate = if (safeNode > 0.01f) incremental / safeNode else 0f

    return TieredTariffBreakdown(
      baseUnits = safeBase,
      addedNodeUnits = safeNode,
      baseBill = baseBill,
      combinedBill = combinedBill,
      incrementalNodeCost = incremental,
      effectiveNodeRate = effectiveRate,
      slabs = combinedSlabs,
    )
  }

  fun formatRound(value: Float): Int = value.roundToInt()
}
