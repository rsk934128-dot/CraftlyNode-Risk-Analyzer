package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.data.AuditSnapshot
import com.example.ui.theme.NodeAuditThemeDefaults
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComparisonRadarChart(
  profiles: List<AuditProfile>,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val shownProfiles = profiles.take(3)
  val seriesColors = listOf(MaterialTheme.colorScheme.primary, status.safe, status.warning)
  val axisLabels = listOf("স্কোর", "সাশ্রয়", "থার্মাল", "সম্পূর্ণতা", "ঝুঁকি-মুক্ত")

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = status.telemetrySurface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = "মাল্টি-অ্যাক্সিস রাডার তুলনা",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        shownProfiles.forEachIndexed { idx, profile ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Box(
              modifier = Modifier.size(9.dp).clip(CircleShape).background(seriesColors[idx % seriesColors.size]),
            )
            Text(
              text = profile.name,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Canvas(
        modifier = Modifier.fillMaxWidth().height(190.dp).padding(vertical = 4.dp),
      ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) * 0.40f
        val sides = 5
        val startAngle = -PI / 2.0

        fun vertex(axisIdx: Int, scale: Float): Offset {
          val angle = startAngle + (2.0 * PI * axisIdx) / sides
          return Offset(
            x = center.x + (radius * scale * cos(angle)).toFloat(),
            y = center.y + (radius * scale * sin(angle)).toFloat(),
          )
        }

        // Grid rings (33%, 66%, 100%)
        listOf(0.33f, 0.66f, 1.0f).forEach { ring ->
          val ringPath = Path()
          for (i in 0 until sides) {
            val pt = vertex(i, ring)
            if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
          }
          ringPath.close()
          drawPath(
            path = ringPath,
            color = gridColor.copy(alpha = 0.65f),
            style = Stroke(width = 1.dp.toPx()),
          )
        }

        // Spokes
        for (i in 0 until sides) {
          drawLine(
            color = gridColor.copy(alpha = 0.6f),
            start = center,
            end = vertex(i, 1f),
            strokeWidth = 1.dp.toPx(),
          )
        }

        // Profile polygons
        shownProfiles.forEachIndexed { idx, profile ->
          val values = profile.radarAxes()
          val color = seriesColors[idx % seriesColors.size]
          val poly = Path()
          values.forEachIndexed { axisIdx, value ->
            val pt = vertex(axisIdx, value.coerceIn(0.08f, 1f))
            if (axisIdx == 0) poly.moveTo(pt.x, pt.y) else poly.lineTo(pt.x, pt.y)
          }
          poly.close()
          drawPath(path = poly, color = color.copy(alpha = 0.16f))
          drawPath(
            path = poly,
            color = color,
            style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round),
          )
          values.forEachIndexed { axisIdx, value ->
            val pt = vertex(axisIdx, value.coerceIn(0.08f, 1f))
            drawCircle(color = color, radius = 3.2.dp.toPx(), center = pt)
          }
        }
      }

      // Axis key row so Bengali labels render crisply without Canvas font overlap
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        axisLabels.forEach { label ->
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun AuditHistoryTrendChart(
  snapshots: List<AuditSnapshot>,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val primary = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val ordered = snapshots.takeLast(12)

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "প্রস্তুতি স্কোরের ট্রেন্ড (%)",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${ordered.size}টি স্ন্যাপশট",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(110.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(status.telemetrySurface)
          .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
      val w = size.width
      val h = size.height
      for (i in 0..2) {
        val y = h * (i / 2f)
        drawLine(
          color = gridColor.copy(alpha = 0.5f),
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
      }
      if (ordered.isEmpty()) return@Canvas
      val pts =
        if (ordered.size == 1) {
          val y = h - (ordered.first().readinessPercent / 100f).coerceIn(0f, 1f) * h
          listOf(Offset(w / 2f, y))
        } else {
          val stepX = w / (ordered.size - 1)
          ordered.mapIndexed { idx, snap ->
            Offset(idx * stepX, h - (snap.readinessPercent / 100f).coerceIn(0f, 1f) * h)
          }
        }
      if (pts.size >= 2) {
        val line = Path()
        val fill = Path()
        pts.forEachIndexed { idx, pt ->
          if (idx == 0) {
            line.moveTo(pt.x, pt.y)
            fill.moveTo(pt.x, h)
            fill.lineTo(pt.x, pt.y)
          } else {
            line.lineTo(pt.x, pt.y)
            fill.lineTo(pt.x, pt.y)
          }
        }
        fill.lineTo(pts.last().x, h)
        fill.close()
        drawPath(
          path = fill,
          brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.25f), Color.Transparent)),
        )
        drawPath(
          path = line,
          color = primary,
          style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
      pts.forEachIndexed { idx, pt ->
        val score = ordered[idx].readinessPercent
        val dotColor =
          when {
            score >= 75 -> status.safe
            score >= 35 -> status.warning
            else -> status.critical
          }
        drawCircle(color = dotColor, radius = 4.dp.toPx(), center = pt)
      }
    }
  }
}

@Composable
fun MultiHostBenchmarkChart(
  results: List<com.example.data.NetworkProbeResult>,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val primary = MaterialTheme.colorScheme.primary
  val maxVal = results.maxOfOrNull { maxOf(it.avgMs, it.jitterMs, 1) } ?: 100
  val scaleMax = maxOf(maxVal, 40).toFloat()

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = status.telemetrySurface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "মাল্টি-হোস্ট লেটেন্সি তুলনা",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(primary))
            Text("গড় RTT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(status.warning))
            Text("জিটার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      results.forEach { res ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = res.host,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (res.errorBn != null) "ব্যর্থ (100% লস)"
                else "${res.avgMs}ms • জিটার ${res.jitterMs}ms • লস ${res.packetLossPercent}%",
              style = MaterialTheme.typography.labelSmall,
              color =
                when {
                  res.errorBn != null || res.packetLossPercent > 0 -> status.critical
                  res.jitterMs >= 35 -> status.warning
                  else -> status.safe
                },
            )
          }
          if (res.errorBn == null) {
            val rttFraction = (res.avgMs / scaleMax).coerceIn(0.05f, 1f)
            val jitterFraction = (res.jitterMs / scaleMax).coerceIn(0.02f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
                drawRoundRect(
                  color = gridAlphaColor(status.cardBorder),
                  cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
                drawRoundRect(
                  color = primary,
                  size = size.copy(width = size.width * rttFraction),
                  cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
              }
              Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
                drawRoundRect(
                  color = gridAlphaColor(status.cardBorder),
                  cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
                drawRoundRect(
                  color = status.warning,
                  size = size.copy(width = size.width * jitterFraction),
                  cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun gridAlphaColor(color: Color): Color = color.copy(alpha = 0.45f)
