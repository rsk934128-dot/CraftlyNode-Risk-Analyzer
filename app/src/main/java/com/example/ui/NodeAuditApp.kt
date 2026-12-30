package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppTab
import com.example.data.ToolsSection
import com.example.ui.components.AboutPilotBottomSheet
import com.example.ui.components.ExportReportBottomSheet
import com.example.ui.components.GlobalSearchAction
import com.example.ui.components.GlobalSearchBottomSheet
import com.example.ui.components.GuidedAuditWizardSheet
import com.example.ui.components.PdfPreviewBottomSheet
import com.example.ui.components.ProfileCompareBottomSheet
import com.example.ui.components.ProfileManagerBottomSheet
import com.example.ui.components.SnapshotHistoryBottomSheet
import com.example.ui.components.WeightTuningBottomSheet
import com.example.ui.screens.ArchitectureScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ChecklistScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ToolsScreen
import com.example.util.ReportExporter
import com.example.widget.NodeAuditWidgetProvider
import java.io.File

private data class NavItemSpec(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navItems =
  listOf(
    NavItemSpec(AppTab.HOME, R.string.nav_home, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
    NavItemSpec(AppTab.ARCHITECTURE, R.string.nav_architecture, Icons.Rounded.Hub, Icons.Outlined.Hub, "nav_architecture"),
    NavItemSpec(AppTab.CHECKLIST, R.string.nav_checklist, Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_checklist"),
    NavItemSpec(AppTab.CALCULATOR, R.string.nav_calculator, Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_calculator"),
    NavItemSpec(AppTab.TOOLS, R.string.nav_tools, Icons.Rounded.Build, Icons.Outlined.Build, "nav_tools"),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeAuditApp(viewModel: NodeAuditViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val pdfChooserTitle = stringResource(R.string.share_pdf_chooser_title)
  val mdChooserTitle = stringResource(R.string.share_md_chooser_title)
  val csvChooserTitle = stringResource(R.string.share_csv_chooser_title)
  val backupChooserTitle = stringResource(R.string.share_backup_chooser_title)
  var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
  var pendingEvidenceItemId by remember { mutableStateOf<String?>(null) }

  // Zero-permission Photo Picker for attaching screenshot evidence to checklist items
  val pickEvidenceLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      val itemId = pendingEvidenceItemId
      pendingEvidenceItemId = null
      if (uri != null && itemId != null) {
        runCatching {
          val dir = File(context.filesDir, "evidence").apply { mkdirs() }
          val dest = File(dir, "ev_${itemId}_${System.currentTimeMillis()}.jpg")
          context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
          } ?: error("ছবি পড়া যায়নি")
          dest.absolutePath
        }
          .onSuccess { path -> viewModel.addEvidencePath(itemId, path) }
          .onFailure { viewModel.showSnackbar("প্রমাণ ছবি সংরক্ষণে সমস্যা হয়েছে") }
      }
    }

  // SAF launchers for offline JSON Backup & Restore
  val saveBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        val outcome =
          runCatching {
            val json = viewModel.exportBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("ফাইল লেখা যায়নি")
          }
        if (outcome.isSuccess) {
          viewModel.markBackupCompleted()
          viewModel.showSnackbar("ব্যাকআপ JSON ফাইল সংরক্ষিত হয়েছে")
        } else {
          viewModel.showSnackbar("ব্যাকআপ সংরক্ষণে সমস্যা হয়েছে")
        }
      }
    }

  val openBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val outcome =
          runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
              ?: error("ফাইল পড়া যায়নি")
          }
        outcome
          .onSuccess { raw -> pendingRestoreJson = raw }
          .onFailure { viewModel.showSnackbar("ব্যাকআপ ফাইল পড়তে ব্যর্থ") }
      }
    }

  BackHandler(enabled = uiState.currentTab != AppTab.HOME) {
    viewModel.selectTab(AppTab.HOME)
  }

  LaunchedEffect(uiState.snackbarMessageBn) {
    val msg = uiState.snackbarMessageBn ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearSnackbar()
  }

  // Keep Android home screen widget synced with active profile verdict
  LaunchedEffect(
    uiState.activeProfile.id,
    uiState.activeProfile.name,
    uiState.activeProfile.readinessPercent,
    uiState.activeProfile.verdict,
    uiState.activeProfile.calculator.monthlyTotalCost,
  ) {
    runCatching { NodeAuditWidgetProvider.saveAndUpdate(context, uiState.activeProfile) }
  }

  val copyText: (String, String) -> Unit = { text, toastMsg ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("NodeAudit", text))
    viewModel.showSnackbar(toastMsg)
  }

  val previewPdf: (Boolean) -> Unit = { includeComparison ->
    val compareList = if (includeComparison && uiState.profiles.size >= 2) uiState.profiles else emptyList()
    ReportExporter.exportPdfReport(context, uiState.activeProfile, compareList)
      .onSuccess { uri -> viewModel.showPdfPreview(uri, uiState.activeProfile.name) }
      .onFailure { viewModel.showSnackbar("PDF প্রিভিউ তৈরিতে সমস্যা হয়েছে") }
  }

  val exportPdf: (Boolean) -> Unit = { includeComparison ->
    val compareList = if (includeComparison && uiState.profiles.size >= 2) uiState.profiles else emptyList()
    ReportExporter.exportPdfReport(context, uiState.activeProfile, compareList)
      .onSuccess { uri ->
        val shareIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "নোডঅডিট — ${uiState.activeProfile.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        context.startActivity(Intent.createChooser(shareIntent, pdfChooserTitle))
        viewModel.showSnackbar("PDF রিপোর্ট তৈরি হয়েছে")
      }
      .onFailure { viewModel.showSnackbar("PDF তৈরিতে সমস্যা হয়েছে — Markdown ব্যবহার করুন") }
  }

  val shareMarkdown: (Boolean) -> Unit = { includeComparison ->
    val compareList = if (includeComparison && uiState.profiles.size >= 2) uiState.profiles else emptyList()
    val markdown = ReportExporter.buildMarkdownReport(uiState.activeProfile, compareList)
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "নোডঅডিট Markdown — ${uiState.activeProfile.name}")
        putExtra(Intent.EXTRA_TEXT, markdown)
      }
    context.startActivity(Intent.createChooser(intent, mdChooserTitle))
  }

  val copyMarkdown: (Boolean) -> Unit = { includeComparison ->
    val compareList = if (includeComparison && uiState.profiles.size >= 2) uiState.profiles else emptyList()
    val markdown = ReportExporter.buildMarkdownReport(uiState.activeProfile, compareList)
    copyText(markdown, "Markdown রিপোর্ট ক্লিপবোর্ডে কপি হয়েছে")
  }

  val exportCsv: (Boolean) -> Unit = { includeAll ->
    val targets = if (includeAll && uiState.profiles.size >= 2) uiState.profiles else listOf(uiState.activeProfile)
    ReportExporter.exportCsvReport(context, targets)
      .onSuccess { uri ->
        val shareIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NodeAudit Export CSV")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        context.startActivity(Intent.createChooser(shareIntent, csvChooserTitle))
        viewModel.showSnackbar("CSV স্প্রেডশিট তৈরি হয়েছে")
      }
      .onFailure { viewModel.showSnackbar("CSV তৈরিতে সমস্যা হয়েছে") }
  }

  val shareBackupJson: () -> Unit = {
    val json = viewModel.exportBackupJson()
    viewModel.markBackupCompleted()
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, "NodeAudit Backup JSON")
        putExtra(Intent.EXTRA_TEXT, json)
      }
    context.startActivity(Intent.createChooser(intent, backupChooserTitle))
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          actions = {
            IconButton(
              onClick = { viewModel.setShowSearchSheet(true) },
              modifier = Modifier.testTag("top_search_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Search, contentDescription = stringResource(R.string.action_search))
            }
            if (uiState.profiles.size >= 2) {
              IconButton(
                onClick = { viewModel.setShowCompareSheet(true) },
                modifier = Modifier.testTag("top_compare_button"),
              ) {
                Icon(imageVector = Icons.Rounded.CompareArrows, contentDescription = stringResource(R.string.action_compare))
              }
            }
            IconButton(
              onClick = { viewModel.setShowAboutSheet(true) },
              modifier = Modifier.testTag("top_about_button"),
            ) {
              Icon(imageVector = Icons.Outlined.Info, contentDescription = stringResource(R.string.action_about))
            }
            IconButton(
              onClick = viewModel::toggleDarkTheme,
              modifier = Modifier.testTag("top_theme_toggle_button"),
            ) {
              Icon(
                imageVector = if (uiState.darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = stringResource(R.string.action_toggle_theme),
              )
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
              actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            navItems.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(item.labelRes),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.weight(1f))
            navItems.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(text = stringResource(item.labelRes), maxLines = 1) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Crossfade(
            targetState = uiState.currentTab,
            label = "tab_crossfade",
            modifier = Modifier.fillMaxSize().widthIn(max = 1280.dp),
          ) { tab ->
            when (tab) {
              AppTab.HOME ->
                HomeScreen(
                  uiState = uiState,
                  onOpenProfiles = { viewModel.setShowProfileSheet(true) },
                  onOpenCompare = { viewModel.setShowCompareSheet(true) },
                  onOpenExport = { viewModel.setShowExportSheet(true) },
                  onOpenWizard = { viewModel.setShowWizardSheet(true) },
                  onOpenDiagnostics = {
                    viewModel.selectToolsSection(ToolsSection.DIAGNOSTICS)
                    viewModel.selectTab(AppTab.TOOLS)
                  },
                  onOpenBackup = {
                    viewModel.selectToolsSection(ToolsSection.BACKUP)
                    viewModel.selectTab(AppTab.TOOLS)
                  },
                  onActionRecommendation = { rec ->
                    rec.targetToolsSection?.let { viewModel.selectToolsSection(it) }
                    viewModel.selectTab(rec.targetTab)
                  },
                  onOpenVulnerability = viewModel::openVulnerability,
                  onOpenChecklist = { viewModel.selectTab(AppTab.CHECKLIST) },
                  onOpenCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
                )
              AppTab.ARCHITECTURE ->
                ArchitectureScreen(
                  uiState = uiState,
                  onSelectVulnerability = viewModel::selectVulnerability,
                  onToggleSimRunning = viewModel::toggleSimulationRunning,
                  onSelectNetworkProfile = viewModel::setNetworkProfile,
                  onCycleNodeHealth = viewModel::cycleNodeHealth,
                  onSetLayerCount = viewModel::setLayerCount,
                  onToggleBackupFailover = viewModel::toggleBackupFailover,
                  onResetSimulation = viewModel::resetSimulationStats,
                )
              AppTab.CHECKLIST ->
                ChecklistScreen(
                  uiState = uiState,
                  onOpenProfiles = { viewModel.setShowProfileSheet(true) },
                  onOpenCompare = { viewModel.setShowCompareSheet(true) },
                  onCycleItemStatus = viewModel::cycleCheckStatus,
                  onSelectCategoryFilter = viewModel::setCategoryFilter,
                  onSelectStatusFilter = viewModel::setStatusFilter,
                  onSaveNote = viewModel::saveCategoryNote,
                  onAddCustomItem = viewModel::addCustomChecklistItem,
                  onUpdateCustomItem = viewModel::updateCustomChecklistItem,
                  onDeleteCustomItem = viewModel::deleteCustomChecklistItem,
                  onAttachEvidence = { itemId ->
                    pendingEvidenceItemId = itemId
                    pickEvidenceLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  onRemoveEvidence = { itemId, path ->
                    runCatching { File(path).delete() }
                    viewModel.removeEvidencePath(itemId, path)
                  },
                  onResetChecklist = viewModel::resetChecklist,
                  onOpenExport = { viewModel.setShowExportSheet(true) },
                  onOpenWeights = { viewModel.setShowWeightsSheet(true) },
                  onOpenSnapshots = { viewModel.setShowSnapshotsSheet(true) },
                )
              AppTab.CALCULATOR ->
                CalculatorScreen(
                  activeProfile = uiState.activeProfile,
                  profileCount = uiState.profiles.size,
                  onOpenProfiles = { viewModel.setShowProfileSheet(true) },
                  onOpenCompare = { viewModel.setShowCompareSheet(true) },
                  onUpdateCalculator = viewModel::updateCalculator,
                  onSwitchCurrency = viewModel::switchCurrency,
                )
              AppTab.TOOLS ->
                ToolsScreen(
                  uiState = uiState,
                  onSelectSection = viewModel::selectToolsSection,
                  onRefreshDevice = { viewModel.refreshDeviceDiagnostics(context) },
                  onRunNetworkProbe = viewModel::runNetworkProbe,
                  onRunMultiHostBenchmark = viewModel::runMultiHostBenchmark,
                  onApplyProbeToSimulator = viewModel::applyProbeToSimulator,
                  onCreateProfileFromPlatform = viewModel::createProfileFromPlatform,
                  onSaveBackupFile = { saveBackupLauncher.launch("nodeaudit_backup_${System.currentTimeMillis()}.json") },
                  onOpenRestoreFile = { openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                  onShareBackupJson = shareBackupJson,
                  onCopyBackupJson = {
                    viewModel.markBackupCompleted()
                    copyText(viewModel.exportBackupJson(), "ব্যাকআপ JSON ক্লিপবোর্ডে কপি হয়েছে")
                  },
                  onOpenWizard = { viewModel.setShowWizardSheet(true) },
                  onCopySnippet = { cmd -> copyText(cmd, "কমান্ড ক্লিপবোর্ডে কপি হয়েছে") },
                )
            }
          }
        }
      }
    }
  }

  // Sheets & Dialogs
  if (uiState.showAboutSheet) AboutPilotBottomSheet(onDismiss = { viewModel.setShowAboutSheet(false) })

  if (uiState.showProfileSheet) {
    ProfileManagerBottomSheet(
      profiles = uiState.profiles,
      activeProfileId = uiState.activeProfile.id,
      onSelectProfile = viewModel::selectProfile,
      onCreateProfile = viewModel::createProfile,
      onUpdateProfile = viewModel::updateProfileMetadata,
      onDeleteProfile = viewModel::deleteProfile,
      onOpenCompare = { viewModel.setShowCompareSheet(true) },
      onDismiss = { viewModel.setShowProfileSheet(false) },
    )
  }

  if (uiState.showCompareSheet) {
    ProfileCompareBottomSheet(
      profiles = uiState.profiles,
      onSelectProfile = viewModel::selectProfile,
      onDismiss = { viewModel.setShowCompareSheet(false) },
    )
  }

  if (uiState.showExportSheet) {
    ExportReportBottomSheet(
      activeProfile = uiState.activeProfile,
      profileCount = uiState.profiles.size,
      onPreviewPdf = previewPdf,
      onExportPdf = exportPdf,
      onShareMarkdown = shareMarkdown,
      onCopyMarkdown = copyMarkdown,
      onExportCsv = exportCsv,
      onDismiss = { viewModel.setShowExportSheet(false) },
    )
  }

  if (uiState.showSearchSheet) {
    GlobalSearchBottomSheet(
      profiles = uiState.profiles,
      activeProfile = uiState.activeProfile,
      onSelectAction = { action ->
        when (action) {
          is GlobalSearchAction.OpenProfile -> {
            viewModel.selectProfile(action.profileId)
            viewModel.selectTab(AppTab.HOME)
          }
          GlobalSearchAction.OpenChecklist -> viewModel.selectTab(AppTab.CHECKLIST)
          is GlobalSearchAction.OpenVulnerability -> viewModel.openVulnerability(action.vulnerabilityId)
          GlobalSearchAction.OpenGlossary -> {
            viewModel.selectToolsSection(ToolsSection.GLOSSARY)
            viewModel.selectTab(AppTab.TOOLS)
          }
          GlobalSearchAction.OpenHardeningGuide -> {
            viewModel.selectToolsSection(ToolsSection.GUIDE)
            viewModel.selectTab(AppTab.TOOLS)
          }
          GlobalSearchAction.OpenPlatforms -> {
            viewModel.selectToolsSection(ToolsSection.PLATFORMS)
            viewModel.selectTab(AppTab.TOOLS)
          }
        }
      },
      onDismiss = { viewModel.setShowSearchSheet(false) },
    )
  }

  if (uiState.showWeightsSheet) {
    WeightTuningBottomSheet(
      profile = uiState.activeProfile,
      onUpdateWeight = viewModel::updateCategoryWeight,
      onResetWeights = viewModel::resetCategoryWeights,
      onDismiss = { viewModel.setShowWeightsSheet(false) },
    )
  }

  if (uiState.showSnapshotsSheet) {
    SnapshotHistoryBottomSheet(
      profile = uiState.activeProfile,
      onSaveSnapshot = viewModel::saveSnapshot,
      onDeleteSnapshot = viewModel::deleteSnapshot,
      onDismiss = { viewModel.setShowSnapshotsSheet(false) },
    )
  }

  if (uiState.showWizardSheet) {
    GuidedAuditWizardSheet(
      onFinish = viewModel::completeWizard,
      onDismiss = { viewModel.setShowWizardSheet(false) },
    )
  }

  uiState.pdfPreviewUri?.let { uri ->
    PdfPreviewBottomSheet(
      pdfUri = uri,
      title = uiState.pdfPreviewTitle,
      onShare = {
        val shareIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "নোডঅডিট — ${uiState.pdfPreviewTitle}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        context.startActivity(Intent.createChooser(shareIntent, pdfChooserTitle))
      },
      onDismiss = viewModel::dismissPdfPreview,
    )
  }

  pendingRestoreJson?.let { raw ->
    AlertDialog(
      onDismissRequest = { pendingRestoreJson = null },
      title = { Text("ব্যাকআপ রিস্টোর পদ্ধতি") },
      text = { Text("বিদ্যমান প্রোফাইলগুলোর সাথে নতুনগুলো যোগ করবেন (Merge), নাকি সবগুলো প্রতিস্থাপন (Replace) করবেন?") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.importBackupJson(raw, replaceExisting = false)
            pendingRestoreJson = null
          },
        ) { Text("যোগ করুন (Merge)") }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = {
              viewModel.importBackupJson(raw, replaceExisting = true)
              pendingRestoreJson = null
            },
          ) { Text("প্রতিস্থাপন") }
          TextButton(onClick = { pendingRestoreJson = null }) { Text("বাতিল") }
        }
      },
    )
  }
}
