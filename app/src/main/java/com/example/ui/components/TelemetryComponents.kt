package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DecisionVerdict
import com.example.data.NodeAuditContent
import com.example.data.RiskSeverity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults

@Composable
fun SeverityBadge(
  severity: RiskSeverity,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val (container, content) =
    when (severity) {
      RiskSeverity.CRITICAL -> status.criticalContainer to status.critical
      RiskSeverity.HIGH -> status.warningContainer to status.warning
      RiskSeverity.MEDIUM -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    }

  Surface(
    color = container,
    shape = RoundedCornerShape(999.dp),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier = Modifier.size(6.dp).clip(CircleShape).background(content),
      )
      Text(
        text = severity.labelBn,
        style = MaterialTheme.typography.labelLarge,
        color = content,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun VerdictBadge(
  verdict: DecisionVerdict,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val (container, content, icon) =
    when (verdict) {
      DecisionVerdict.PROCEED_CAUTIOUSLY ->
        Triple(status.safeContainer, status.safe, Icons.Rounded.CheckCircle)
      DecisionVerdict.HOLD_AND_VERIFY ->
        Triple(status.warningContainer, status.warning, Icons.Rounded.PauseCircle)
      DecisionVerdict.HIGH_RISK_AVOID ->
        Triple(status.criticalContainer, status.critical, Icons.Rounded.Dangerous)
    }

  Surface(
    color = container,
    shape = RoundedCornerShape(999.dp),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = content,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = verdict.labelBn,
        style = MaterialTheme.typography.labelLarge,
        color = content,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ReadinessGauge(
  percent: Int,
  modifier: Modifier = Modifier,
  size: Dp = 108.dp,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val animatedSweep by
    animateFloatAsState(
      targetValue = (percent.coerceIn(0, 100) / 100f) * 240f,
      animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
      label = "readiness_sweep",
    )
  val arcColor by
    animateColorAsState(
      targetValue =
        when {
          percent >= 75 -> status.safe
          percent >= 35 -> status.warning
          else -> status.critical
        },
      label = "readiness_color",
    )
  val trackColor = MaterialTheme.colorScheme.outlineVariant

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size).padding(8.dp)) {
      val strokeWidth = 10.dp.toPx()
      val inset = strokeWidth / 2f
      val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
      drawArc(
        color = trackColor,
        startAngle = 150f,
        sweepAngle = 240f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
      drawArc(
        color = arcColor,
        startAngle = 150f,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$percent%",
        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
        color = arcColor,
      )
      Text(
        text = "প্রস্তুতি",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun BandwidthComparisonCard(
  modifier: Modifier = Modifier,
  onExploreClick: (() -> Unit)? = null,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "মেমরি ব্যান্ডউইথ তুলনা",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "HBM (ডেটা সেন্টার) বনাম DDR4/DDR5 (সাধারণ পিসি)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = status.criticalContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "~20–30x ধীর",
            style = MaterialTheme.typography.labelMedium,
            color = status.critical,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      BandwidthBarRow(
        label = "ডেটা সেন্টার GPU (HBM)",
        valueText = "1–3 TB/s",
        fraction = 1f,
        barColors = listOf(MaterialTheme.colorScheme.primary, status.safe),
      )

      Spacer(modifier = Modifier.height(10.dp))

      BandwidthBarRow(
        label = "সাধারণ পিসি RAM (DDR4/DDR5)",
        valueText = "50–100 GB/s",
        fraction = 0.08f,
        barColors = listOf(status.warning, status.critical),
      )

      Spacer(modifier = Modifier.height(10.dp))

      BandwidthBarRow(
        label = "আবাসিক ইন্টারনেট লিংক (গড়)",
        valueText = "0.01–0.1 GB/s",
        fraction = 0.025f,
        barColors = listOf(status.critical, status.critical),
      )

      if (onExploreClick != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onExploreClick,
            modifier = Modifier.testTag("bandwidth_deep_dive_button"),
          ) {
            Text(
              text = "বিস্তারিত বিশ্লেষণ দেখুন →",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BandwidthBarRow(
  label: String,
  valueText: String,
  fraction: Float,
  barColors: List<Color>,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(MaterialTheme.colorScheme.outlineVariant),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(fraction.coerceIn(0.02f, 1f))
            .height(10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(barColors)),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutPilotBottomSheet(
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        Column {
          Text(
            text = "নোডঅডিট (NodeAudit)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "P2P এআই ডিসিশন-মেকিং অডিট স্যুট",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = NodeAuditContent.pilotContextSummaryBn,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text =
              "আপনার সব অডিট প্রোফাইল, কাস্টম চেকলিস্ট প্রশ্ন, নোট এবং ক্যালকুলেটর সেটিংস ১০০% অফলাইনে এই ডিভাইসেই সংরক্ষিত থাকে। PDF ও Markdown রিপোর্টও সরাসরি ডিভাইসেই তৈরি হয়।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primary,
          modifier =
            Modifier.heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onDismiss)
              .testTag("about_sheet_close_button"),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
          ) {
            Text(
              text = "বুঝেছি",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimary,
            )
          }
        }
      }
    }
  }
}
