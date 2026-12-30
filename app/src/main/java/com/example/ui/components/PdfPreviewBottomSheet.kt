package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NodeAuditThemeDefaults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewBottomSheet(
  pdfUri: Uri,
  title: String,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val status = NodeAuditThemeDefaults.statusPalette
  var pageIndex by remember(pdfUri) { mutableIntStateOf(0) }
  var pageCount by remember(pdfUri) { mutableIntStateOf(0) }
  var renderedBitmap by remember(pdfUri) { mutableStateOf<Bitmap?>(null) }
  var loadError by remember(pdfUri) { mutableStateOf<String?>(null) }

  LaunchedEffect(pdfUri, pageIndex) {
    withContext(Dispatchers.IO) {
      val outcome =
        runCatching {
          context.contentResolver.openFileDescriptor(pdfUri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
              val total = renderer.pageCount
              val safeIdx = pageIndex.coerceIn(0, (total - 1).coerceAtLeast(0))
              renderer.openPage(safeIdx).use { page ->
                val scale = 2
                val bmp =
                  Bitmap.createBitmap(
                    page.width * scale,
                    page.height * scale,
                    Bitmap.Config.ARGB_8888,
                  )
                bmp.eraseColor(AndroidColor.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                total to bmp
              }
            }
          } ?: error("PDF ফাইল খোলা যায়নি")
        }
      outcome
        .onSuccess { (total, bmp) ->
          pageCount = total
          renderedBitmap = bmp
          loadError = null
        }
        .onFailure { err ->
          loadError = err.localizedMessage ?: "PDF প্রিভিউ লোড করা যায়নি"
        }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      renderedBitmap = null
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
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
            text = "PDF লাইভ প্রিভিউ",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (pageCount > 0) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "পৃষ্ঠা ${pageIndex + 1}/$pageCount",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, status.cardBorder),
        modifier = Modifier.fillMaxWidth().aspectRatio(595f / 842f),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxWidth().background(Color.White),
        ) {
          when {
            loadError != null ->
              Text(
                text = loadError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = status.critical,
                modifier = Modifier.padding(16.dp),
              )
            renderedBitmap != null ->
              Image(
                bitmap = renderedBitmap!!.asImageBitmap(),
                contentDescription = "PDF পৃষ্ঠা ${pageIndex + 1}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth(),
              )
            else -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { if (pageIndex > 0) pageIndex-- },
            enabled = pageIndex > 0,
            modifier = Modifier.testTag("pdf_prev_page"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
              contentDescription = "আগের পৃষ্ঠা",
            )
          }
          IconButton(
            onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
            enabled = pageIndex < pageCount - 1,
            modifier = Modifier.testTag("pdf_next_page"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
              contentDescription = "পরের পৃষ্ঠা",
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TextButton(onClick = onDismiss) { Text("বন্ধ") }
          Button(
            onClick = onShare,
            modifier = Modifier.heightIn(min = 48.dp).testTag("pdf_preview_share_button"),
          ) {
            Icon(imageVector = Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("শেয়ার PDF")
          }
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
