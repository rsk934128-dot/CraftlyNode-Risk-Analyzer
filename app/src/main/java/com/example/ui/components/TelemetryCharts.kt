package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorState
import com.example.data.CurrencyMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale
import kotlin.math.max

@Composable
fun LatencySparklineChart(
  samples: List<Int>,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val primary = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val safeSamples = if (samples.size >= 2) samples else listOf(40, 45)
  val maxVal = max(safeSamples.maxOrNull() ?: 250, 260).toFloat()

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "লেটেন্সি টাইমলাইন (ms)",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "সর্বোচ্চ ${safeSamples.maxOrNull() ?: 0}ms",
        style = MaterialTheme.typography.labelSmall,
        color =
          when {
            (safeSamples.maxOrNull() ?: 0) >= 350 -> status.critical
            (safeSamples.maxOrNull() ?: 0) >= 160 -> status.warning
            else -> status.safe
          },
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(64.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.surface)
          .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
      val w = size.width
      val h = size.height
      val stepX = w / (safeSamples.size - 1).coerceAtLeast(1)

      // Subtle reference lines
      drawLine(
        color = gridColor.copy(alpha = 0.55f),
        start = Offset(0f, h * 0.5f),
        end = Offset(w, h * 0.5f),
        strokeWidth = 1.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
      )

      val points =
        safeSamples.mapIndexed { idx, value ->
          val x = idx * stepX
          val y = h - ((value.toFloat() / maxVal).coerceIn(0f, 1f) * h)
          Offset(x, y)
        }

      val linePath = Path()
      val fillPath = Path()
      points.forEachIndexed { idx, pt ->
        if (idx == 0) {
          linePath.moveTo(pt.x, pt.y)
          fillPath.moveTo(pt.x, h)
          fillPath.lineTo(pt.x, pt.y)
        } else {
          linePath.lineTo(pt.x, pt.y)
          fillPath.lineTo(pt.x, pt.y)
        }
      }
      fillPath.lineTo(points.last().x, h)
      fillPath.close()

      val peakColor =
        when {
          safeSamples.last() >= 350 -> status.critical
          safeSamples.last() >= 160 -> status.warning
          else -> primary
        }

      drawPath(
        path = fillPath,
        brush =
          Brush.verticalGradient(
            colors = listOf(peakColor.copy(alpha = 0.32f), Color.Transparent),
          ),
      )
      drawPath(
        path = linePath,
        color = peakColor,
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawCircle(
        color = peakColor,
        radius = 3.5.dp.toPx(),
        center = points.last(),
      )
    }
  }
}

@Composable
fun CostBreakEvenChart(
  calculator: CalculatorState,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val costColor = status.critical
  val payoutColor = status.safe
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  val costs = calculator.cumulativeCostSeries
  val payouts = calculator.cumulativePayoutSeries
  val maxValue = max(max(costs.maxOrNull() ?: 1f, payouts.maxOrNull() ?: 1f), 10f) * 1.1f
  val fmt = if (calculator.currency == CurrencyMode.USD) "%.0f" else "%.0f"

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "১২ মাসের খরচ বনাম আয় গ্রাফ",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "মাসিক ক্রমপুঞ্জিত (Cumulative) ব্রেক-ইভেন বিশ্লেষণ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (calculator.netMonthlyBalance >= 0f) status.safeContainer else status.criticalContainer,
        ) {
          Text(
            text = if (calculator.netMonthlyBalance >= 0f) "ব্রেক-ইভেন অতিক্রান্ত" else "ব্রেক-ইভেনের নিচে",
            style = MaterialTheme.typography.labelSmall,
            color = if (calculator.netMonthlyBalance >= 0f) status.safe else status.critical,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // Legend
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        LegendDot(color = costColor, label = "মোট খরচ")
        LegendDot(color = payoutColor, label = "সম্ভাব্য আয়")
      }

      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(status.telemetrySurface)
            .padding(horizontal = 10.dp, vertical = 12.dp),
      ) {
        val w = size.width
        val h = size.height
        val stepX = w / 11f

        // Horizontal grid lines (4 intervals)
        for (i in 0..3) {
          val y = h * (i / 3f)
          drawLine(
            color = gridColor.copy(alpha = 0.45f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = if (i < 3) PathEffect.dashPathEffect(floatArrayOf(8f, 8f)) else null,
          )
        }

        val costPath = Path()
        val payoutPath = Path()
        val costFill = Path()
        val payoutFill = Path()

        costs.forEachIndexed { idx, value ->
          val x = idx * stepX
          val y = h - (value / maxValue).coerceIn(0f, 1f) * h
          if (idx == 0) {
            costPath.moveTo(x, y)
            costFill.moveTo(x, h)
            costFill.lineTo(x, y)
          } else {
            costPath.lineTo(x, y)
            costFill.lineTo(x, y)
          }
        }
        costFill.lineTo(w, h)
        costFill.close()

        payouts.forEachIndexed { idx, value ->
          val x = idx * stepX
          val y = h - (value / maxValue).coerceIn(0f, 1f) * h
          if (idx == 0) {
            payoutPath.moveTo(x, y)
            payoutFill.moveTo(x, h)
            payoutFill.lineTo(x, y)
          } else {
            payoutPath.lineTo(x, y)
            payoutFill.lineTo(x, y)
          }
        }
        payoutFill.lineTo(w, h)
        payoutFill.close()

        drawPath(
          path = costFill,
          brush = Brush.verticalGradient(listOf(costColor.copy(alpha = 0.2f), Color.Transparent)),
        )
        drawPath(
          path = payoutFill,
          brush = Brush.verticalGradient(listOf(payoutColor.copy(alpha = 0.22f), Color.Transparent)),
        )
        drawPath(
          path = costPath,
          color = costColor,
          style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
          path = payoutPath,
          color = payoutColor,
          style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
        )

        // End dots
        val costEndY = h - (costs.last() / maxValue).coerceIn(0f, 1f) * h
        val payoutEndY = h - (payouts.last() / maxValue).coerceIn(0f, 1f) * h
        drawCircle(color = costColor, radius = 4.dp.toPx(), center = Offset(w, costEndY))
        drawCircle(color = payoutColor, radius = 4.dp.toPx(), center = Offset(w, payoutEndY))
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("মাস ১", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("মাস ৪", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("মাস ৮", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("মাস ১২", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      // Annual Endpoint Summary
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = status.criticalContainer,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "১২ মাসের মোট খরচ",
              style = MaterialTheme.typography.bodySmall,
              color = status.critical,
            )
            Text(
              text = "${calculator.currency.symbol}${String.format(Locale.US, fmt, calculator.annualTotalCost)}",
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
              color = status.critical,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = status.safeContainer,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "১২ মাসের সম্ভাব্য আয়",
              style = MaterialTheme.typography.bodySmall,
              color = status.safe,
            )
            Text(
              text = "${calculator.currency.symbol}${String.format(Locale.US, fmt, calculator.monthlyPayout * 12f)}",
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
              color = status.safe,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
