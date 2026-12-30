package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NetworkProfile
import com.example.data.NodeHealth
import com.example.data.PipelineSimulationState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PipelineSimulatorCard(
  simulation: PipelineSimulationState,
  onToggleRunning: () -> Unit,
  onSelectProfile: (NetworkProfile) -> Unit,
  onCycleNodeHealth: (Int) -> Unit,
  onSetLayerCount: (Int) -> Unit,
  onToggleBackupFailover: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val haptics = LocalHapticFeedback.current
  val primary = MaterialTheme.colorScheme.primary
  val borderColor = status.cardBorder
  val muted = MaterialTheme.colorScheme.outlineVariant
  val layerCount = simulation.layerCount

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, borderColor),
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
            text = "ইন্টারেক্টিভ পাইপলাইন সিমুলেটর",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "যেকোনো নোডে ট্যাপ করুন: স্বাভাবিক → Straggler → ড্রপআউট",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleRunning,
            modifier = Modifier.testTag("sim_play_pause_button"),
          ) {
            Icon(
              imageVector = if (simulation.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = if (simulation.isRunning) "সিমুলেশন বিরতি দিন" else "সিমুলেশন চালু করুন",
              tint = primary,
            )
          }
          IconButton(
            onClick = onReset,
            modifier = Modifier.testTag("sim_reset_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "সিমুলেশন রিসেট করুন",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Visual Pipeline Surface with Interactive Nodes + Sparkline
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = status.telemetrySurface,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            (0 until layerCount).forEach { idx ->
              val health = simulation.nodeStates.getOrElse(idx) { NodeHealth.HEALTHY }
              val isActive = simulation.activeStage == idx
              val nodeColor =
                when {
                  health == NodeHealth.DROPPED -> status.critical
                  health == NodeHealth.STRAGGLER -> status.warning
                  isActive -> primary
                  idx < simulation.activeStage -> status.safe
                  else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                }
              val bgColor =
                when {
                  health == NodeHealth.DROPPED -> status.criticalContainer
                  health == NodeHealth.STRAGGLER -> status.warningContainer
                  isActive -> MaterialTheme.colorScheme.primaryContainer
                  idx < simulation.activeStage -> status.safeContainer
                  else -> MaterialTheme.colorScheme.surface
                }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onCycleNodeHealth(idx)
                    }
                    .padding(vertical = 4.dp)
                    .testTag("sim_node_$idx"),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(bgColor)
                      .border(
                        width = if (isActive || health != NodeHealth.HEALTHY) 2.dp else 1.dp,
                        color = nodeColor,
                        shape = RoundedCornerShape(12.dp),
                      ),
                ) {
                  when (health) {
                    NodeHealth.DROPPED ->
                      Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = "নোড ${idx + 1} ড্রপআউট",
                        tint = nodeColor,
                        modifier = Modifier.size(20.dp),
                      )
                    NodeHealth.STRAGGLER ->
                      Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "নোড ${idx + 1} Straggler",
                        tint = nodeColor,
                        modifier = Modifier.size(20.dp),
                      )
                    NodeHealth.HEALTHY ->
                      Text(
                        text = "L${idx + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = nodeColor,
                      )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text =
                    when (health) {
                      NodeHealth.DROPPED -> "ড্রপ"
                      NodeHealth.STRAGGLER -> "ধীর"
                      NodeHealth.HEALTHY -> "N${idx + 1}"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = nodeColor,
                  maxLines = 1,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Animated progress rail
          Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
            val trackY = size.height / 2f
            val totalWidth = size.width
            drawLine(
              color = muted,
              start = Offset(0f, trackY),
              end = Offset(totalWidth, trackY),
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )
            val stageSpan = totalWidth / layerCount.coerceAtLeast(1).toFloat()
            val currentEnd =
              ((simulation.activeStage + simulation.progressInStage) * stageSpan)
                .coerceIn(0f, totalWidth)
            val activeHealth =
              simulation.nodeStates.getOrElse(simulation.activeStage) { NodeHealth.HEALTHY }
            val activeColor =
              when (activeHealth) {
                NodeHealth.DROPPED -> status.critical
                NodeHealth.STRAGGLER -> status.warning
                NodeHealth.HEALTHY -> primary
              }
            drawLine(
              color = activeColor,
              start = Offset(0f, trackY),
              end = Offset(currentEnd, trackY),
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = activeColor,
              radius = 6.dp.toPx(),
              center = Offset(currentEnd, trackY),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          val statusColor =
            when {
              simulation.droppedCount > 0 && !simulation.hasBackupFailover -> status.critical
              simulation.stragglerCount > 0 || simulation.droppedCount > 0 -> status.warning
              else -> status.safe
            }

          Text(
            text = simulation.lastEventMessageBn,
            style = MaterialTheme.typography.bodySmall,
            color = statusColor,
          )

          Spacer(modifier = Modifier.height(10.dp))

          LatencySparklineChart(samples = simulation.latencyHistoryMs)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Live Telemetry Metrics (2 rows x 3 columns)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SimMetricTile(
          label = "গড় লেটেন্সি",
          value = "${simulation.averageLatencyMs}ms",
          color = primary,
          modifier = Modifier.weight(1f),
        )
        SimMetricTile(
          label = "গতি (est.)",
          value = "${String.format(Locale.US, "%.1f", simulation.effectiveTokPerSec)} t/s",
          color = status.warning,
          modifier = Modifier.weight(1f),
        )
        SimMetricTile(
          label = "দক্ষতা",
          value = "${simulation.efficiencyPercent}%",
          color = if (simulation.efficiencyPercent >= 75) status.safe else status.critical,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SimMetricTile(
          label = "সম্পন্ন জব",
          value = "${simulation.completedJobs}",
          color = status.safe,
          modifier = Modifier.weight(1f),
        )
        SimMetricTile(
          label = "রিস্টার্ট",
          value = "${simulation.restartedJobs}",
          color = if (simulation.restartedJobs > 0) status.critical else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        SimMetricTile(
          label = "ফেইলওভার সেভ",
          value = "${simulation.failoverSaves}",
          color = if (simulation.failoverSaves > 0) primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Layer Count Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "পাইপলাইন লেয়ার সংখ্যা",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(3, 4, 5, 6).forEach { count ->
            val selected = simulation.layerCount == count
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, if (selected) primary else borderColor),
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSetLayerCount(count)
                  }
                  .testTag("sim_layers_$count"),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
              ) {
                Text(
                  text = "$count",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (selected) primary else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Backup Failover Redundancy Switch
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (simulation.hasBackupFailover) status.safeContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = if (simulation.hasBackupFailover) status.safe else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ব্যাকআপ ফেইলওভার (Redundancy)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "চালু থাকলে ড্রপআউট নোডে জব রিস্টার্ট না হয়ে ব্যাকআপ নোডে চলে",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = simulation.hasBackupFailover,
            onCheckedChange = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onToggleBackupFailover()
            },
            modifier = Modifier.testTag("sim_failover_switch"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (simulation.measuredLatencyOverrideMs != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = status.safeContainer,
          border = BorderStroke(1.dp, status.safe.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        ) {
          Text(
            text = "বাস্তব টেস্ট লেটেন্সি সক্রিয়: ${simulation.measuredLatencyOverrideMs}ms (নিচের প্রিসেট ট্যাপ করলে পরিবর্তন হবে)",
            style = MaterialTheme.typography.bodySmall,
            color = status.safe,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      Text(
        text = "নেটওয়ার্ক প্রোফাইল",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        NetworkProfile.entries.forEach { profile ->
          FilterChip(
            selected = simulation.networkProfile == profile,
            onClick = { onSelectProfile(profile) },
            label = {
              Text(
                text = "${profile.labelBn} (${profile.latencyMs}ms)",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = primary,
                selectedLeadingIconColor = primary,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("sim_profile_${profile.name.lowercase()}"),
          )
        }
      }
    }
  }
}

@Composable
private fun SimMetricTile(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = color,
        maxLines = 1,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
