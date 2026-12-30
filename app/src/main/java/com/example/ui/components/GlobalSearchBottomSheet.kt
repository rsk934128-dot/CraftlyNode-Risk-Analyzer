package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditProfile
import com.example.data.DePinDirectory
import com.example.data.KnowledgeContent
import com.example.data.NodeAuditContent
import com.example.ui.theme.NodeAuditThemeDefaults
import java.util.Locale

sealed interface GlobalSearchAction {
  data class OpenProfile(val profileId: String) : GlobalSearchAction
  data object OpenChecklist : GlobalSearchAction
  data class OpenVulnerability(val vulnerabilityId: String) : GlobalSearchAction
  data object OpenGlossary : GlobalSearchAction
  data object OpenHardeningGuide : GlobalSearchAction
  data object OpenPlatforms : GlobalSearchAction
}

private data class SearchHit(
  val id: String,
  val categoryLabelBn: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val action: GlobalSearchAction,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchBottomSheet(
  profiles: List<AuditProfile>,
  activeProfile: AuditProfile,
  onSelectAction: (GlobalSearchAction) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = NodeAuditThemeDefaults.statusPalette
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }

  val allItems =
    remember(profiles, activeProfile) {
      buildList {
        profiles.forEach { p ->
          add(
            SearchHit(
              id = "prof_${p.id}",
              categoryLabelBn = "প্রোফাইল",
              title = p.name,
              subtitle = "${p.platformName} • ${p.hardwareLabel} • ${p.readinessPercent}%",
              icon = Icons.Rounded.AccountTree,
              action = GlobalSearchAction.OpenProfile(p.id),
            )
          )
        }
        activeProfile.allItems.forEach { item ->
          add(
            SearchHit(
              id = "chk_${item.id}",
              categoryLabelBn = "চেকলিস্ট",
              title = item.questionBn,
              subtitle = item.guidanceBn,
              icon = Icons.Rounded.Checklist,
              action = GlobalSearchAction.OpenChecklist,
            )
          )
        }
        NodeAuditContent.vulnerabilities.forEach { v ->
          add(
            SearchHit(
              id = "vuln_${v.id}",
              categoryLabelBn = "দুর্বলতা",
              title = v.titleBn,
              subtitle = "${v.metricHighlight} • ${v.metricLabelBn}",
              icon = Icons.Rounded.WarningAmber,
              action = GlobalSearchAction.OpenVulnerability(v.id),
            )
          )
        }
        DePinDirectory.platforms.forEach { plat ->
          add(
            SearchHit(
              id = "plat_${plat.id}",
              categoryLabelBn = "প্ল্যাটফর্ম",
              title = "${plat.name} (${plat.categoryEn})",
              subtitle = plat.taglineBn,
              icon = Icons.Rounded.Hub,
              action = GlobalSearchAction.OpenPlatforms,
            )
          )
        }
        KnowledgeContent.hardeningSteps.forEach { step ->
          add(
            SearchHit(
              id = "hard_${step.id}",
              categoryLabelBn = "গাইড",
              title = step.titleBn,
              subtitle = step.summaryBn,
              icon = Icons.Rounded.Security,
              action = GlobalSearchAction.OpenHardeningGuide,
            )
          )
        }
        KnowledgeContent.glossaryTerms.forEach { term ->
          add(
            SearchHit(
              id = "gloss_${term.id}",
              categoryLabelBn = "গ্লোসারি",
              title = "${term.termEn} — ${term.titleBn}",
              subtitle = term.definitionBn,
              icon = Icons.Rounded.MenuBook,
              action = GlobalSearchAction.OpenGlossary,
            )
          )
        }
      }
    }

  val results =
    remember(query, allItems) {
      val clean = query.trim()
      if (clean.isBlank()) {
        allItems.take(10)
      } else {
        val lower = clean.lowercase(Locale.US)
        allItems.filter { hit ->
          hit.title.contains(clean) ||
            hit.title.lowercase(Locale.US).contains(lower) ||
            hit.subtitle.contains(clean) ||
            hit.subtitle.lowercase(Locale.US).contains(lower) ||
            hit.categoryLabelBn.contains(clean)
        }.take(24)
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "গ্লোবাল অনুসন্ধান",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("চেকলিস্ট, গ্লোসারি, প্ল্যাটফর্ম, Docker, HBM...") },
        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(imageVector = Icons.Rounded.Close, contentDescription = "মুছুন")
            }
          }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
      )

      Text(
        text =
          if (query.isBlank()) "দ্রুত অ্যাক্সেস (${results.size})"
          else "${results.size}টি ফলাফল পাওয়া গেছে",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (results.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "কোনো মিল পাওয়া যায়নি। অন্য কোনো বাংলা বা ইংরেজি শব্দ লিখে চেষ্টা করুন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(results, key = { it.id }) { hit ->
            val badgeTint = categoryTint(hit.categoryLabelBn, MaterialTheme.colorScheme.primary, status.safe, status.warning, status.critical)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, status.cardBorder),
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable {
                    onDismiss()
                    onSelectAction(hit.action)
                  }
                  .testTag("search_result_${hit.id}"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(imageVector = hit.icon, contentDescription = null, tint = badgeTint, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeTint.copy(alpha = 0.16f)) {
                      Text(
                        text = hit.categoryLabelBn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = badgeTint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = hit.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                  }
                  Text(
                    text = hit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}

private fun categoryTint(
  label: String,
  primary: Color,
  safe: Color,
  warning: Color,
  critical: Color,
): Color =
  when (label) {
    "দুর্বলতা" -> critical
    "প্ল্যাটফর্ম", "প্রোফাইল" -> primary
    "গাইড", "চেকলিস্ট" -> safe
    else -> warning
  }
