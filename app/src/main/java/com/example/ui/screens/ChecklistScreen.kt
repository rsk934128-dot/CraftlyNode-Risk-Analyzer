package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.CheckStatus
import java.io.File
import com.example.data.CheckStatusFilter
import com.example.data.ChecklistCategory
import com.example.data.ChecklistItem
import com.example.data.NodeAuditContent
import com.example.ui.NodeAuditUiState
import com.example.ui.components.ProfileSwitcherBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NodeAuditThemeDefaults

@Composable
fun ChecklistScreen(
  uiState: NodeAuditUiState,
  onOpenProfiles: () -> Unit,
  onOpenCompare: () -> Unit,
  onCycleItemStatus: (String) -> Unit,
  onSelectCategoryFilter: (String?) -> Unit,
  onSelectStatusFilter: (CheckStatusFilter) -> Unit,
  onSaveNote: (String, String) -> Unit,
  onAddCustomItem: (categoryId: String, question: String, guidance: String, weight: Int) -> Unit,
  onUpdateCustomItem: (itemId: String, question: String, guidance: String, weight: Int) -> Unit,
  onDeleteCustomItem: (String) -> Unit,
  onAttachEvidence: (itemId: String) -> Unit,
  onRemoveEvidence: (itemId: String, filePath: String) -> Unit,
  onResetChecklist: () -> Unit,
  onOpenExport: () -> Unit,
  onOpenWeights: () -> Unit,
  onOpenSnapshots: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val statusPalette = NodeAuditThemeDefaults.statusPalette
  val haptics = LocalHapticFeedback.current
  val profile = uiState.activeProfile
  var noteEditingCategory by remember { mutableStateOf<ChecklistCategory?>(null) }
  var addItemCategory by remember { mutableStateOf<ChecklistCategory?>(null) }
  var editingCustomItem by remember { mutableStateOf<ChecklistItem?>(null) }
  var previewEvidence by remember { mutableStateOf<Pair<String, String>?>(null) }
  var showResetConfirm by remember { mutableStateOf(false) }

  val filteredCategories =
    remember(
      uiState.selectedCategoryFilterId,
      uiState.selectedStatusFilter,
      profile.customChecklistItems,
      profile.checkStatuses,
    ) {
      val baseCats =
        if (uiState.selectedCategoryFilterId == null) {
          NodeAuditContent.checklistCategories
        } else {
          NodeAuditContent.checklistCategories.filter { it.id == uiState.selectedCategoryFilterId }
        }
      baseCats.mapNotNull { cat ->
        val allItems = profile.itemsForCategory(cat.id)
        val matching =
          when (uiState.selectedStatusFilter) {
            CheckStatusFilter.ALL -> allItems
            CheckStatusFilter.VERIFIED -> allItems.filter { profile.checkStatuses[it.id] == CheckStatus.VERIFIED }
            CheckStatusFilter.FLAGGED -> allItems.filter { profile.checkStatuses[it.id] == CheckStatus.FLAGGED }
            CheckStatusFilter.NOT_APPLICABLE -> allItems.filter { profile.checkStatuses[it.id] == CheckStatus.NOT_APPLICABLE }
            CheckStatusFilter.PENDING ->
              allItems.filter { (profile.checkStatuses[it.id] ?: CheckStatus.PENDING) == CheckStatus.PENDING }
          }
        if (matching.isEmpty() && uiState.selectedStatusFilter != CheckStatusFilter.ALL) null
        else cat to matching
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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

    // Summary Header Card
    item {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusPalette.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "পাইলট ঝুঁকি যাচাই চেকলিস্ট",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "প্রশ্নে ট্যাপ করুন: বাকি → যাচাইকৃত → ঝুঁকিপূর্ণ → প্রযোজ্য নয়",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "${uiState.readinessPercent}%",
              style =
                MaterialTheme.typography.headlineSmall.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color =
                when {
                  uiState.readinessPercent >= 75 -> statusPalette.safe
                  uiState.readinessPercent >= 35 -> statusPalette.warning
                  else -> statusPalette.critical
                },
            )
          }

          LinearProgressIndicator(
            progress = { uiState.readinessPercent / 100f },
            color =
              when {
                uiState.readinessPercent >= 75 -> statusPalette.safe
                uiState.readinessPercent >= 35 -> statusPalette.warning
                else -> MaterialTheme.colorScheme.primary
              },
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(8.dp),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onOpenExport,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("checklist_share_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.FileDownload,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "PDF / MD এক্সপোর্ট", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = { showResetConfirm = true },
              border = BorderStroke(1.dp, statusPalette.cardBorder),
              modifier = Modifier.heightIn(min = 48.dp).testTag("checklist_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = "রিসেট", style = MaterialTheme.typography.labelLarge)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onOpenWeights,
              border = BorderStroke(1.dp, statusPalette.cardBorder),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("checklist_weights_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("ওজন টিউন", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = onOpenSnapshots,
              border = BorderStroke(1.dp, statusPalette.cardBorder),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("checklist_snapshots_button"),
            ) {
              Icon(imageVector = Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("ইতিহাস (${profile.snapshots.size})", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // Status Filter Row
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        items(CheckStatusFilter.entries, key = { it.name }) { filter ->
          val count =
            when (filter) {
              CheckStatusFilter.ALL -> uiState.totalItemsCount
              CheckStatusFilter.VERIFIED -> uiState.verifiedCount
              CheckStatusFilter.FLAGGED -> uiState.flaggedCount
              CheckStatusFilter.NOT_APPLICABLE -> uiState.naCount
              CheckStatusFilter.PENDING -> uiState.pendingCount
            }
          FilterChip(
            selected = uiState.selectedStatusFilter == filter,
            onClick = { onSelectStatusFilter(filter) },
            label = { Text("${filter.labelBn} ($count)") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("status_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    // Category Filter Chips
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        item {
          FilterChip(
            selected = uiState.selectedCategoryFilterId == null,
            onClick = { onSelectCategoryFilter(null) },
            label = { Text("সব বিভাগ (৫)") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("filter_chip_all"),
          )
        }
        items(NodeAuditContent.checklistCategories, key = { it.id }) { category ->
          FilterChip(
            selected = uiState.selectedCategoryFilterId == category.id,
            onClick = {
              onSelectCategoryFilter(
                if (uiState.selectedCategoryFilterId == category.id) null else category.id
              )
            },
            label = { Text("${category.indexNumber}. ${category.englishTag}") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("filter_chip_${category.id}"),
          )
        }
      }
    }

    // Empty State
    if (filteredCategories.isEmpty()) {
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, statusPalette.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.FilterAltOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "এই ফিল্টারে কোনো প্রশ্ন নেই",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
              onClick = {
                onSelectStatusFilter(CheckStatusFilter.ALL)
                onSelectCategoryFilter(null)
              },
            ) {
              Text("ফিল্টার পরিষ্কার করুন")
            }
          }
        }
      }
    }

    // Categories and Check Items
    items(filteredCategories, key = { it.first.id }) { (category, items) ->
      val note = uiState.categoryNotes[category.id].orEmpty()
      ChecklistCategoryCard(
        category = category,
        items = items,
        totalInCategory = profile.itemsForCategory(category.id).size,
        statuses = uiState.checkStatuses,
        evidencePaths = profile.evidencePaths,
        note = note,
        onCycleItemStatus = { id ->
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onCycleItemStatus(id)
        },
        onAttachEvidence = onAttachEvidence,
        onPreviewEvidence = { itemId, path -> previewEvidence = itemId to path },
        onEditNote = { noteEditingCategory = category },
        onAddCustomItem = { addItemCategory = category },
        onEditCustomItem = { editingCustomItem = it },
        onDeleteCustomItem = onDeleteCustomItem,
      )
    }

    item { Spacer(modifier = Modifier.height(8.dp)) }
  }

  // Note Editor Dialog
  noteEditingCategory?.let { category ->
    var draftNote by remember(category.id) { mutableStateOf(uiState.categoryNotes[category.id].orEmpty()) }
    AlertDialog(
      onDismissRequest = { noteEditingCategory = null },
      title = { Text("${category.indexNumber}. অডিট নোট", style = MaterialTheme.typography.titleMedium) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = category.titleBn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = draftNote,
            onValueChange = { draftNote = it },
            placeholder = { Text("আপনার পর্যবেক্ষণ বা যাচাইয়ের ফলাফল লিখুন…") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth().testTag("category_note_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveNote(category.id, draftNote.trim())
            noteEditingCategory = null
          },
          modifier = Modifier.testTag("save_note_button"),
        ) { Text("সংরক্ষণ") }
      },
      dismissButton = {
        TextButton(onClick = { noteEditingCategory = null }) { Text("বাতিল") }
      },
    )
  }

  // Add Custom Item Dialog
  addItemCategory?.let { category ->
    CustomItemDialog(
      title = "নতুন কাস্টম প্রশ্ন যোগ করুন",
      subtitle = "${category.indexNumber}. ${category.titleBn}",
      initialQuestion = "",
      initialGuidance = "",
      initialWeight = 8,
      onConfirm = { q, g, w ->
        onAddCustomItem(category.id, q, g, w)
        addItemCategory = null
      },
      onDismiss = { addItemCategory = null },
    )
  }

  // Edit Custom Item Dialog
  editingCustomItem?.let { item ->
    CustomItemDialog(
      title = "কাস্টম প্রশ্ন সম্পাদনা",
      subtitle = "আপনার নিজস্ব যাচাই প্রশ্ন",
      initialQuestion = item.questionBn,
      initialGuidance = item.guidanceBn,
      initialWeight = item.severityWeight,
      onConfirm = { q, g, w ->
        onUpdateCustomItem(item.id, q, g, w)
        editingCustomItem = null
      },
      onDismiss = { editingCustomItem = null },
    )
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("চেকলিস্ট রিসেট করবেন?") },
      text = { Text("এই প্রোফাইলের সব যাচাইকৃত আইটেম এবং নোট মুছে 'যাচাই বাকি' অবস্থায় ফিরে যাবে। কাস্টম প্রশ্নগুলো অক্ষত থাকবে।") },
      confirmButton = {
        Button(
          onClick = {
            onResetChecklist()
            showResetConfirm = false
          },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) { Text("হ্যাঁ, রিসেট করুন") }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("বাতিল") }
      },
    )
  }

  previewEvidence?.let { (itemId, filePath) ->
    Dialog(onDismissRequest = { previewEvidence = null }) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusPalette.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("স্ক্রিনশট প্রমাণ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            IconButton(onClick = { previewEvidence = null }) {
              Icon(imageVector = Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
            }
          }
          AsyncImage(
            model = File(filePath),
            contentDescription = "সংযুক্ত প্রমাণ ছবি",
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 180.dp, max = 380.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.25f)),
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
              onClick = {
                onRemoveEvidence(itemId, filePath)
                previewEvidence = null
              },
            ) {
              Icon(imageVector = Icons.Outlined.DeleteOutline, contentDescription = null, tint = statusPalette.critical, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("ছবি মুছুন", color = statusPalette.critical)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CustomItemDialog(
  title: String,
  subtitle: String,
  initialQuestion: String,
  initialGuidance: String,
  initialWeight: Int,
  onConfirm: (question: String, guidance: String, weight: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  var question by remember { mutableStateOf(initialQuestion) }
  var guidance by remember { mutableStateOf(initialGuidance) }
  var weight by remember { mutableIntStateOf(initialWeight) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = question,
          onValueChange = { question = it },
          label = { Text("প্রশ্ন") },
          placeholder = { Text("যেমন: ক্লায়েন্ট কি Docker-এ চলে?") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("custom_item_question_input"),
        )
        OutlinedTextField(
          value = guidance,
          onValueChange = { guidance = it },
          label = { Text("সহায়ক ব্যাখ্যা (ঐচ্ছিক)") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("custom_item_guidance_input"),
        )
        Text(
          text = "গুরুত্ব (Weight)",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(6 to "সাধারণ", 10 to "গুরুত্বপূর্ণ", 14 to "অতি জরুরি").forEach { (w, label) ->
            FilterChip(
              selected = weight == w,
              onClick = { weight = w },
              label = { Text(label) },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { if (question.isNotBlank()) onConfirm(question, guidance, weight) },
        enabled = question.isNotBlank(),
        modifier = Modifier.testTag("save_custom_item_button"),
      ) { Text("সংরক্ষণ") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("বাতিল") }
    },
  )
}

@Composable
private fun ChecklistCategoryCard(
  category: ChecklistCategory,
  items: List<ChecklistItem>,
  totalInCategory: Int,
  statuses: Map<String, CheckStatus>,
  evidencePaths: Map<String, List<String>>,
  note: String,
  onCycleItemStatus: (String) -> Unit,
  onAttachEvidence: (String) -> Unit,
  onPreviewEvidence: (itemId: String, filePath: String) -> Unit,
  onEditNote: () -> Unit,
  onAddCustomItem: () -> Unit,
  onEditCustomItem: (ChecklistItem) -> Unit,
  onDeleteCustomItem: (String) -> Unit,
) {
  val statusPalette = NodeAuditThemeDefaults.statusPalette
  val verifiedCount = items.count { statuses[it.id] == CheckStatus.VERIFIED }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, statusPalette.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(32.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Text(
            text = "${category.indexNumber}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = category.titleBn,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${category.englishTag} • $verifiedCount/$totalInCategory যাচাইকৃত",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onEditNote,
          modifier = Modifier.testTag("edit_note_${category.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.EditNote,
            contentDescription = "অডিট নোট যোগ করুন",
            tint = if (note.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      items.forEachIndexed { index, item ->
        val itemStatus = statuses[item.id] ?: CheckStatus.PENDING
        ChecklistItemRow(
          item = item,
          status = itemStatus,
          attachedPaths = evidencePaths[item.id].orEmpty(),
          onClick = { onCycleItemStatus(item.id) },
          onAttachEvidence = { onAttachEvidence(item.id) },
          onPreviewEvidence = { path -> onPreviewEvidence(item.id, path) },
          onEdit = if (item.isCustom) ({ onEditCustomItem(item) }) else null,
          onDelete = if (item.isCustom) ({ onDeleteCustomItem(item.id) }) else null,
        )
        if (index < items.lastIndex) {
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
          )
        }
      }

      if (note.isNotBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "নোট: $note",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(
          onClick = onAddCustomItem,
          modifier = Modifier.heightIn(min = 48.dp).testTag("add_custom_item_${category.id}"),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("কাস্টম প্রশ্ন", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun ChecklistItemRow(
  item: ChecklistItem,
  status: CheckStatus,
  attachedPaths: List<String>,
  onClick: () -> Unit,
  onAttachEvidence: () -> Unit,
  onPreviewEvidence: (String) -> Unit,
  onEdit: (() -> Unit)?,
  onDelete: (() -> Unit)?,
) {
  val palette = NodeAuditThemeDefaults.statusPalette
  val (icon, tint, badgeBg) =
    when (status) {
      CheckStatus.VERIFIED ->
        Triple(Icons.Rounded.CheckCircle, palette.safe, palette.safeContainer)
      CheckStatus.FLAGGED ->
        Triple(Icons.Rounded.ErrorOutline, palette.critical, palette.criticalContainer)
      CheckStatus.NOT_APPLICABLE ->
        Triple(
          Icons.Rounded.RemoveCircleOutline,
          MaterialTheme.colorScheme.outline,
          MaterialTheme.colorScheme.surfaceVariant,
        )
      CheckStatus.PENDING ->
        Triple(
          Icons.Rounded.RadioButtonUnchecked,
          MaterialTheme.colorScheme.onSurfaceVariant,
          MaterialTheme.colorScheme.surfaceVariant,
        )
    }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 8.dp, horizontal = 4.dp)
        .heightIn(min = 48.dp)
        .testTag("checklist_item_${item.id}"),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = status.labelBn,
      tint = tint,
      modifier = Modifier.size(24.dp).padding(top = 2.dp),
    )
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = item.questionBn,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = item.guidanceBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 2.dp),
      ) {
        Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
          Text(
            text = status.labelBn,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
        if (item.isCustom) {
          Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
              text = "কাস্টম",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
      if (attachedPaths.isNotEmpty()) {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(top = 6.dp),
        ) {
          items(attachedPaths, key = { it }) { path ->
            AsyncImage(
              model = File(path),
              contentDescription = "প্রমাণ স্ক্রিনশট দেখুন",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onPreviewEvidence(path) }
                  .testTag("evidence_thumb_${item.id}"),
            )
          }
        }
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(
        onClick = onAttachEvidence,
        modifier = Modifier.testTag("attach_evidence_${item.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.AddPhotoAlternate,
          contentDescription = "স্ক্রিনশট প্রমাণ যুক্ত করুন",
          tint = if (attachedPaths.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
      if (onEdit != null && onDelete != null) {
        IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_custom_${item.id}")) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "সম্পাদনা",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_custom_${item.id}")) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "মুছুন",
            tint = palette.critical,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
