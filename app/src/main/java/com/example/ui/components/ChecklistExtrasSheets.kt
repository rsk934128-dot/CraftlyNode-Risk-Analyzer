package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.data.CurrencyMode
import com.example.data.NodeAuditContent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightTuningBottomSheet(
  profile: AuditProfile,
  onUpdateWeight: (categoryId: String, multiplier: Float) -> Unit,
  onResetWeights: () -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "বিভাগভিত্তিক গুরুত্ব (Weight) টিউনিং",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "প্রতিটি বিভাগের স্কোরিং গুণিতক (0.5x – 2.0x) পরিবর্তন করুন",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(
          onClick = onResetWeights,
          modifier = Modifier.testTag("reset_weights_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("ডিফল্ট")
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "বর্তমান ওয়েটেড স্কোর",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${profile.readinessPercent}%",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      NodeAuditContent.checklistCategories.forEach { category ->
        val mult = profile.categoryMultiplier(category.id)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          border = BorderStroke(1.dp, status.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${category.indexNumber}. ${category.titleBn}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = "${String.format(Locale.US, "%.1f", mult)}x",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Slider(
              value = mult,
              onValueChange = { onUpdateWeight(category.id, it) },
              valueRange = 0.5f..2.0f,
              steps = 5,
              modifier = Modifier.fillMaxWidth().testTag("weight_slider_${category.id}"),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Button(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
          Text("সম্পন্ন")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnapshotHistoryBottomSheet(
  profile: AuditProfile,
  onSaveSnapshot: (note: String) -> Unit,
  onDeleteSnapshot: (snapshotId: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val sdf = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US) }
  var draftNote by remember { mutableStateOf("") }
  val fmt = if (profile.calculator.currency == CurrencyMode.USD) "%.2f" else "%.0f"

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = "অডিট ইতিহাস ও স্ন্যাপশট",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${profile.name} • সময়ের সাথে অগ্রগতি ও ঝুঁকির পরিবর্তন দেখুন",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Save new snapshot card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, status.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = draftNote,
            onValueChange = { draftNote = it },
            label = { Text("স্ন্যাপশট নোট (ঐচ্ছিক)") },
            placeholder = { Text("যেমন: Docker টেস্টের পর আপডেট") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("snapshot_note_input"),
          )
          Button(
            onClick = {
              onSaveSnapshot(draftNote.trim())
              draftNote = ""
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_snapshot_button"),
          ) {
            Icon(imageVector = Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("বর্তমান অবস্থা সংরক্ষণ করুন (${profile.readinessPercent}%)")
          }
        }
      }

      if (profile.snapshots.isNotEmpty()) {
        AuditHistoryTrendChart(snapshots = profile.snapshots)
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      if (profile.snapshots.isEmpty()) {
        Text(
          text = "এখনো কোনো স্ন্যাপশট সংরক্ষিত নেই। উপরের বাটন ট্যাপ করে প্রথম রেকর্ড তৈরি করুন।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        profile.snapshots.reversed().forEach { snap ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, status.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "${snap.readinessPercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                  )
                  VerdictBadge(verdict = snap.verdict)
                }
                Text(
                  text = "${sdf.format(Date(snap.timestampMs))} • যাচাই ${snap.verifiedCount} | ঝুঁকি ${snap.flaggedCount} | খরচ ${profile.calculator.currency.symbol}${String.format(Locale.US, fmt, snap.monthlyTotalCost)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (snap.note.isNotBlank()) {
                  Text(
                    text = snap.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
              IconButton(
                onClick = { onDeleteSnapshot(snap.id) },
                modifier = Modifier.testTag("delete_snapshot_${snap.id}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = "স্ন্যাপশট মুছুন",
                  tint = status.critical,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
