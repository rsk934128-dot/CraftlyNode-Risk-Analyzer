package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NetworkProfile
import com.example.data.NodeAuditContent
import com.example.data.OpenSourceAlternative
import com.example.data.VulnerabilitySpec
import com.example.ui.NodeAuditUiState
import com.example.ui.components.BandwidthComparisonCard
import com.example.ui.components.PipelineSimulatorCard
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults

@Composable
fun ArchitectureScreen(
  uiState: NodeAuditUiState,
  onSelectVulnerability: (String) -> Unit,
  onToggleSimRunning: () -> Unit,
  onSelectNetworkProfile: (NetworkProfile) -> Unit,
  onCycleNodeHealth: (Int) -> Unit,
  onSetLayerCount: (Int) -> Unit,
  onToggleBackupFailover: () -> Unit,
  onResetSimulation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTablet = maxWidth >= 840.dp

    if (isTablet) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item { ArchitectureHeaderBanner(status.cardBorder) }
          item {
            PipelineSimulatorCard(
              simulation = uiState.simulation,
              onToggleRunning = onToggleSimRunning,
              onSelectProfile = onSelectNetworkProfile,
              onCycleNodeHealth = onCycleNodeHealth,
              onSetLayerCount = onSetLayerCount,
              onToggleBackupFailover = onToggleBackupFailover,
              onReset = onResetSimulation,
            )
          }
          item { BandwidthComparisonCard() }
          item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Text(
              text = "৪টি মূল কারিগরি দুর্বলতা",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          items(NodeAuditContent.vulnerabilities, key = { it.id }) { spec ->
            val expanded = uiState.selectedVulnerabilityId == spec.id
            VulnerabilityDetailCard(
              spec = spec,
              expanded = expanded,
              icon = vulnIcon(spec.id),
              onClick = { onSelectVulnerability(if (expanded) "" else spec.id) },
            )
          }
          item {
            Column(modifier = Modifier.padding(top = 6.dp)) {
              Text(
                text = "বিকল্প ওপেন-সোর্স ফ্রেমওয়ার্ক",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "ক্লোজড পাইলট নেটওয়ার্কের বিপরীতে যেগুলো ইতিমধ্যে ডিস্ট্রিবিউটেড LLM নিয়ে কাজ করছে",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          items(NodeAuditContent.openSourceAlternatives, key = { it.name }) { alt ->
            OpenSourceAlternativeCard(alt = alt)
          }
          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item { ArchitectureHeaderBanner(status.cardBorder) }
        item {
          PipelineSimulatorCard(
            simulation = uiState.simulation,
            onToggleRunning = onToggleSimRunning,
            onSelectProfile = onSelectNetworkProfile,
            onCycleNodeHealth = onCycleNodeHealth,
            onSetLayerCount = onSetLayerCount,
            onToggleBackupFailover = onToggleBackupFailover,
            onReset = onResetSimulation,
          )
        }
        item {
          Text(
            text = "৪টি মূল কারিগরি দুর্বলতা",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
        items(NodeAuditContent.vulnerabilities, key = { it.id }) { spec ->
          val expanded = uiState.selectedVulnerabilityId == spec.id
          VulnerabilityDetailCard(
            spec = spec,
            expanded = expanded,
            icon = vulnIcon(spec.id),
            onClick = { onSelectVulnerability(if (expanded) "" else spec.id) },
          )
        }
        item { BandwidthComparisonCard() }
        item {
          Column(modifier = Modifier.padding(top = 6.dp)) {
            Text(
              text = "বিকল্প ওপেন-সোর্স ফ্রেমওয়ার্ক",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "ক্লোজড পাইলট নেটওয়ার্কের বিপরীতে যেগুলো ইতিমধ্যে ডিস্ট্রিবিউটেড LLM নিয়ে কাজ করছে",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        items(NodeAuditContent.openSourceAlternatives, key = { it.name }) { alt ->
          OpenSourceAlternativeCard(alt = alt)
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
      }
    }
  }
}

private fun vulnIcon(id: String): ImageVector =
  when (id) {
    "memory_bandwidth" -> Icons.Rounded.Memory
    "straggler_pipeline" -> Icons.Rounded.Hub
    "fault_tolerance" -> Icons.Rounded.WifiOff
    else -> Icons.Rounded.Security
  }

@Composable
private fun ArchitectureHeaderBanner(borderColor: Color) {
  val previewPainter =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_architecture_pipeline_1798646842600)
    } else {
      null
    }
  Surface(
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
      AsyncImage(
        model = R.drawable.img_architecture_pipeline_1798646842600,
        contentDescription = stringResource(R.string.cd_pipeline_illustration),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xD90A101D)),
              ),
            ),
      )
      Column(
        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
      ) {
        Text(
          text = "আর্কিটেকচারাল দুর্বলতার ডিপ-ডাইভ",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Text(
          text = "P2P ডিস্ট্রিবিউটেড ইনফারেন্স পাইপলাইন বিশ্লেষণ",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
        )
      }
    }
  }
}

@Composable
private fun VulnerabilityDetailCard(
  spec: VulnerabilitySpec,
  expanded: Boolean,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (expanded) 1.5.dp else 1.dp,
        color = if (expanded) MaterialTheme.colorScheme.primary else status.cardBorder,
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.large)
        .clickable(onClick = onClick)
        .testTag("arch_vuln_card_${spec.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = spec.titleBn,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = spec.englishTag,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SeverityBadge(severity = spec.severity)
        Text(
          text = "${spec.metricHighlight} • ${spec.metricLabelBn}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = spec.summaryBn,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = spec.deepDiveBn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Shield,
                  contentDescription = null,
                  tint = status.safe,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "ঝুঁকি প্রশমন ও করণীয়",
                  style = MaterialTheme.typography.titleSmall,
                  color = status.safe,
                )
              }
              spec.mitigationPointsBn.forEach { point ->
                Text(
                  text = "• $point",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OpenSourceAlternativeCard(alt: OpenSourceAlternative) {
  val status = NodeAuditThemeDefaults.statusPalette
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
          ) {
            Icon(
              imageVector = Icons.Rounded.Code,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          Column {
            Text(
              text = alt.name,
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = alt.licenseOrType,
              style = MaterialTheme.typography.labelSmall,
              color = status.safe,
            )
          }
        }
      }

      Text(
        text = alt.taglineBn,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        alt.strengthsBn.forEach { strength ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = status.safe,
              modifier = Modifier.size(16.dp).padding(top = 2.dp),
            )
            Text(
              text = strength,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        alt.limitationsBn.forEach { limit ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.RemoveCircleOutline,
              contentDescription = null,
              tint = status.warning,
              modifier = Modifier.size(16.dp).padding(top = 2.dp),
            )
            Text(
              text = limit,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
