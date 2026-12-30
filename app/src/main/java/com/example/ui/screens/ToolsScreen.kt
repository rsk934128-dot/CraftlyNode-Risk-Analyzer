package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DePinDirectory
import com.example.data.DePinPlatformInfo
import com.example.data.DeviceDiagnosticsSnapshot
import com.example.data.HardeningStep
import com.example.data.KnowledgeContent
import com.example.data.NetworkProbeResult
import com.example.data.ToolsSection
import com.example.ui.NodeAuditUiState
import com.example.ui.components.DePinPlatformCard
import com.example.ui.components.LatencySparklineChart
import com.example.ui.components.MultiHostBenchmarkChart
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults
import com.example.util.NetworkLatencyProbe
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolsScreen(
  uiState: NodeAuditUiState,
  onSelectSection: (ToolsSection) -> Unit,
  onRefreshDevice: () -> Unit,
  onRunNetworkProbe: (String) -> Unit,
  onRunMultiHostBenchmark: () -> Unit,
  onApplyProbeToSimulator: () -> Unit,
  onCreateProfileFromPlatform: (DePinPlatformInfo) -> Unit,
  onSaveBackupFile: () -> Unit,
  onOpenRestoreFile: () -> Unit,
  onShareBackupJson: () -> Unit,
  onCopyBackupJson: () -> Unit,
  onOpenWizard: () -> Unit,
  onCopySnippet: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  var probeHost by remember { mutableStateOf("1.1.1.1") }
  var glossaryQuery by remember { mutableStateOf("") }
  var glossaryCategory by remember { mutableStateOf("সব") }

  LaunchedEffect(Unit) {
    if (uiState.deviceDiagnostics == null) onRefreshDevice()
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Section Header + Pill Navigation
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "ডায়াগনস্টিকস ও টুলকিট",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ToolsSection.entries, key = { it.name }) { section ->
            FilterChip(
              selected = uiState.selectedToolsSection == section,
              onClick = { onSelectSection(section) },
              label = { Text(section.labelBn) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.heightIn(min = 48.dp).testTag("tools_tab_${section.name.lowercase()}"),
            )
          }
        }
      }
    }

    when (uiState.selectedToolsSection) {
      ToolsSection.DIAGNOSTICS -> {
        item {
          DeviceDiagnosticsCard(
            snapshot = uiState.deviceDiagnostics,
            onRefresh = onRefreshDevice,
          )
        }
        item {
          NetworkLatencyTesterCard(
            host = probeHost,
            onHostChange = { probeHost = it },
            isRunning = uiState.isProbeRunning,
            isBenchmarkRunning = uiState.isBenchmarkRunning,
            progressSamples = uiState.probeLiveSamples,
            result = uiState.lastProbeResult,
            benchmarkResults = uiState.benchmarkResults,
            onRunProbe = { onRunNetworkProbe(probeHost) },
            onRunBenchmark = onRunMultiHostBenchmark,
            onApplyToSimulator = onApplyProbeToSimulator,
          )
        }
      }

      ToolsSection.PLATFORMS -> {
        item {
          Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "DePIN প্ল্যাটফর্ম তুলনা ডিরেক্টরি",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "জনপ্রিয় ৬টি নেটওয়ার্কের ওপেন-সোর্স অবস্থা, প্রাইভেসি ঝুঁকি ও হার্ডওয়্যার চাহিদা দেখে সরাসরি অডিট প্রোফাইল তৈরি করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        items(DePinDirectory.platforms, key = { it.id }) { platform ->
          DePinPlatformCard(
            platform = platform,
            onCreateProfile = onCreateProfileFromPlatform,
          )
        }
      }

      ToolsSection.BACKUP -> {
        item {
          val lastMs = uiState.lastBackupTimestampMs
          val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
          val isStale = lastMs == 0L || (System.currentTimeMillis() - lastMs) > sevenDaysMs
          val backupStatusText =
            if (lastMs == 0L) {
              "এখনো ব্যাকআপ নেওয়া হয়নি"
            } else {
              val days = ((System.currentTimeMillis() - lastMs).coerceAtLeast(0L)) / (24L * 60L * 60L * 1000L)
              val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date(lastMs))
              if (days == 0L) "আজ • $dateStr" else "$days দিন আগে • $dateStr"
            }

          Surface(
            shape = MaterialTheme.shapes.large,
            color = if (isStale) status.warningContainer else status.safeContainer,
            border = BorderStroke(1.dp, (if (isStale) status.warning else status.safe).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("backup_status_card"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "শেষ ব্যাকআপের সময়",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isStale) status.warning else status.safe,
                )
                Text(
                  text = backupStatusText,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
              ) {
                Text(
                  text = if (isStale) "ব্যাকআপ প্রয়োজন" else "সুরক্ষিত",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = if (isStale) status.warning else status.safe,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
        item {
          Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, status.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "সম্পূর্ণ অফলাইন JSON ব্যাকআপ ও রিস্টোর",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "আপনার ${uiState.profiles.size}টি প্রোফাইল, কাস্টম প্রশ্ন, নোট, ওজন ও অডিট ইতিহাস একটি JSON ফাইলে সংরক্ষণ বা পুনরুদ্ধার করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onSaveBackupFile,
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_save_file_button"),
                ) {
                  Icon(imageVector = Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("ফাইলে সংরক্ষণ")
                }
                OutlinedButton(
                  onClick = onOpenRestoreFile,
                  border = BorderStroke(1.dp, status.cardBorder),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_restore_file_button"),
                ) {
                  Icon(imageVector = Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("রিস্টোর")
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = onShareBackupJson,
                  border = BorderStroke(1.dp, status.cardBorder),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(imageVector = Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("JSON শেয়ার")
                }
                OutlinedButton(
                  onClick = onCopyBackupJson,
                  border = BorderStroke(1.dp, status.cardBorder),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                  Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("কপি করুন")
                }
              }
            }
          }
        }
      }

      ToolsSection.GUIDE -> {
        item {
          Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(imageVector = Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("গাইডেড অডিট উইজার্ড", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("৪টি সহজ ধাপে নতুন প্ল্যাটফর্ম ও হার্ডওয়্যার দ্রুত মূল্যায়ন করুন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Button(
                onClick = onOpenWizard,
                modifier = Modifier.heightIn(min = 48.dp).testTag("tools_launch_wizard_button"),
              ) { Text("শুরু") }
            }
          }
        }

        items(KnowledgeContent.hardeningSteps, key = { it.id }) { step ->
          HardeningStepCard(step = step, onCopySnippet = onCopySnippet)
        }
      }

      ToolsSection.GLOSSARY -> {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = glossaryQuery,
              onValueChange = { glossaryQuery = it },
              placeholder = { Text("শব্দ খুঁজুন (যেমন HBM, Jitter, TEE, VLAN)...") },
              leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
              trailingIcon = {
                if (glossaryQuery.isNotEmpty()) {
                  IconButton(onClick = { glossaryQuery = "" }) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "মুছুন")
                  }
                }
              },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("glossary_search_input"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(KnowledgeContent.glossaryCategories, key = { it }) { cat ->
                FilterChip(
                  selected = glossaryCategory == cat,
                  onClick = { glossaryCategory = cat },
                  label = { Text(cat) },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }
        }

        val filteredTerms =
          KnowledgeContent.glossaryTerms.filter { term ->
            val matchCat = glossaryCategory == "সব" || term.categoryBn == glossaryCategory
            val q = glossaryQuery.trim().lowercase(Locale.US)
            val matchQuery =
              q.isBlank() ||
                term.termEn.lowercase(Locale.US).contains(q) ||
                term.titleBn.contains(glossaryQuery.trim()) ||
                term.definitionBn.contains(glossaryQuery.trim())
            matchCat && matchQuery
          }

        if (filteredTerms.isEmpty()) {
          item {
            Text(
              text = "কোনো শব্দ খুঁজে পাওয়া যায়নি।",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          items(filteredTerms, key = { it.id }) { term ->
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, status.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = term.termEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                  )
                  Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                      text = term.categoryBn,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                Text(
                  text = term.titleBn,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = term.definitionBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(8.dp)) }
  }
}

@Composable
private fun DeviceDiagnosticsCard(
  snapshot: DeviceDiagnosticsSnapshot?,
  onRefresh: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("ডিভাইস হার্ডওয়্যার ও তাপমাত্রা", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
          Text(
            text = snapshot?.let { "${it.deviceModel} • ${it.androidVersion}" } ?: "রিডিং লোড হচ্ছে…",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_device_diag_button")) {
          Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "তথ্য হালনাগাদ করুন", tint = MaterialTheme.colorScheme.primary)
        }
      }

      if (snapshot != null) {
        val tempColor =
          when {
            snapshot.batteryTempC >= 40f -> status.critical
            snapshot.batteryTempC >= 35f -> status.warning
            else -> status.safe
          }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DiagTile(
            label = "ব্যাটারি তাপমাত্রা",
            value = "${String.format(Locale.US, "%.1f", snapshot.batteryTempC)}°C",
            sub = snapshot.batteryHealthBn,
            color = tempColor,
            modifier = Modifier.weight(1f),
          )
          DiagTile(
            label = "ব্যাটারি চার্জ",
            value = "${snapshot.batteryLevelPercent}%",
            sub = if (snapshot.isCharging) "চার্জ হচ্ছে" else "ব্যাটারি মোড",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DiagTile(
            label = "CPU কোর",
            value = "${snapshot.cpuCores} কোর",
            sub = snapshot.cpuArch,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          DiagTile(
            label = "নেটওয়ার্ক",
            value = snapshot.networkTypeBn,
            sub = "সক্রিয় লিংক",
            color = status.safe,
            modifier = Modifier.weight(1f),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("RAM ব্যবহার", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              "${snapshot.availableRamMb} MB ফাঁকা / ${snapshot.totalRamMb} MB",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          LinearProgressIndicator(
            progress = { snapshot.ramUsedPercent / 100f },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(7.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("স্টোরেজ ব্যবহার", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              "${String.format(Locale.US, "%.1f", snapshot.storageFreeGb)} GB ফাঁকা / ${String.format(Locale.US, "%.1f", snapshot.storageTotalGb)} GB",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          LinearProgressIndicator(
            progress = { snapshot.storageUsedPercent / 100f },
            color = status.warning,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(7.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetworkLatencyTesterCard(
  host: String,
  onHostChange: (String) -> Unit,
  isRunning: Boolean,
  isBenchmarkRunning: Boolean,
  progressSamples: List<Int>,
  result: NetworkProbeResult?,
  benchmarkResults: List<NetworkProbeResult>,
  onRunProbe: () -> Unit,
  onRunBenchmark: () -> Unit,
  onApplyToSimulator: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Column {
        Text("রিয়েল নেটওয়ার্ক লেটেন্সি ও Jitter টেস্ট", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
          text = "বাস্তব TCP হ্যান্ডশেক RTT (ms), জিটার ও প্যাকেট লস পরিমাপ করুন",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NetworkLatencyProbe.presetHosts.forEach { preset ->
          FilterChip(
            selected = host.trim() == preset,
            onClick = { onHostChange(preset) },
            label = { Text(preset) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      OutlinedTextField(
        value = host,
        onValueChange = onHostChange,
        label = { Text("হোস্ট বা ডোমেইন (ডিফল্ট পোর্ট 443)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("probe_host_input"),
      )

      Button(
        onClick = onRunProbe,
        enabled = !isRunning && !isBenchmarkRunning,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("run_network_probe_button"),
      ) {
        if (isRunning) {
          CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
          Spacer(modifier = Modifier.width(8.dp))
          Text("পরিমাপ চলছে (${progressSamples.size}/6)...")
        } else {
          Icon(imageVector = Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("লেটেন্সি টেস্ট শুরু করুন")
        }
      }

      OutlinedButton(
        onClick = onRunBenchmark,
        enabled = !isRunning && !isBenchmarkRunning,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("run_multi_host_benchmark_button"),
      ) {
        if (isBenchmarkRunning) {
          CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(8.dp))
          Text("বেঞ্চমার্ক চলছে (${benchmarkResults.size}/3)...", color = MaterialTheme.colorScheme.primary)
        } else {
          Icon(imageVector = Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text("মাল্টি-হোস্ট বেঞ্চমার্ক (৩টি সার্ভার)", color = MaterialTheme.colorScheme.primary)
        }
      }

      if (benchmarkResults.isNotEmpty()) {
        MultiHostBenchmarkChart(results = benchmarkResults)
      }

      val samplesToShow = if (isRunning) progressSamples else result?.samplesMs.orEmpty()
      if (samplesToShow.size >= 2) {
        LatencySparklineChart(samples = samplesToShow)
      }

      result?.let { res ->
        if (res.errorBn != null) {
          Surface(shape = RoundedCornerShape(12.dp), color = status.criticalContainer, modifier = Modifier.fillMaxWidth()) {
            Text(res.errorBn, style = MaterialTheme.typography.bodySmall, color = status.critical, modifier = Modifier.padding(12.dp))
          }
        } else {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DiagTile("গড় RTT", "${res.avgMs}ms", "ন্যূনতম ${res.minMs}ms", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            DiagTile("জিটার", "${res.jitterMs}ms", "সর্বোচ্চ ${res.maxMs}ms", if (res.jitterMs >= 35) status.warning else status.safe, Modifier.weight(1f))
            DiagTile("লস", "${res.packetLossPercent}%", "${res.samplesMs.size} নমুনা", if (res.packetLossPercent > 0) status.critical else status.safe, Modifier.weight(1f))
          }
          OutlinedButton(
            onClick = onApplyToSimulator,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("apply_probe_to_sim_button"),
          ) {
            Icon(imageVector = Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(6.dp))
            Text("সিমুলেটরে ${res.avgMs}ms প্রয়োগ করুন", color = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }
  }
}

@Composable
private fun DiagTile(
  label: String,
  value: String,
  sub: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
        color = color,
        maxLines = 1,
      )
      Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
  }
}

@Composable
private fun HardeningStepCard(
  step: HardeningStep,
  onCopySnippet: (String) -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, status.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(imageVector = Icons.Rounded.Security, contentDescription = null, tint = status.safe, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text("${step.indexNumber}. ${step.titleBn}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
          Text(step.categoryEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      Text(step.summaryBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      step.commandSnippet?.let { cmd ->
        Surface(shape = RoundedCornerShape(10.dp), color = status.telemetrySurface, modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = cmd,
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onCopySnippet(cmd) }) {
              Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "কমান্ড কপি করুন", modifier = Modifier.size(18.dp))
            }
          }
        }
      }
      step.warningBn?.let { warn ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(imageVector = Icons.Rounded.WarningAmber, contentDescription = null, tint = status.warning, modifier = Modifier.size(16.dp).padding(top = 2.dp))
          Text(warn, style = MaterialTheme.typography.bodySmall, color = status.warning)
        }
      }
    }
  }
}
