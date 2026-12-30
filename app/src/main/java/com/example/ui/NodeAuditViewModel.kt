package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.AuditPreferencesRepository
import com.example.data.AuditProfile
import com.example.data.AuditSnapshot
import com.example.data.CalculatorState
import com.example.data.CheckStatus
import com.example.data.CheckStatusFilter
import com.example.data.ChecklistItem
import com.example.data.CurrencyMode
import com.example.data.DePinPlatformInfo
import com.example.data.DeviceDiagnosticsSnapshot
import com.example.data.NetworkProbeResult
import com.example.data.NetworkProfile
import com.example.data.NodeAuditContent
import com.example.data.NodeHealth
import com.example.data.PipelineSimulationState
import com.example.data.ToolsSection
import com.example.util.DeviceDiagnosticsHelper
import com.example.util.NetworkLatencyProbe
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NodeAuditUiState(
  val currentTab: AppTab = AppTab.HOME,
  val selectedToolsSection: ToolsSection = ToolsSection.DIAGNOSTICS,
  val darkTheme: Boolean = true,
  val hasCompletedWizard: Boolean = false,
  val lastBackupTimestampMs: Long = 0L,
  val profiles: List<AuditProfile> = listOf(AuditProfile()),
  val activeProfileId: String = "default_craftly",
  val selectedVulnerabilityId: String = NodeAuditContent.vulnerabilities.first().id,
  val selectedCategoryFilterId: String? = null,
  val selectedStatusFilter: CheckStatusFilter = CheckStatusFilter.ALL,
  val simulation: PipelineSimulationState = PipelineSimulationState(),
  val deviceDiagnostics: DeviceDiagnosticsSnapshot? = null,
  val isProbeRunning: Boolean = false,
  val probeLiveSamples: List<Int> = emptyList(),
  val lastProbeResult: NetworkProbeResult? = null,
  val isBenchmarkRunning: Boolean = false,
  val benchmarkResults: List<NetworkProbeResult> = emptyList(),
  val showAboutSheet: Boolean = false,
  val showProfileSheet: Boolean = false,
  val showCompareSheet: Boolean = false,
  val showExportSheet: Boolean = false,
  val showWeightsSheet: Boolean = false,
  val showSnapshotsSheet: Boolean = false,
  val showWizardSheet: Boolean = false,
  val showSearchSheet: Boolean = false,
  val pdfPreviewUri: Uri? = null,
  val pdfPreviewTitle: String = "",
  val snackbarMessageBn: String? = null,
) {
  val activeProfile: AuditProfile
    get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull() ?: AuditProfile()

  val checkStatuses: Map<String, CheckStatus>
    get() = activeProfile.checkStatuses

  val categoryNotes: Map<String, String>
    get() = activeProfile.categoryNotes

  val calculator: CalculatorState
    get() = activeProfile.calculator

  val totalItemsCount: Int get() = activeProfile.totalItemsCount
  val verifiedCount: Int get() = activeProfile.verifiedCount
  val flaggedCount: Int get() = activeProfile.flaggedCount
  val naCount: Int get() = activeProfile.naCount
  val pendingCount: Int get() = activeProfile.pendingCount
  val readinessPercent: Int get() = activeProfile.readinessPercent
  val readinessLabelBn: String get() = activeProfile.readinessLabelBn
}

