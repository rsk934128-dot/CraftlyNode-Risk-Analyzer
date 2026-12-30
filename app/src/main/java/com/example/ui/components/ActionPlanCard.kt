package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RiskSeverity
import com.example.ui.theme.NodeAuditThemeDefaults
import com.example.util.ActionRecommendation

@Composable
fun TopActionsCard(
  actions: List<ActionRecommendation>,
  onActionClick: (ActionRecommendation) -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val haptics = LocalHapticFeedback.current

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
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = if (actions.isEmpty()) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
          contentDescription = null,
          tint = if (actions.isEmpty()) status.safe else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "করণীয় শীর্ষ ৩ পদক্ষেপ",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "১০০% অফলাইন রুল-ভিত্তিক অগ্রাধিকার পরামর্শ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (actions.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = status.safeContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "দারুণ! কোনো জরুরি ঝুঁকি বা অসম্পূর্ণ ব্যাকআপ সতর্কতা নেই।",
            style = MaterialTheme.typography.bodySmall,
            color = status.safe,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        actions.forEachIndexed { idx, action ->
          val accent =
            when (action.severity) {
              RiskSeverity.CRITICAL -> status.critical
              RiskSeverity.HIGH -> status.warning
              RiskSeverity.MEDIUM -> MaterialTheme.colorScheme.primary
            }
          val bg =
            when (action.severity) {
              RiskSeverity.CRITICAL -> status.criticalContainer
              RiskSeverity.HIGH -> status.warningContainer
              RiskSeverity.MEDIUM -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onActionClick(action)
                }
                .testTag("home_action_${action.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(26.dp).clip(CircleShape).background(bg),
              ) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = accent,
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = action.titleBn,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = action.detailBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = bg,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = action.actionLabelBn,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                    maxLines = 1,
                  )
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(12.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun BackupReminderBanner(
  lastBackupTimestampMs: Long,
  onOpenBackup: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
  val ageMs = if (lastBackupTimestampMs == 0L) Long.MAX_VALUE else (System.currentTimeMillis() - lastBackupTimestampMs).coerceAtLeast(0L)
  if (lastBackupTimestampMs > 0L && ageMs <= sevenDaysMs) return

  val status = NodeAuditThemeDefaults.statusPalette
  val message =
    if (lastBackupTimestampMs == 0L) {
      "এখনো কোনো JSON ব্যাকআপ নেওয়া হয়নি"
    } else {
      val days = (ageMs / (24L * 60L * 60L * 1000L)).coerceAtLeast(1L)
      "শেষ ব্যাকআপ $days দিন আগে — নতুন ব্যাকআপ নিন"
    }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = status.warningContainer,
    border = BorderStroke(1.dp, status.warning.copy(alpha = 0.45f)),
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onOpenBackup)
        .testTag("home_backup_reminder_banner"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Backup,
        contentDescription = null,
        tint = status.warning,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.labelMedium,
        color = status.warning,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "ব্যাকআপ",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = status.warning,
      )
    }
  }
}
