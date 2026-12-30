package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CheckStatus
import com.example.data.CurrencyMode
import com.example.data.HardwarePreset
import com.example.data.defaultProfileTemplates
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GuidedAuditWizardSheet(
  onFinish: (
    platformName: String,
    hardwareLabel: String,
    watts: Float,
    dailyHours: Float,
    quickStatuses: Map<String, CheckStatus>,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  var step by remember { mutableIntStateOf(0) } // 0..3
  var selectedTemplate by remember { mutableStateOf(defaultProfileTemplates.first()) }
  var platformName by remember { mutableStateOf(selectedTemplate.platformName) }
  var selectedPreset by remember { mutableStateOf(HardwarePreset.OFFICE_PC) }
  var dailyHours by remember { mutableFloatStateOf(8f) }

  val quickQuestions =
    remember {
      listOf(
        "si_1" to "ক্লায়েন্ট অ্যাপটি কি Docker/Sandbox-এ চলে?",
        "ec_1" to "পাইলট পেমেন্টের শর্ত কি লিখিত ও নিশ্চিত?",
        "nf_1" to "রাউটারে কোনো ইনকামিং পোর্ট ওপেন লাগছে না?",
      )
    }
  val quickAnswers = remember { mutableStateMapOf<String, CheckStatus>() }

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
        Text(
          text = "গাইডেড অডিট উইজার্ড",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "ধাপ ${step + 1}/4",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      LinearProgressIndicator(
        progress = { (step + 1) / 4f },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        strokeCap = StrokeCap.Round,
        modifier = Modifier.fillMaxWidth().height(6.dp),
      )

      when (step) {
        0 -> {
          Text(
            text = "কোন P2P এআই প্ল্যাটফর্মটি যাচাই করতে চান?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            defaultProfileTemplates.forEach { tpl ->
              FilterChip(
                selected = selectedTemplate.id == tpl.id,
                onClick = {
                  selectedTemplate = tpl
                  platformName = tpl.platformName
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
          OutlinedTextField(
            value = platformName,
            onValueChange = { platformName = it },
            label = { Text("প্ল্যাটফর্মের নাম") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        1 -> {
          Text(
            text = "কোন হার্ডওয়্যার ও কত ঘণ্টা চালাবেন?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HardwarePreset.entries.forEach { preset ->
              FilterChip(
                selected = selectedPreset == preset,
                onClick = { selectedPreset = preset },
                label = { Text(preset.labelBn) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("দৈনিক চালানোর সময়", style = MaterialTheme.typography.bodyMedium)
            Text(
              "${dailyHours.toInt()} ঘণ্টা/দিন",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(value = dailyHours, onValueChange = { dailyHours = it }, valueRange = 1f..24f)
          val estKwh = (selectedPreset.watts * dailyHours * 30f) / 1000f
          val estCost = estKwh * CurrencyMode.BDT.defaultRate
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = status.warningContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "আনুমানিক বিদ্যুৎ বিল: ৳${String.format(Locale.US, "%.0f", estCost)}/মাস (${String.format(Locale.US, "%.1f", estKwh)} kWh)",
              style = MaterialTheme.typography.labelLarge,
              color = status.warning,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        2 -> {
          Text(
            text = "৩টি দ্রুত নিরাপত্তা ও আর্থিক প্রশ্ন",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          quickQuestions.forEach { (id, question) ->
            val current = quickAnswers[id] ?: CheckStatus.PENDING
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, status.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(question, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(
                    CheckStatus.VERIFIED to "হ্যাঁ",
                    CheckStatus.FLAGGED to "না (ঝুঁকি)",
                    CheckStatus.PENDING to "অজানা",
                  ).forEach { (st, label) ->
                    FilterChip(
                      selected = current == st,
                      onClick = { quickAnswers[id] = st },
                      label = { Text(label) },
                      modifier = Modifier.heightIn(min = 48.dp),
                    )
                  }
                }
              }
            }
          }
        }

        else -> {
          val flagged = quickAnswers.values.count { it == CheckStatus.FLAGGED }
          val verified = quickAnswers.values.count { it == CheckStatus.VERIFIED }
          Text(
            text = "আপনার প্রাথমিক ফলাফল প্রস্তুত!",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(14.dp),
            color =
              when {
                flagged >= 1 -> status.criticalContainer
                verified == 3 -> status.safeContainer
                else -> status.warningContainer
              },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text =
                  when {
                    flagged >= 1 -> "উচ্চ সতর্কতা: $flagged টি গুরুত্বপূর্ণ ঝুঁকি ধরা পড়েছে"
                    verified == 3 -> "ভালো শুরু! বাকি চেকলিস্টগুলোও সম্পূর্ণ করুন"
                    else -> "আরও যাচাই প্রয়োজন — সবগুলো প্রশ্ন নিশ্চিত করুন"
                  },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$platformName • ${selectedPreset.labelBn} • ${dailyHours.toInt()} ঘণ্টা/দিন",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Text(
            text = "সম্পন্ন করলে এই সেটিংসগুলো আপনার বর্তমান প্রোফাইলে প্রয়োগ করা হবে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (step > 0) {
          OutlinedButton(
            onClick = { step-- },
            modifier = Modifier.heightIn(min = 48.dp),
          ) { Text("পেছনে") }
        } else {
          TextButton(onClick = onDismiss) { Text("পরে করব") }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = {
            if (step < 3) {
              step++
            } else {
              onFinish(
                platformName.ifBlank { selectedTemplate.platformName },
                selectedPreset.labelBn,
                selectedPreset.watts,
                dailyHours,
                quickAnswers.toMap(),
              )
            }
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("wizard_next_finish_button"),
        ) {
          Text(if (step < 3) "পরবর্তী" else "প্রোফাইলে প্রয়োগ করুন")
        }
      }
    }
  }
}