class NodeAuditViewModel(private val repository: AuditPreferencesRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(NodeAuditUiState())
  val uiState: StateFlow<NodeAuditUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.workspaceFlow.collect { stored ->
        _uiState.update { current ->
          current.copy(
            darkTheme = stored.darkTheme,
            hasCompletedWizard = stored.hasCompletedWizard,
            lastBackupTimestampMs = stored.lastBackupTimestampMs,
            profiles = stored.profiles,
            activeProfileId = stored.activeProfileId,
          )
        }
      }
    }
    startPipelineLoop()
  }

  private fun startPipelineLoop() {
    viewModelScope.launch {
      while (true) {
        val current = _uiState.value.simulation
        if (!current.isRunning) {
          delay(120L)
          continue
        }

        val stepDelay = 60L
        val safeStage = current.activeStage.coerceIn(0, current.layerCount - 1)
        val nodeHealth = current.nodeStates.getOrElse(safeStage) { NodeHealth.HEALTHY }

        if (nodeHealth == NodeHealth.DROPPED) {
          if (current.hasBackupFailover) {
            val failoverLatency = current.baseLatencyMs + 95 + (current.stragglerCount * 45)
            val nextStage = (safeStage + 1) % current.layerCount
            val finishedJob = nextStage == 0
            _uiState.update { state ->
              val sim = state.simulation
              state.copy(
                simulation =
                  sim.copy(
                    activeStage = nextStage,
                    progressInStage = 0f,
                    completedJobs = if (finishedJob) sim.completedJobs + 1 else sim.completedJobs,
                    failoverSaves = sim.failoverSaves + 1,
                    latencyHistoryMs = (sim.latencyHistoryMs + failoverLatency).takeLast(24),
                    lastEventMessageBn =
                      "নোড ${safeStage + 1} ড্রপআউট — ব্যাকআপ ফেইলওভারে জব রক্ষা হয়েছে (+95ms)",
                  )
              )
            }
            delay(520L)
            continue
          } else {
            val restartLatency = (current.baseLatencyMs * 4 + 260).coerceAtMost(980)
            _uiState.update { state ->
              val sim = state.simulation
              state.copy(
                simulation =
                  sim.copy(
                    activeStage = 0,
                    progressInStage = 0f,
                    restartedJobs = sim.restartedJobs + 1,
                    totalLostMs = sim.totalLostMs + 1200L,
                    latencyHistoryMs = (sim.latencyHistoryMs + restartLatency).takeLast(24),
                    lastEventMessageBn =
                      "নোড ${safeStage + 1} ড্রপআউট! ব্যাকআপ না থাকায় লেয়ার ১ থেকে রিস্টার্ট হয়েছে",
                  )
              )
            }
            delay(1150L)
            continue
          }
        }

        val isStragglerHere = nodeHealth == NodeHealth.STRAGGLER
        val durationMs =
          if (isStragglerHere) current.baseTickDelayMs * 3.1f else current.baseTickDelayMs.toFloat()

        val nextProgress = current.progressInStage + (stepDelay / durationMs)
        if (nextProgress >= 1f) {
          val nextStage = (safeStage + 1) % current.layerCount
          val finishedJob = nextStage == 0
          val jitter = ((safeStage * 7 + current.completedJobs * 3) % 15) - 6
          val sampleLatency =
            (current.baseLatencyMs +
                (if (isStragglerHere) 180 else 0) +
                (if (current.hasBackupFailover) 8 else 0) +
                jitter)
              .coerceAtLeast(8)

          _uiState.update { state ->
            val sim = state.simulation
            val nextHealth = sim.nodeStates.getOrElse(nextStage) { NodeHealth.HEALTHY }
            state.copy(
              simulation =
                sim.copy(
                  activeStage = nextStage,
                  progressInStage = 0f,
                  completedJobs = if (finishedJob) sim.completedJobs + 1 else sim.completedJobs,
                  stalledCycles = if (isStragglerHere) sim.stalledCycles + 1 else sim.stalledCycles,
                  totalLostMs =
                    if (isStragglerHere) sim.totalLostMs + (sim.baseTickDelayMs * 2) else sim.totalLostMs,
                  latencyHistoryMs = (sim.latencyHistoryMs + sampleLatency).takeLast(24),
                  lastEventMessageBn =
                    when {
                      nextHealth == NodeHealth.STRAGGLER ->
                        "Straggler নোড ${nextStage + 1}-এ পাইপলাইন ধীর হয়ে গেছে!"
                      nextHealth == NodeHealth.DROPPED && sim.hasBackupFailover ->
                        "নোড ${nextStage + 1}-এ ব্যাকআপ রাউটিং প্রস্তুত"
                      nextHealth == NodeHealth.DROPPED ->
                        "সতর্কতা: নোড ${nextStage + 1} বিচ্ছিন্ন — জব রিস্টার্ট হতে পারে"
                      finishedJob -> "প্রম্পট ইনফারেন্স চক্র সম্পন্ন (L1–L${sim.layerCount})"
                      else -> "লেয়ার ${nextStage + 1}-এ ইন্টারমিডিয়েট অ্যাক্টিভেশন প্রসেস হচ্ছে"
                    },
                )
            )
          }
        } else {
          _uiState.update { state ->
            state.copy(simulation = state.simulation.copy(progressInStage = nextProgress))
          }
        }

        delay(stepDelay)
      }
    }
  }

  private fun updateActiveProfile(transform: (AuditProfile) -> AuditProfile) {
    _uiState.update { state ->
      val updatedProfiles =
        state.profiles.map { profile ->
          if (profile.id == state.activeProfile.id) transform(profile) else profile
        }
      state.copy(profiles = updatedProfiles)
    }
    persistWorkspace()
  }

  private fun persistWorkspace() {
    val snapshot = _uiState.value
    viewModelScope.launch {
      repository.saveWorkspace(snapshot.profiles, snapshot.activeProfile.id)
    }
  }

  fun selectTab(tab: AppTab) { _uiState.update { it.copy(currentTab = tab) } }
  fun selectToolsSection(section: ToolsSection) { _uiState.update { it.copy(selectedToolsSection = section) } }
  fun openVulnerability(vulnerabilityId: String) {
    _uiState.update { it.copy(currentTab = AppTab.ARCHITECTURE, selectedVulnerabilityId = vulnerabilityId) }
  }
  fun selectVulnerability(vulnerabilityId: String) { _uiState.update { it.copy(selectedVulnerabilityId = vulnerabilityId) } }

  fun toggleDarkTheme() {
    val target = !_uiState.value.darkTheme
    _uiState.update { it.copy(darkTheme = target) }
    viewModelScope.launch { repository.setDarkTheme(target) }
  }

  fun setShowAboutSheet(visible: Boolean) { _uiState.update { it.copy(showAboutSheet = visible) } }
  fun setShowProfileSheet(visible: Boolean) { _uiState.update { it.copy(showProfileSheet = visible) } }
  fun setShowCompareSheet(visible: Boolean) { _uiState.update { it.copy(showCompareSheet = visible) } }
  fun setShowExportSheet(visible: Boolean) { _uiState.update { it.copy(showExportSheet = visible) } }
  fun setShowWeightsSheet(visible: Boolean) { _uiState.update { it.copy(showWeightsSheet = visible) } }
  fun setShowSnapshotsSheet(visible: Boolean) { _uiState.update { it.copy(showSnapshotsSheet = visible) } }
  fun setShowWizardSheet(visible: Boolean) { _uiState.update { it.copy(showWizardSheet = visible) } }
  fun setShowSearchSheet(visible: Boolean) { _uiState.update { it.copy(showSearchSheet = visible) } }
  fun showPdfPreview(uri: Uri, title: String) { _uiState.update { it.copy(pdfPreviewUri = uri, pdfPreviewTitle = title) } }
  fun dismissPdfPreview() { _uiState.update { it.copy(pdfPreviewUri = null, pdfPreviewTitle = "") } }
  fun showSnackbar(messageBn: String) { _uiState.update { it.copy(snackbarMessageBn = messageBn) } }
  fun clearSnackbar() { _uiState.update { it.copy(snackbarMessageBn = null) } }

  // --- Diagnostics & Network Probe ---

  fun refreshDeviceDiagnostics(context: Context) {
    val appCtx = context.applicationContext
    viewModelScope.launch {
      val snap = DeviceDiagnosticsHelper.readSnapshot(appCtx)
      _uiState.update { it.copy(deviceDiagnostics = snap) }
    }
  }

  fun runNetworkProbe(rawHost: String) {
    if (_uiState.value.isProbeRunning) return
    _uiState.update { it.copy(isProbeRunning = true, probeLiveSamples = emptyList()) }
    viewModelScope.launch {
      val result =
        NetworkLatencyProbe.runProbe(rawHost = rawHost, sampleCount = 6) { samples, _ ->
          _uiState.update { it.copy(probeLiveSamples = samples) }
        }
      _uiState.update {
        it.copy(
          isProbeRunning = false,
          lastProbeResult = result,
          snackbarMessageBn =
            if (result.errorBn == null) "পরিমাপ সম্পন্ন: গড় ${result.avgMs}ms, জিটার ${result.jitterMs}ms"
            else "নেটওয়ার্ক টেস্ট ব্যর্থ হয়েছে",
        )
      }
    }
  }

  fun applyProbeToSimulator() {
    val probe = _uiState.value.lastProbeResult ?: return
    if (probe.errorBn != null || probe.avgMs <= 0) return
    _uiState.update { state ->
      val sim = state.simulation
      state.copy(
        currentTab = AppTab.ARCHITECTURE,
        simulation =
          sim.copy(
            measuredLatencyOverrideMs = probe.avgMs,
            latencyHistoryMs = (sim.latencyHistoryMs + probe.samplesMs).takeLast(24),
            lastEventMessageBn = "বাস্তব পরিমাপ (${probe.host}: ${probe.avgMs}ms) সিমুলেটরে প্রয়োগ করা হয়েছে",
          ),
        snackbarMessageBn = "সিমুলেটরে ${probe.avgMs}ms প্রয়োগ করা হয়েছে",
      )
    }
  }

  fun runMultiHostBenchmark() {
    if (_uiState.value.isBenchmarkRunning) return
    _uiState.update { it.copy(isBenchmarkRunning = true, benchmarkResults = emptyList()) }
    viewModelScope.launch {
      val results =
        NetworkLatencyProbe.runMultiHostBenchmark(samplesPerHost = 4) { partial ->
          _uiState.update { it.copy(benchmarkResults = partial) }
        }
      val best = results.filter { it.errorBn == null }.minByOrNull { it.avgMs }
      _uiState.update {
        it.copy(
          isBenchmarkRunning = false,
          benchmarkResults = results,
          lastProbeResult = best ?: it.lastProbeResult,
          snackbarMessageBn =
            if (best != null) "বেঞ্চমার্ক সম্পন্ন — সেরা সার্ভার: ${best.host} (${best.avgMs}ms)"
            else "সব সার্ভারের সংযোগ ব্যর্থ হয়েছে",
        )
      }
    }
  }

  // --- Backup & Restore ---

  fun markBackupCompleted() {
    val now = System.currentTimeMillis()
    _uiState.update { it.copy(lastBackupTimestampMs = now) }
    viewModelScope.launch { repository.setLastBackupTimestamp(now) }
  }

  fun exportBackupJson(): String {
    val s = _uiState.value
    return repository.exportBackupJson(s.profiles, s.activeProfile.id, s.darkTheme)
  }

  fun importBackupJson(rawJson: String, replaceExisting: Boolean): Boolean {
    val parsed = repository.parseBackupJson(rawJson)
    return parsed.fold(
      onSuccess = { imported ->
        _uiState.update { state ->
          val merged =
            if (replaceExisting) {
              imported
            } else {
              val existingIds = state.profiles.map { it.id }.toSet()
              val renamed =
                imported.map { p ->
                  if (p.id in existingIds) p.copy(id = "imp_${UUID.randomUUID().toString().take(8)}")
                  else p
                }
              state.profiles + renamed
            }
          val nextActive =
            if (replaceExisting) imported.first().id else state.activeProfile.id
          state.copy(
            profiles = merged,
            activeProfileId = nextActive,
            snackbarMessageBn = "${imported.size}টি প্রোফাইল সফলভাবে রিস্টোর হয়েছে",
          )
        }
        persistWorkspace()
        true
      },
      onFailure = { err ->
        showSnackbar("ব্যাকআপ রিস্টোর ব্যর্থ: ${err.localizedMessage ?: "অবৈধ JSON"}")
        false
      },
    )
  }

  // --- Guided Wizard ---

  fun completeWizard(
    platformName: String,
    hardwareLabel: String,
    watts: Float,
    dailyHours: Float,
    quickStatuses: Map<String, CheckStatus>,
  ) {
    updateActiveProfile { profile ->
      profile.copy(
        name = "$platformName অডিট",
        platformName = platformName,
        hardwareLabel = hardwareLabel,
        checkStatuses = profile.checkStatuses + quickStatuses,
        calculator = profile.calculator.copy(watts = watts, dailyHours = dailyHours),
      )
    }
    _uiState.update {
      it.copy(
        hasCompletedWizard = true,
        showWizardSheet = false,
        snackbarMessageBn = "গাইডেড উইজার্ডের তথ্য প্রোফাইলে প্রয়োগ হয়েছে",
      )
    }
    viewModelScope.launch { repository.setWizardCompleted(true) }
  }

  // --- Multi-profile Management ---

  fun selectProfile(profileId: String) {
    if (_uiState.value.profiles.any { it.id == profileId }) {
      _uiState.update {
        it.copy(
          activeProfileId = profileId,
          showProfileSheet = false,
          selectedCategoryFilterId = null,
          selectedStatusFilter = CheckStatusFilter.ALL,
        )
      }
      persistWorkspace()
    }
  }

  fun createProfile(
    name: String,
    platformName: String,
    hardwareLabel: String,
    defaultWatts: Float,
    duplicateFromActive: Boolean = false,
  ) {
    val cleanName = name.trim().ifBlank { "নতুন অডিট প্রোফাইল" }
    val cleanPlatform = platformName.trim().ifBlank { "Custom P2P AI" }
    val cleanHardware = hardwareLabel.trim().ifBlank { "পিসি (${defaultWatts.toInt()}W)" }
    val newId = "profile_${UUID.randomUUID().toString().take(8)}"

    val newProfile =
      if (duplicateFromActive) {
        val base = _uiState.value.activeProfile
        base.copy(
          id = newId,
          name = cleanName,
          platformName = cleanPlatform,
          hardwareLabel = cleanHardware,
          createdAtMs = System.currentTimeMillis(),
          calculator = base.calculator.copy(watts = defaultWatts),
        )
      } else {
        AuditProfile(
          id = newId,
          name = cleanName,
          platformName = cleanPlatform,
          hardwareLabel = cleanHardware,
          createdAtMs = System.currentTimeMillis(),
          calculator = CalculatorState(watts = defaultWatts),
        )
      }

    _uiState.update { state ->
      state.copy(
        profiles = state.profiles + newProfile,
        activeProfileId = newId,
        showProfileSheet = false,
        snackbarMessageBn = "\"$cleanName\" প্রোফাইল তৈরি হয়েছে",
      )
    }
    persistWorkspace()
  }

  fun updateProfileMetadata(profileId: String, name: String, platformName: String, hardwareLabel: String) {
    val cleanName = name.trim()
    if (cleanName.isBlank()) return
    _uiState.update { state ->
      state.copy(
        profiles =
          state.profiles.map { profile ->
            if (profile.id == profileId) {
              profile.copy(
                name = cleanName,
                platformName = platformName.trim().ifBlank { profile.platformName },
                hardwareLabel = hardwareLabel.trim().ifBlank { profile.hardwareLabel },
              )
            } else profile
          },
        snackbarMessageBn = "প্রোফাইল তথ্য হালনাগাদ হয়েছে",
      )
    }
    persistWorkspace()
  }

  fun deleteProfile(profileId: String) {
    val current = _uiState.value
    if (current.profiles.size <= 1) {
      showSnackbar("কমপক্ষে ১টি প্রোফাইল থাকা আবশ্যক")
      return
    }
    val remaining = current.profiles.filterNot { it.id == profileId }
    val nextActive = if (current.activeProfileId == profileId) remaining.first().id else current.activeProfileId
    _uiState.update { it.copy(profiles = remaining, activeProfileId = nextActive, snackbarMessageBn = "প্রোফাইল মুছে ফেলা হয়েছে") }
    persistWorkspace()
  }

  // --- Checklist, N/A, Weights & Snapshots ---

  fun setCategoryFilter(categoryId: String?) { _uiState.update { it.copy(selectedCategoryFilterId = categoryId) } }
  fun setStatusFilter(filter: CheckStatusFilter) { _uiState.update { it.copy(selectedStatusFilter = filter) } }

  fun cycleCheckStatus(itemId: String) {
    val current = _uiState.value.checkStatuses[itemId] ?: CheckStatus.PENDING
    val next =
      when (current) {
        CheckStatus.PENDING -> CheckStatus.VERIFIED
        CheckStatus.VERIFIED -> CheckStatus.FLAGGED
        CheckStatus.FLAGGED -> CheckStatus.NOT_APPLICABLE
        CheckStatus.NOT_APPLICABLE -> CheckStatus.PENDING
      }
    setCheckStatus(itemId, next)
  }

  fun setCheckStatus(itemId: String, status: CheckStatus) {
    updateActiveProfile { profile -> profile.copy(checkStatuses = profile.checkStatuses + (itemId to status)) }
  }

  fun updateCategoryWeight(categoryId: String, multiplier: Float) {
    updateActiveProfile { profile ->
      profile.copy(categoryWeights = profile.categoryWeights + (categoryId to multiplier.coerceIn(0.5f, 2.0f)))
    }
  }

  fun resetCategoryWeights() {
    updateActiveProfile { profile -> profile.copy(categoryWeights = emptyMap()) }
    showSnackbar("বিভাগগুলোর ওজন ডিফল্টে (1.0x) ফিরিয়ে আনা হয়েছে")
  }

  fun saveSnapshot(note: String) {
    updateActiveProfile { p ->
      val snap =
        AuditSnapshot(
          id = "snap_${UUID.randomUUID().toString().take(8)}",
          timestampMs = System.currentTimeMillis(),
          readinessPercent = p.readinessPercent,
          verifiedCount = p.verifiedCount,
          flaggedCount = p.flaggedCount,
          naCount = p.naCount,
          monthlyTotalCost = p.calculator.monthlyTotalCost,
          netMonthlyBalance = p.calculator.netMonthlyBalance,
          verdict = p.verdict,
          note = note,
        )
      p.copy(snapshots = (p.snapshots + snap).takeLast(30))
    }
    showSnackbar("নতুন অডিট স্ন্যাপশট সংরক্ষিত হয়েছে")
  }

  fun deleteSnapshot(snapshotId: String) {
    updateActiveProfile { p -> p.copy(snapshots = p.snapshots.filterNot { it.id == snapshotId }) }
  }

  fun saveCategoryNote(categoryId: String, note: String) {
    updateActiveProfile { profile ->
      val updatedNotes = if (note.isBlank()) profile.categoryNotes - categoryId else profile.categoryNotes + (categoryId to note)
      profile.copy(categoryNotes = updatedNotes)
    }
  }

  fun addCustomChecklistItem(categoryId: String, questionBn: String, guidanceBn: String, severityWeight: Int) {
    val cleanQuestion = questionBn.trim()
    if (cleanQuestion.isBlank()) return
    val newItem =
      ChecklistItem(
        id = "custom_${UUID.randomUUID().toString().take(8)}",
        categoryId = categoryId,
        questionBn = cleanQuestion,
        guidanceBn = guidanceBn.trim().ifBlank { "ব্যবহারকারীর যোগ করা কাস্টম যাচাই প্রশ্ন" },
        severityWeight = severityWeight.coerceIn(4, 16),
        isCustom = true,
      )
    updateActiveProfile { profile ->
      profile.copy(
        customChecklistItems = profile.customChecklistItems + newItem,
        checkStatuses = profile.checkStatuses + (newItem.id to CheckStatus.PENDING),
      )
    }
    showSnackbar("কাস্টম প্রশ্ন যোগ করা হয়েছে")
  }

  fun updateCustomChecklistItem(itemId: String, questionBn: String, guidanceBn: String, severityWeight: Int) {
    val cleanQuestion = questionBn.trim()
    if (cleanQuestion.isBlank()) return
    updateActiveProfile { profile ->
      profile.copy(
        customChecklistItems =
          profile.customChecklistItems.map { item ->
            if (item.id == itemId) {
              item.copy(
                questionBn = cleanQuestion,
                guidanceBn = guidanceBn.trim().ifBlank { item.guidanceBn },
                severityWeight = severityWeight.coerceIn(4, 16),
              )
            } else item
          }
      )
    }
    showSnackbar("কাস্টম প্রশ্ন হালনাগাদ হয়েছে")
  }

  fun deleteCustomChecklistItem(itemId: String) {
    updateActiveProfile { profile ->
      profile.copy(
        customChecklistItems = profile.customChecklistItems.filterNot { it.id == itemId },
        checkStatuses = profile.checkStatuses - itemId,
        evidencePaths = profile.evidencePaths - itemId,
      )
    }
    showSnackbar("কাস্টম প্রশ্ন মুছে ফেলা হয়েছে")
  }

  fun addEvidencePath(itemId: String, filePath: String) {
    updateActiveProfile { profile ->
      val current = profile.evidencePaths[itemId].orEmpty()
      if (filePath in current) profile
      else profile.copy(evidencePaths = profile.evidencePaths + (itemId to (current + filePath).takeLast(5)))
    }
    showSnackbar("স্ক্রিনশট প্রমাণ যুক্ত করা হয়েছে")
  }

  fun removeEvidencePath(itemId: String, filePath: String) {
    updateActiveProfile { profile ->
      val remaining = profile.evidencePaths[itemId].orEmpty().filterNot { it == filePath }
      val nextMap =
        if (remaining.isEmpty()) profile.evidencePaths - itemId
        else profile.evidencePaths + (itemId to remaining)
      profile.copy(evidencePaths = nextMap)
    }
    showSnackbar("প্রমাণ ছবি মুছে ফেলা হয়েছে")
  }

  fun createProfileFromPlatform(platform: DePinPlatformInfo) {
    createProfile(
      name = "${platform.name} অডিট",
      platformName = platform.name,
      hardwareLabel = "${platform.minHardwareBn.take(28)} (${platform.typicalWatts.toInt()}W)",
      defaultWatts = platform.typicalWatts,
      duplicateFromActive = false,
    )
    selectTab(AppTab.CHECKLIST)
  }

  fun resetChecklist() {
    updateActiveProfile { profile ->
      profile.copy(
        checkStatuses = profile.allItems.associate { it.id to CheckStatus.PENDING },
        categoryNotes = emptyMap(),
      )
    }
    showSnackbar("এই প্রোফাইলের চেকলিস্ট রিসেট হয়েছে")
  }

  // --- Calculator ---

  fun updateCalculator(transform: (CalculatorState) -> CalculatorState) {
    updateActiveProfile { profile -> profile.copy(calculator = transform(profile.calculator)) }
  }

  fun switchCurrency(currency: CurrencyMode) {
    updateCalculator { current ->
      if (current.currency == currency) current
      else current.copy(
        currency = currency,
        electricityRate = currency.defaultRate,
        monthlyDepreciation = currency.defaultDepreciation,
        monthlyPayout = 0f,
      )
    }
  }

  // --- Pipeline Simulator ---

  fun toggleSimulationRunning() {
    _uiState.update { state -> state.copy(simulation = state.simulation.copy(isRunning = !state.simulation.isRunning)) }
  }

  fun setNetworkProfile(profile: NetworkProfile) {
    _uiState.update { state ->
      val sim = state.simulation
      state.copy(
        simulation =
          sim.copy(
            networkProfile = profile,
            measuredLatencyOverrideMs = null,
            latencyHistoryMs = (sim.latencyHistoryMs + profile.latencyMs).takeLast(24),
            lastEventMessageBn = "নেটওয়ার্ক প্রোফাইল: ${profile.labelBn} (${profile.latencyMs}ms)",
          )
      )
    }
  }

  fun cycleNodeHealth(index: Int) {
    _uiState.update { state ->
      val sim = state.simulation
      if (index !in 0 until sim.layerCount) return@update state
      val current = sim.nodeStates.getOrElse(index) { NodeHealth.HEALTHY }
      val next =
        when (current) {
          NodeHealth.HEALTHY -> NodeHealth.STRAGGLER
          NodeHealth.STRAGGLER -> NodeHealth.DROPPED
          NodeHealth.DROPPED -> NodeHealth.HEALTHY
        }
      val updatedNodes = sim.nodeStates.toMutableList().apply { this[index] = next }
      val message =
        when (next) {
          NodeHealth.HEALTHY -> "নোড ${index + 1} স্বাভাবিক অবস্থায় ফিরে এসেছে"
          NodeHealth.STRAGGLER -> "সতর্কতা: নোড ${index + 1}-এ Straggler বিলম্ব সক্রিয়"
          NodeHealth.DROPPED ->
            if (sim.hasBackupFailover) "নোড ${index + 1} ড্রপআউট — ব্যাকআপ ফেইলওভার প্রস্তুত"
            else "সতর্কতা: নোড ${index + 1} ড্রপআউট! জব রিস্টার্ট হতে পারে"
        }
      state.copy(simulation = sim.copy(nodeStates = updatedNodes, lastEventMessageBn = message))
    }
  }

  fun setLayerCount(count: Int) {
    val clamped = count.coerceIn(3, 6)
    _uiState.update { state ->
      val sim = state.simulation
      state.copy(
        simulation =
          sim.copy(
            layerCount = clamped,
            activeStage = sim.activeStage.coerceAtMost(clamped - 1),
            lastEventMessageBn = "পাইপলাইন লেয়ার সংখ্যা: $clamped (L1–L$clamped)",
          )
      )
    }
  }

  fun toggleBackupFailover() {
    _uiState.update { state ->
      val sim = state.simulation
      val enabled = !sim.hasBackupFailover
      state.copy(
        simulation =
          sim.copy(
            hasBackupFailover = enabled,
            lastEventMessageBn =
              if (enabled) "ব্যাকআপ ফেইলওভার চালু — ড্রপআউট রিস্টার্ট কমবে"
              else "ব্যাকআপ ফেইলওভার বন্ধ — যেকোনো ড্রপআউটে জব রিস্টার্ট হবে",
          )
      )
    }
  }

  fun resetSimulationStats() {
    _uiState.update { state ->
      val sim = state.simulation
      state.copy(
        simulation =
          PipelineSimulationState(
            networkProfile = sim.networkProfile,
            measuredLatencyOverrideMs = sim.measuredLatencyOverrideMs,
            layerCount = sim.layerCount,
            hasBackupFailover = sim.hasBackupFailover,
            latencyHistoryMs = List(16) { sim.baseLatencyMs },
          )
      )
    }
  }

  class Factory(private val repository: AuditPreferencesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return NodeAuditViewModel(repository) as T
    }
  }
}
