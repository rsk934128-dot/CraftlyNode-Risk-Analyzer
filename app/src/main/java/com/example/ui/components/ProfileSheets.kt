package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.data.CurrencyMode
import com.example.data.defaultProfileTemplates
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileManagerBottomSheet(
  profiles: List<AuditProfile>,
  activeProfileId: String,
  onSelectProfile: (String) -> Unit,
  onCreateProfile: (name: String, platform: String, hardware: String, watts: Float, duplicate: Boolean) -> Unit,
  onUpdateProfile: (id: String, name: String, platform: String, hardware: String) -> Unit,
  onDeleteProfile: (String) -> Unit,
  onOpenCompare: () -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  var showCreateDialog by remember { mutableStateOf(false) }
  var duplicateMode by remember { mutableStateOf(false) }
  var editingProfile by remember { mutableStateOf<AuditProfile?>(null) }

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
            text = "অডিট প্রোফাইলসমূহ",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "একাধিক প্ল্যাটফর্ম বা পিসি আলাদাভাবে অডিট ও তুলনা করুন",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (profiles.size >= 2) {
          TextButton(
            onClick = {
              onDismiss()
              onOpenCompare()
            },
            modifier = Modifier.testTag("sheet_open_compare_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CompareArrows,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("তুলনা")
          }
        }
      }

      profiles.forEach { profile ->
        val isActive = profile.id == activeProfileId
        val calc = profile.calculator
        val fmt = if (calc.currency == CurrencyMode.USD) "%.2f" else "%.0f"
        val costText = "${calc.currency.symbol}${String.format(Locale.US, fmt, calc.monthlyTotalCost)}"

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) MaterialTheme.colorScheme.primary else status.cardBorder),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSelectProfile(profile.id) }
              .testTag("profile_row_${profile.id}"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (isActive) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "সক্রিয় প্রোফাইল",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = profile.name,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${profile.platformName} • ${profile.hardwareLabel}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = { editingProfile = profile },
                modifier = Modifier.testTag("edit_profile_${profile.id}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = "প্রোফাইল সম্পাদনা",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
              if (profiles.size > 1) {
                IconButton(
                  onClick = { onDeleteProfile(profile.id) },
                  modifier = Modifier.testTag("delete_profile_${profile.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "প্রোফাইল মুছুন",
                    tint = status.critical,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              VerdictBadge(verdict = profile.verdict)
              Text(
                text = "স্কোর ${profile.readinessPercent}% • খরচ $costText/মাস",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = {
            duplicateMode = false
            showCreateDialog = true
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("create_profile_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("নতুন প্রোফাইল")
        }
        OutlinedButton(
          onClick = {
            duplicateMode = true
            showCreateDialog = true
          },
          border = BorderStroke(1.dp, status.cardBorder),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("duplicate_profile_button"),
        ) {
          Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("কপি করুন")
        }
      }
    }
  }

  if (showCreateDialog) {
    val active = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.first()
    var selectedTemplate by remember { mutableStateOf(defaultProfileTemplates.first()) }
    var name by remember {
      mutableStateOf(
        if (duplicateMode) "${active.name} (কপি)" else selectedTemplate.defaultName
      )
    }
    var platform by remember {
      mutableStateOf(if (duplicateMode) active.platformName else selectedTemplate.platformName)
    }
    var hardware by remember {
      mutableStateOf(if (duplicateMode) active.hardwareLabel else selectedTemplate.hardwareLabel)
    }
    var watts by remember {
      mutableFloatStateOf(if (duplicateMode) active.calculator.watts else selectedTemplate.defaultWatts)
    }

    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = {
        Text(if (duplicateMode) "সক্রিয় প্রোফাইল কপি করুন" else "নতুন অডিট প্রোফাইল")
      },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (!duplicateMode) {
            Text(
              text = "দ্রুত টেমপ্লেট বেছে নিন",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              defaultProfileTemplates.forEach { tpl ->
                FilterChip(
                  selected = selectedTemplate.id == tpl.id,
                  onClick = {
                    selectedTemplate = tpl
                    name = tpl.defaultName
                    platform = tpl.platformName
                    hardware = tpl.hardwareLabel
                    watts = tpl.defaultWatts
                  },
                  label = { Text(tpl.labelBn) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("প্রোফাইলের নাম") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
          )
          OutlinedTextField(
            value = platform,
            onValueChange = { platform = it },
            label = { Text("প্ল্যাটফর্ম (যেমন Craftly Robot / Petals)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_platform_input"),
          )
          OutlinedTextField(
            value = hardware,
            onValueChange = { hardware = it },
            label = { Text("হার্ডওয়্যার (যেমন গেমিং পিসি 350W)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_hardware_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onCreateProfile(name, platform, hardware, watts, duplicateMode)
            showCreateDialog = false
          },
          modifier = Modifier.testTag("confirm_create_profile_button"),
        ) {
          Text("তৈরি করুন")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("বাতিল") }
      },
    )
  }

  editingProfile?.let { profile ->
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var platform by remember(profile.id) { mutableStateOf(profile.platformName) }
    var hardware by remember(profile.id) { mutableStateOf(profile.hardwareLabel) }

    AlertDialog(
      onDismissRequest = { editingProfile = null },
      title = { Text("প্রোফাইল সম্পাদনা") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("প্রোফাইলের নাম") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = platform,
            onValueChange = { platform = it },
            label = { Text("প্ল্যাটফর্ম") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = hardware,
            onValueChange = { hardware = it },
            label = { Text("হার্ডওয়্যার") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateProfile(profile.id, name, platform, hardware)
            editingProfile = null
          },
        ) {
          Text("সংরক্ষণ")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingProfile = null }) { Text("বাতিল") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCompareBottomSheet(
  profiles: List<AuditProfile>,
  onSelectProfile: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val bestProfile =
    remember(profiles) {
      profiles.maxByOrNull { p ->
        val scorePart = p.readinessPercent
        val riskPenalty = p.flaggedCount * 15
        val costPenalty = (p.calculator.monthlyTotalCost / 100f).coerceAtMost(25f)
        scorePart - riskPenalty - costPenalty
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "প্রোফাইল তুলনামূলক বিশ্লেষণ",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "পাশাপাশি স্কোর, ঝুঁকি ও মাসিক খরচ মিলিয়ে সেরা সিদ্ধান্ত নিন",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (bestProfile != null && profiles.size >= 2) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = status.safeContainer,
          border = BorderStroke(1.dp, status.safe.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.EmojiEvents,
              contentDescription = null,
              tint = status.safe,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "তুলনামূলক সেরা বিকল্প",
                style = MaterialTheme.typography.labelLarge,
                color = status.safe,
              )
              Text(
                text = "${bestProfile.name} (${bestProfile.readinessPercent}% স্কোর, ${bestProfile.flaggedCount}টি ঝুঁকিপূর্ণ)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (profiles.size >= 2) {
        ComparisonRadarChart(profiles = profiles)
      }

      // Horizontal scrollable comparison cards
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        profiles.forEach { profile ->
          val calc = profile.calculator
          val fmt = if (calc.currency == CurrencyMode.USD) "%.2f" else "%.0f"
          val isBest = profile.id == bestProfile?.id
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(if (isBest) 1.5.dp else 1.dp, if (isBest) status.safe else status.cardBorder),
            modifier =
              Modifier.width(215.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  onSelectProfile(profile.id)
                  onDismiss()
                },
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = profile.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${profile.platformName} • ${profile.hardwareLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              VerdictBadge(verdict = profile.verdict)
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              CompareMetricRow("প্রস্তুতির স্কোর", "${profile.readinessPercent}%")
              CompareMetricRow("যাচাইকৃত", "${profile.verifiedCount}/${profile.totalItemsCount}")
              CompareMetricRow("ঝুঁকিপূর্ণ", "${profile.flaggedCount} টি")
              CompareMetricRow(
                "মোট খরচ/মাস",
                "${calc.currency.symbol}${String.format(Locale.US, fmt, calc.monthlyTotalCost)}",
              )
              CompareMetricRow(
                "ব্রেক-ইভেন আয়",
                "${calc.currency.symbol}${String.format(Locale.US, fmt, calc.breakEvenMonthlyPayout)}",
              )
              val netSign = if (calc.netMonthlyBalance < 0f) "-" else "+"
              CompareMetricRow(
                "নিট ব্যালেন্স",
                "$netSign${calc.currency.symbol}${String.format(Locale.US, fmt, abs(calc.netMonthlyBalance))}",
              )
              CompareMetricRow("থার্মাল চাপ", "${calc.thermalLoadScore}%")
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onDismiss) { Text("বন্ধ করুন") }
      }
    }
  }
}

@Composable
private fun CompareMetricRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
