package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.data.CalculatorState
import com.example.data.CurrencyMode
import com.example.data.HardwarePreset
import com.example.ui.components.CostBreakEvenChart
import com.example.ui.components.ProfileSwitcherBar
import com.example.ui.components.SensitivityMatrixCard
import com.example.ui.components.TieredTariffCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale
import kotlin.math.abs

private data class NumericEditRequest(
  val title: String,
  val unitLabel: String,
  val currentValue: Float,
  val min: Float,
  val max: Float,
  val onApply: (Float) -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
  activeProfile: AuditProfile,
  profileCount: Int,
  onOpenProfiles: () -> Unit,
  onOpenCompare: () -> Unit,
  onUpdateCalculator: ((CalculatorState) -> CalculatorState) -> Unit,
  onSwitchCurrency: (CurrencyMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val calculator = activeProfile.calculator
  val status = NodeAuditThemeDefaults.statusPalette
  val isLoss = calculator.netMonthlyBalance < 0f
  val netColor = if (isLoss) status.critical else status.safe
  val netBg = if (isLoss) status.criticalContainer else status.safeContainer
  val currency = calculator.currency
  val moneyPattern = if (currency == CurrencyMode.USD) "%.2f" else "%.0f"
  val ratePattern = if (currency == CurrencyMode.USD) "%.2f" else "%.1f"

  var editRequest by remember { mutableStateOf<NumericEditRequest?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      ProfileSwitcherBar(
        activeProfile = activeProfile,
        profileCount = profileCount,
        onOpenProfiles = onOpenProfiles,
        onOpenCompare = onOpenCompare,
      )
    }

    // Summary Net Result + Break-Even Card
    item {
      Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, netColor.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "মাসিক নিট লাভ-ক্ষতি",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(shape = RoundedCornerShape(999.dp), color = netBg) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = if (isLoss) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                  contentDescription = null,
                  tint = netColor,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text =
                    calculator.roiPercent?.let { roi ->
                      if (isLoss) "নিট ক্ষতি (${roi}%)" else "নিট লাভ (+${roi}%)"
                    } ?: if (isLoss) "নিট ক্ষতি" else "নিট লাভ",
                  style = MaterialTheme.typography.labelLarge,
                  color = netColor,
                )
              }
            }
          }

          val sign = if (isLoss) "-" else "+"
          Text(
            text =
              "$sign${currency.symbol}${String.format(Locale.US, moneyPattern, abs(calculator.netMonthlyBalance))} / মাস",
            style =
              MaterialTheme.typography.displaySmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = netColor,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CalcMetricTile(
              label = "মোট মাসিক খরচ",
              value = "${currency.symbol}${String.format(Locale.US, moneyPattern, calculator.monthlyTotalCost)}",
              sub = "${String.format(Locale.US, "%.1f", calculator.monthlyKwh)} kWh",
              accent = status.warning,
              modifier = Modifier.weight(1f),
            )
            CalcMetricTile(
              label = "ব্রেক-ইভেন আয়",
              value = "${currency.symbol}${String.format(Locale.US, moneyPattern, calculator.breakEvenMonthlyPayout)}",
              sub = "সর্বনিম্ন / মাস",
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CalcMetricTile(
              label = "সর্বোচ্চ সহনীয় দর",
              value =
                calculator.breakEvenElectricityRate?.let { rate ->
                  "${currency.symbol}${String.format(Locale.US, ratePattern, rate)}/kWh"
                } ?: "—",
              sub = "আয় = খরচের সীমা",
              accent = if ((calculator.breakEvenElectricityRate ?: 0f) >= calculator.electricityRate) status.safe else status.critical,
              modifier = Modifier.weight(1f),
            )
            CalcMetricTile(
              label = "প্রতি ঘণ্টার খরচ",
              value = "${currency.symbol}${String.format(Locale.US, "%.2f", calculator.costPerHour)}",
              sub = "শুধু বিদ্যুৎ",
              accent = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // 12-Month Cumulative Cost vs Payout Chart
    item {
      CostBreakEvenChart(calculator = calculator)
    }

    // 8h / 12h / 24h Sensitivity Matrix
    item {
      SensitivityMatrixCard(
        calculator = calculator,
        onSelectHours = { h -> onUpdateCalculator { it.copy(dailyHours = h) } },
      )
    }

    // Bangladesh Progressive Electricity Slab Estimator (when BDT)
    if (currency == CurrencyMode.BDT) {
      item {
        TieredTariffCard(
          calculator = calculator,
          onToggleTiered = { enabled -> onUpdateCalculator { it.copy(useTieredSlab = enabled) } },
          onBaseUnitsChange = { units -> onUpdateCalculator { it.copy(householdBaseUnits = units) } },
        )
      }
    }

    // Currency & Hardware Presets
    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, status.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "মুদ্রা নির্বাচন",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CurrencyMode.entries.forEach { mode ->
                FilterChip(
                  selected = currency == mode,
                  onClick = { onSwitchCurrency(mode) },
                  label = { Text(mode.labelBn) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("currency_${mode.name.lowercase()}"),
                )
              }
            }
          }

          Text(
            text = "হার্ডওয়্যার প্রিসেট",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            HardwarePreset.entries.forEach { preset ->
              val selected = calculator.watts.toInt() == preset.watts.toInt()
              FilterChip(
                selected = selected,
                onClick = { onUpdateCalculator { it.copy(watts = preset.watts) } },
                label = { Text(preset.labelBn) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.heightIn(min = 48.dp).testTag("preset_${preset.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    // Sliders + Exact Numeric Edit Input Card
    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, status.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SliderControlRow(
            title = "গড় পাওয়ার খরচ (Watts)",
            valueText = "${calculator.watts.toInt()} W",
            value = calculator.watts.coerceIn(30f, 800f),
            valueRange = 30f..800f,
            onValueChange = { value -> onUpdateCalculator { it.copy(watts = value) } },
            onEditClick = {
              editRequest =
                NumericEditRequest(
                  title = "পাওয়ার খরচ লিখুন",
                  unitLabel = "Watts (30–1200)",
                  currentValue = calculator.watts,
                  min = 30f,
                  max = 1200f,
                  onApply = { v -> onUpdateCalculator { it.copy(watts = v) } },
                )
            },
            testTag = "slider_watts",
          )

          SliderControlRow(
            title = "দৈনিক চালানোর সময়",
            valueText = "${calculator.dailyHours.toInt()} ঘণ্টা/দিন",
            value = calculator.dailyHours.coerceIn(1f, 24f),
            valueRange = 1f..24f,
            onValueChange = { value -> onUpdateCalculator { it.copy(dailyHours = value) } },
            onEditClick = {
              editRequest =
                NumericEditRequest(
                  title = "দৈনিক সময় লিখুন",
                  unitLabel = "ঘণ্টা (1–24)",
                  currentValue = calculator.dailyHours,
                  min = 1f,
                  max = 24f,
                  onApply = { v -> onUpdateCalculator { it.copy(dailyHours = v) } },
                )
            },
            testTag = "slider_hours",
          )

          SliderControlRow(
            title = if (calculator.useTieredSlab && currency == CurrencyMode.BDT) "ফ্ল্যাট দর (স্ল্যাব বন্ধ থাকলে)" else "বিদ্যুতের দর (প্রতি kWh)",
            valueText = "${currency.symbol}${String.format(Locale.US, ratePattern, calculator.electricityRate)}",
            value = calculator.electricityRate.coerceIn(currency.minRate, currency.maxRate),
            valueRange = currency.minRate..currency.maxRate,
            onValueChange = { value -> onUpdateCalculator { it.copy(electricityRate = value) } },
            onEditClick = {
              editRequest =
                NumericEditRequest(
                  title = "বিদ্যুতের দর লিখুন",
                  unitLabel = "${currency.symbol} / kWh",
                  currentValue = calculator.electricityRate,
                  min = 0.01f,
                  max = if (currency == CurrencyMode.USD) 2f else 50f,
                  onApply = { v -> onUpdateCalculator { it.copy(electricityRate = v) } },
                )
            },
            testTag = "slider_rate",
          )

          SliderControlRow(
            title = "সম্ভাব্য মাসিক আয় / ক্রেডিট",
            valueText = "${currency.symbol}${String.format(Locale.US, moneyPattern, calculator.monthlyPayout)}",
            subtitle = "মান ট্যাপ করে সরাসরি নির্দিষ্ট সংখ্যা লিখতে পারেন",
            value = calculator.monthlyPayout.coerceIn(0f, currency.maxPayout),
            valueRange = 0f..currency.maxPayout,
            onValueChange = { value -> onUpdateCalculator { it.copy(monthlyPayout = value) } },
            onEditClick = {
              editRequest =
                NumericEditRequest(
                  title = "সম্ভাব্য মাসিক আয় লিখুন",
                  unitLabel = "${currency.symbol} / মাস",
                  currentValue = calculator.monthlyPayout,
                  min = 0f,
                  max = if (currency == CurrencyMode.USD) 2000f else 100000f,
                  onApply = { v -> onUpdateCalculator { it.copy(monthlyPayout = v) } },
                )
            },
            testTag = "slider_payout",
          )

          // Hardware Depreciation Toggle & Control
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "হার্ডওয়্যার ক্ষয় (Depreciation) যোগ করুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "ব্যাটারি/ফ্যান/GPU ক্ষয়ের মাসিক আনুমানিক খরচ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = calculator.includeDepreciation,
                  onCheckedChange = { enabled ->
                    onUpdateCalculator { it.copy(includeDepreciation = enabled) }
                  },
                  modifier = Modifier.testTag("toggle_depreciation"),
                )
              }

              if (calculator.includeDepreciation) {
                SliderControlRow(
                  title = "মাসিক ক্ষয় অনুমান",
                  valueText = "${currency.symbol}${String.format(Locale.US, moneyPattern, calculator.monthlyDepreciation)}",
                  value = calculator.monthlyDepreciation.coerceIn(0f, currency.maxDepreciation),
                  valueRange = 0f..currency.maxDepreciation,
                  onValueChange = { value -> onUpdateCalculator { it.copy(monthlyDepreciation = value) } },
                  onEditClick = {
                    editRequest =
                      NumericEditRequest(
                        title = "মাসিক হার্ডওয়্যার ক্ষয়",
                        unitLabel = "${currency.symbol} / মাস",
                        currentValue = calculator.monthlyDepreciation,
                        min = 0f,
                        max = if (currency == CurrencyMode.USD) 500f else 25000f,
                        onApply = { v -> onUpdateCalculator { it.copy(monthlyDepreciation = v) } },
                      )
                  },
                  testTag = "slider_depreciation",
                )
              }
            }
          }
        }
      }
    }

    // Thermal & Hardware Wear Risk Card
    item {
      val thermalColor =
        when {
          calculator.thermalLoadScore >= 72 -> status.critical
          calculator.thermalLoadScore >= 42 -> status.warning
          else -> status.safe
        }
      val thermalBg =
        when {
          calculator.thermalLoadScore >= 72 -> status.criticalContainer
          calculator.thermalLoadScore >= 42 -> status.warningContainer
          else -> status.safeContainer
        }

      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, status.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(thermalBg),
            ) {
              Icon(imageVector = Icons.Rounded.Thermostat, contentDescription = null, tint = thermalColor)
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "থার্মাল ও হার্ডওয়্যার চাপ",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = calculator.thermalLabelBn,
                style = MaterialTheme.typography.bodySmall,
                color = thermalColor,
              )
            }
            Text(
              text = "${calculator.thermalLoadScore}%",
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
              color = thermalColor,
            )
          }
          LinearProgressIndicator(
            progress = { calculator.thermalLoadScore / 100f },
            color = thermalColor,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(8.dp),
          )
          Text(
            text = "একটানা ফুল লোডে পিসি বা ল্যাপটপ চালালে থার্মাল থ্রটলিং ও কুলিং ফ্যান/ব্যাটারির দীর্ঘমেয়াদি ক্ষতির ঝুঁকি বাড়ে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item { Spacer(modifier = Modifier.height(8.dp)) }
  }

  editRequest?.let { req ->
    var inputText by remember(req.title) {
      val initial =
        if (req.currentValue % 1f == 0f) req.currentValue.toInt().toString()
        else String.format(Locale.US, "%.2f", req.currentValue)
      mutableStateOf(initial)
    }
    AlertDialog(
      onDismissRequest = { editRequest = null },
      title = { Text(req.title, style = MaterialTheme.typography.titleMedium) },
      text = {
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          label = { Text(req.unitLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("numeric_input_field"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val parsed = inputText.toFloatOrNull()
            if (parsed != null) {
              req.onApply(parsed.coerceIn(req.min, req.max))
            }
            editRequest = null
          },
          modifier = Modifier.testTag("numeric_input_confirm"),
        ) { Text("প্রয়োগ করুন") }
      },
      dismissButton = {
        TextButton(onClick = { editRequest = null }) { Text("বাতিল") }
      },
    )
  }
}

@Composable
private fun CalcMetricTile(
  label: String,
  value: String,
  sub: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = accent,
      )
      Text(
        text = sub,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SliderControlRow(
  title: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  onEditClick: () -> Unit,
  testTag: String,
  subtitle: String? = null,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier =
          Modifier.heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onEditClick),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "মান লিখুন",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
    if (subtitle != null) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      modifier = Modifier.fillMaxWidth().testTag(testTag),
    )
  }
}
