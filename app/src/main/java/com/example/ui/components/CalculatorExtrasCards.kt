package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorState
import com.example.data.CurrencyMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale

@Composable
fun TieredTariffCard(
  calculator: CalculatorState,
  onToggleTiered: (Boolean) -> Unit,
  onBaseUnitsChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (calculator.currency != CurrencyMode.BDT) return
  val status = NodeAuditThemeDefaults.statusPalette
  val breakdown = calculator.tieredBreakdown
  var expanded by remember { mutableStateOf(false) }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, if (calculator.useTieredSlab) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.ElectricBolt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "বিদ্যুৎ বিলিং পদ্ধতি (BD)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = !calculator.useTieredSlab,
          onClick = { onToggleTiered(false) },
          label = { Text("ফ্ল্যাট দর") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tariff_mode_flat"),
        )
        FilterChip(
          selected = calculator.useTieredSlab,
          onClick = { onToggleTiered(true) },
          label = { Text("স্ল্যাব ভিত্তিক") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tariff_mode_tiered"),
        )
      }

      if (calculator.useTieredSlab) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "বাসার বর্তমান মাসিক ব্যবহার",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${calculator.householdBaseUnits.toInt()} ইউনিট",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = calculator.householdBaseUnits.coerceIn(0f, 500f),
            onValueChange = onBaseUnitsChange,
            valueRange = 0f..500f,
            modifier = Modifier.fillMaxWidth().testTag("slider_base_household_units"),
          )
          Text(
            text =
              "মোট ইউনিট: ${(breakdown.baseUnits + breakdown.addedNodeUnits).toInt()} • নোডের কার্যকর গড় দর: ৳${String.format(Locale.US, "%.2f", breakdown.effectiveNodeRate)}/kWh",
            style = MaterialTheme.typography.labelMedium,
            color = status.warning,
          )
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { expanded = !expanded }
              .testTag("toggle_tariff_breakdown"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "স্ল্যাব বিভাজন দেখুন (${breakdown.slabs.size} ধাপ)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
              imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        AnimatedVisibility(visible = expanded) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            breakdown.slabs.forEach { slab ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${slab.rangeLabelBn} (${String.format(Locale.US, "%.1f", slab.unitsUsed)} × ৳${String.format(Locale.US, "%.2f", slab.ratePerKwh)})",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "৳${String.format(Locale.US, "%.0f", slab.cost)}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("নোড চালানোর অতিরিক্ত বিল", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
              Text(
                "৳${String.format(Locale.US, "%.0f", breakdown.incrementalNodeCost)}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                color = status.warning,
              )
            }
            Text(
              text = "দ্রষ্টব্য: আনুমানিক BERC আবাসিক স্ল্যাব রেফারেন্স; ডিমান্ড চার্জ ও ভ্যাট বাদে।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun SensitivityMatrixCard(
  calculator: CalculatorState,
  onSelectHours: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val currency = calculator.currency
  val fmt = if (currency == CurrencyMode.USD) "%.2f" else "%.0f"
  val scenarios = listOf(8f, 12f, 24f).map { h -> h to calculator.copy(dailyHours = h) }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column {
        Text(
          text = "8h / 12h / 24h তুলনামূলক ম্যাট্রিক্স",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "যেকোনো কলামে ট্যাপ করে দৈনিক সময় সরাসরি সেট করুন",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        scenarios.forEach { (hours, simCalc) ->
          val active = calculator.dailyHours.toInt() == hours.toInt()
          val netColor = if (simCalc.netMonthlyBalance < 0f) status.critical else status.safe
          val thermalColor =
            when {
              simCalc.thermalLoadScore >= 72 -> status.critical
              simCalc.thermalLoadScore >= 42 -> status.warning
              else -> status.safe
            }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else status.cardBorder),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectHours(hours) }
                .testTag("matrix_hours_${hours.toInt()}"),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
              horizontalAlignment = Alignment.Start,
            ) {
              Text(
                text = "${hours.toInt()} ঘণ্টা/দিন",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${String.format(Locale.US, "%.0f", simCalc.monthlyKwh)} kWh",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "খরচ: ${currency.symbol}${String.format(Locale.US, fmt, simCalc.monthlyTotalCost)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
              Text(
                text = "নিট: ${if (simCalc.netMonthlyBalance < 0f) "-" else "+"}${currency.symbol}${String.format(Locale.US, fmt, kotlin.math.abs(simCalc.netMonthlyBalance))}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold),
                color = netColor,
                maxLines = 1,
              )
              Text(
                text = "তাপ: ${simCalc.thermalLoadScore}%",
                style = MaterialTheme.typography.labelSmall,
                color = thermalColor,
              )
            }
          }
        }
      }
    }
  }
}
