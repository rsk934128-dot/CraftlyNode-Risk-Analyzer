package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurrencyMode
import com.example.data.NodeAuditContent
import com.example.data.VulnerabilitySpec
import com.example.ui.NodeAuditUiState
import com.example.ui.components.BackupReminderBanner
import com.example.ui.components.BandwidthComparisonCard
import com.example.ui.components.ProfileSwitcherBar
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.SeverityBadge
import com.example.ui.components.TopActionsCard
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import com.example.util.ActionRecommendation
import com.example.util.RiskActionEngine
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: NodeAuditUiState,
  onOpenProfiles: () -> Unit,
  onOpenCompare: () -> Unit,
  onOpenExport: () -> Unit,
  onOpenWizard: () -> Unit,
  onOpenDiagnostics: () -> Unit,
  onOpenBackup: () -> Unit,
  onActionRecommendation: (ActionRecommendation) -> Unit,
  onOpenVulnerability: (String) -> Unit,
  onOpenChecklist: () -> Unit,
  onOpenCalculator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val haptics = LocalHapticFeedback.current
  val profile = uiState.activeProfile
  val calc = profile.calculator
  val fmt = if (calc.currency == CurrencyMode.USD) "%.2f" else "%.0f"
  val topActions =
    RiskActionEngine.buildTopActions(
      profile = profile,
      deviceDiagnostics = uiState.deviceDiagnostics,
      lastProbe = uiState.lastProbeResult,
      lastBackupTimestampMs = uiState.lastBackupTimestampMs,
    )

  val quickStrip: @Composable () -> Unit = {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = if (!uiState.hasCompletedWizard) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (!uiState.hasCompletedWizard) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else status.cardBorder),
        modifier =
          Modifier.weight(1f)
            .heightIn(min = 50.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onOpenWizard()
            }
            .testTag("home_wizard_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(imageVector = Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
          Text(
            text = "গাইডেড উইজার্ড",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, status.cardBorder),
        modifier =
          Modifier.weight(1f)
            .heightIn(min = 50.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onOpenDiagnostics()
            }
            .testTag("home_diagnostics_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(imageVector = Icons.Rounded.NetworkCheck, contentDescription = null, tint = status.safe, modifier = Modifier.size(20.dp))
          Text(
            text = "ডায়াগনস্টিকস",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }

  val verdictCard: @Composable () -> Unit = {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            ReadinessGauge(percent = uiState.readinessPercent)

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              VerdictBadge(verdict = profile.verdict)
              Text(
                text = profile.verdict.detailBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniCountChip(
                  label = "যাচাই",
                  count = uiState.verifiedCount,
                  color = status.safe,
                  bgColor = status.safeContainer,
                )
                MiniCountChip(
                  label = "ঝুঁকি",
                  count = uiState.flaggedCount,
                  color = status.critical,
                  bgColor = status.criticalContainer,
                )
                MiniCountChip(
                  label = "বাকি",
                  count = uiState.pendingCount,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  bgColor = MaterialTheme.colorScheme.surfaceVariant,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onOpenExport,
              border = BorderStroke(1.dp, status.cardBorder),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("home_export_button"),
            ) {
              Icon(imageVector = Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("রিপোর্ট এক্সপোর্ট", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = if (uiState.profiles.size >= 2) onOpenCompare else onOpenProfiles,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("home_compare_cta_button"),
            ) {
              Icon(
                imageVector = if (uiState.profiles.size >= 2) Icons.Rounded.CompareArrows else Icons.Rounded.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (uiState.profiles.size >= 2) "তুলনা (${uiState.profiles.size})" else "নতুন প্রোফাইল",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }

  val costCard: @Composable () -> Unit = {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, status.cardBorder),
      modifier =
        Modifier.fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .clickable {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenCalculator()
          }
          .testTag("home_cost_snapshot_card"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(status.warningContainer),
        ) {
          Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = status.warning,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "মাসিক মোট খরচ ও ব্রেক-ইভেন",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              "${calc.currency.symbol}${String.format(Locale.US, fmt, calc.monthlyTotalCost)}/মাস • ${calc.watts.toInt()}W (${calc.dailyHours.toInt()} ঘণ্টা/দিন)",
            style = MaterialTheme.typography.labelMedium,
            color = status.warning,
          )
          Text(
            text =
              "ব্রেক-ইভেন আয়: ${calc.currency.symbol}${String.format(Locale.US, fmt, calc.breakEvenMonthlyPayout)} • চার্ট দেখতে ট্যাপ করুন",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "ক্যালকুলেটর খুলুন",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }

  val vulnerabilitiesSection: @Composable () -> Unit = {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "মূল কারিগরি দুর্বলতাসমূহ",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "৪টি ক্ষেত্র",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      val vulns = NodeAuditContent.vulnerabilities
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          VulnerabilityQuickCard(
            spec = vulns[0],
            icon = Icons.Rounded.Memory,
            onClick = { onOpenVulnerability(vulns[0].id) },
            modifier = Modifier.weight(1f),
          )
          VulnerabilityQuickCard(
            spec = vulns[1],
            icon = Icons.Rounded.Hub,
            onClick = { onOpenVulnerability(vulns[1].id) },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          VulnerabilityQuickCard(
            spec = vulns[2],
            icon = Icons.Rounded.WifiOff,
            onClick = { onOpenVulnerability(vulns[2].id) },
            modifier = Modifier.weight(1f),
          )
          VulnerabilityQuickCard(
            spec = vulns[3],
            icon = Icons.Rounded.Security,
            onClick = { onOpenVulnerability(vulns[3].id) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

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
          item {
            ProfileSwitcherBar(
              activeProfile = profile,
              profileCount = uiState.profiles.size,
              onOpenProfiles = onOpenProfiles,
              onOpenCompare = onOpenCompare,
            )
          }
          item {
            HeroBannerCard(
              platformName = profile.platformName,
              onOpenChecklist = onOpenChecklist,
              onOpenArchitecture = { onOpenVulnerability(NodeAuditContent.vulnerabilities.first().id) },
            )
          }
          item { verdictCard() }
          item { TopActionsCard(actions = topActions, onActionClick = onActionRecommendation) }
          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item { BackupReminderBanner(lastBackupTimestampMs = uiState.lastBackupTimestampMs, onOpenBackup = onOpenBackup) }
          item { quickStrip() }
          item { costCard() }
          item { vulnerabilitiesSection() }
          item { BandwidthComparisonCard(onExploreClick = { onOpenVulnerability("memory_bandwidth") }) }
          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          ProfileSwitcherBar(
            activeProfile = profile,
            profileCount = uiState.profiles.size,
            onOpenProfiles = onOpenProfiles,
            onOpenCompare = onOpenCompare,
          )
        }
        item { BackupReminderBanner(lastBackupTimestampMs = uiState.lastBackupTimestampMs, onOpenBackup = onOpenBackup) }
        item {
          HeroBannerCard(
            platformName = profile.platformName,
            onOpenChecklist = onOpenChecklist,
            onOpenArchitecture = { onOpenVulnerability(NodeAuditContent.vulnerabilities.first().id) },
          )
        }
        item { quickStrip() }
        item { verdictCard() }
        item { TopActionsCard(actions = topActions, onActionClick = onActionRecommendation) }
        item { costCard() }
        item { vulnerabilitiesSection() }
        item { BandwidthComparisonCard(onExploreClick = { onOpenVulnerability("memory_bandwidth") }) }
        item { Spacer(modifier = Modifier.height(8.dp)) }
      }
    }
  }
}

@Composable
private fun HeroBannerCard(
  platformName: String,
  onOpenChecklist: () -> Unit,
  onOpenArchitecture: () -> Unit,
) {
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_p2p_hero_1798646842791)
    else null

  Surface(
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, NodeAuditThemeDefaults.statusPalette.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
      AsyncImage(
        model = R.drawable.img_p2p_hero_1798646842791,
        contentDescription = stringResource(R.string.cd_hero_banner),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )

      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                colorStops =
                  arrayOf(
                    0f to Color(0xEC070E1A),
                    0.58f to Color(0xC2070E1A),
                    1f to Color(0x55070E1A),
                  ),
              ),
            ),
      )

      Column(
        modifier = Modifier.matchParentSize().padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color(0x3322D3EE),
          border = BorderStroke(1.dp, Color(0x6622D3EE)),
        ) {
          Text(
            text = "$platformName • P2P AI অডিট স্যুট",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF67E8F9),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "পাইলটে যুক্ত হওয়ার আগে\nতথ্যভিত্তিক সিদ্ধান্ত নিন",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
          Text(
            text = "প্রোফাইল তুলনা, ব্রেক-ইভেন চার্ট ও ফেইলওভার সিমুলেটর",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = onOpenChecklist,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("hero_start_audit_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "চেকলিস্ট", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = onOpenArchitecture,
              border = BorderStroke(1.dp, Color(0x88FFFFFF)),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("hero_open_arch_button"),
            ) {
              Text(text = "সিমুলেটর", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VulnerabilityQuickCard(
  spec: VulnerabilitySpec,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier =
      modifier
        .clip(MaterialTheme.shapes.large)
        .clickable(onClick = onClick)
        .testTag("home_vuln_card_${spec.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        SeverityBadge(severity = spec.severity)
      }
      Text(
        text = spec.shortTitleBn,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = spec.metricHighlight,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
      )
      Text(
        text = spec.metricLabelBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MiniCountChip(
  label: String,
  count: Int,
  color: Color,
  bgColor: Color,
) {
  Surface(shape = RoundedCornerShape(10.dp), color = bgColor) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "$count",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = color,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = color,
        maxLines = 1,
      )
    }
  }
}
