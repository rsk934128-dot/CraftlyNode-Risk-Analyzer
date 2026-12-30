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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.ui.theme.NodeAuditThemeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportBottomSheet(
  activeProfile: AuditProfile,
  profileCount: Int,
  onPreviewPdf: (includeComparison: Boolean) -> Unit,
  onExportPdf: (includeComparison: Boolean) -> Unit,
  onShareMarkdown: (includeComparison: Boolean) -> Unit,
  onCopyMarkdown: (includeComparison: Boolean) -> Unit,
  onExportCsv: (includeAllProfiles: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  var includeComparison by remember { mutableStateOf(profileCount >= 2) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = "অডিট রিপোর্ট এক্সপোর্ট",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${activeProfile.name} • চার্টসহ অফলাইন PDF ও Markdown",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (profileCount >= 2) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "সব প্রোফাইলের তুলনা যুক্ত করুন",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$profileCount টি প্রোফাইলের Side-by-Side সারণি রিপোর্টে থাকবে",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = includeComparison,
              onCheckedChange = { includeComparison = it },
              modifier = Modifier.testTag("export_include_compare_switch"),
            )
          }
        }
      }

      ExportActionRow(
        icon = Icons.Rounded.Visibility,
        iconTint = status.warning,
        iconBg = status.warningContainer,
        title = "PDF লাইভ প্রিভিউ দেখুন",
        subtitle = "শেয়ার করার আগে অ্যাপের ভেতরেই চার্ট ও পৃষ্ঠাগুলো দেখে নিন",
        testTag = "export_pdf_preview_button",
        onClick = {
          onDismiss()
          onPreviewPdf(includeComparison)
        },
      )

      ExportActionRow(
        icon = Icons.Rounded.PictureAsPdf,
        iconTint = status.critical,
        iconBg = status.criticalContainer,
        title = "PDF রিপোর্ট এক্সপোর্ট ও শেয়ার",
        subtitle = "প্রস্তুতি গেজ, ১২ মাসের চার্ট ও চেকলিস্টসহ A4 PDF",
        testTag = "export_pdf_button",
        onClick = {
          onDismiss()
          onExportPdf(includeComparison)
        },
      )

      ExportActionRow(
        icon = Icons.Rounded.Description,
        iconTint = MaterialTheme.colorScheme.primary,
        iconBg = MaterialTheme.colorScheme.primaryContainer,
        title = "Markdown (.md) শেয়ার করুন",
        subtitle = "GitHub, Notion বা নোট অ্যাপের জন্য ফরম্যাটেড টেক্সট",
        testTag = "export_markdown_share_button",
        onClick = {
          onDismiss()
          onShareMarkdown(includeComparison)
        },
      )

      ExportActionRow(
        icon = Icons.Outlined.ContentCopy,
        iconTint = status.safe,
        iconBg = status.safeContainer,
        title = "Markdown ক্লিপবোর্ডে কপি করুন",
        subtitle = "দ্রুত মেসেজ, ডকুমেন্ট বা চ্যাটে পেস্ট করার জন্য",
        testTag = "export_markdown_copy_button",
        onClick = {
          onDismiss()
          onCopyMarkdown(includeComparison)
        },
      )

      ExportActionRow(
        icon = Icons.Rounded.TableChart,
        iconTint = MaterialTheme.colorScheme.secondary,
        iconBg = MaterialTheme.colorScheme.secondaryContainer,
        title = "CSV স্প্রেডশিট এক্সপোর্ট",
        subtitle = "Excel বা Google Sheets-এ বিশ্লেষণের জন্য (বাংলা UTF-8 BOM সহ)",
        testTag = "export_csv_button",
        onClick = {
          onDismiss()
          onExportCsv(includeComparison)
        },
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onDismiss) { Text("বাতিল") }
      }
    }
  }
}

@Composable
private fun ExportActionRow(
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border = BorderStroke(1.dp, status.cardBorder),
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 60.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(imageVector = Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
  }
}
