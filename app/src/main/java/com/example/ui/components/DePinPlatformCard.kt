package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DePinPlatformInfo
import com.example.data.DePinPrivacyRisk
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DePinPlatformCard(
  platform: DePinPlatformInfo,
  onCreateProfile: (DePinPlatformInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val riskColor =
    when (platform.privacyRisk) {
      DePinPrivacyRisk.LOW -> status.safe
      DePinPrivacyRisk.MEDIUM -> status.warning
      DePinPrivacyRisk.HIGH -> status.critical
    }
  val riskBg =
    when (platform.privacyRisk) {
      DePinPrivacyRisk.LOW -> status.safeContainer
      DePinPrivacyRisk.MEDIUM -> status.warningContainer
      DePinPrivacyRisk.HIGH -> status.criticalContainer
    }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = modifier.fillMaxWidth().testTag("depin_card_${platform.id}"),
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = platform.name,
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${platform.categoryEn} • ~${platform.typicalWatts.toInt()}W",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Surface(shape = RoundedCornerShape(999.dp), color = riskBg) {
          Text(
            text = "প্রাইভেসি: ${platform.privacyRisk.labelBn}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = riskColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = platform.taglineBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (platform.isOpenSource) status.safeContainer else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (platform.isOpenSource) Icons.Rounded.Code else Icons.Rounded.Lock,
              contentDescription = null,
              tint = if (platform.isOpenSource) status.safe else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = if (platform.isOpenSource) "Open Source" else "Closed Source",
              style = MaterialTheme.typography.labelSmall,
              color = if (platform.isOpenSource) status.safe else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
          Text(
            text = platform.minHardwareBn,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(status.telemetrySurface)
            .padding(horizontal = 10.dp, vertical = 7.dp),
      ) {
        Text(
          text = "পেআউট মডেল: ${platform.payoutModelBn}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        platform.strengthsBn.forEach { s ->
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = status.safe,
              modifier = Modifier.size(14.dp).padding(top = 2.dp),
            )
            Text(s, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          }
        }
        platform.cautionsBn.forEach { c ->
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = status.warning,
              modifier = Modifier.size(14.dp).padding(top = 2.dp),
            )
            Text(c, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      Button(
        onClick = { onCreateProfile(platform) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("depin_audit_${platform.id}"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("অডিট প্রোফাইল তৈরি", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
