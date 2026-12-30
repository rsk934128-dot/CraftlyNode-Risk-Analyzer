package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AuditProfile
import com.example.data.CheckStatus
import com.example.data.CurrencyMode
import com.example.data.DecisionVerdict
import com.example.data.NodeAuditContent
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

object ReportExporter {

  private fun formatMoney(amount: Float, currency: CurrencyMode): String {
    val pattern = if (currency == CurrencyMode.USD) "%.2f" else "%.0f"
    val sign = if (amount < 0f) "-" else ""
    return "$sign${currency.symbol}${String.format(Locale.US, pattern, abs(amount))}"
  }

  private fun timestamp(): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date())

  fun buildMarkdownReport(
    profile: AuditProfile,
    comparisonProfiles: List<AuditProfile> = emptyList(),
  ): String {
    val calc = profile.calculator
    val sb = StringBuilder()
    sb.appendLine("# নোডঅডিট (NodeAudit) — P2P এআই ডিসিশন অডিট রিপোর্ট")
    sb.appendLine()
    sb.appendLine("- **প্রোফাইল:** ${profile.name}")
    sb.appendLine("- **প্ল্যাটফর্ম:** ${profile.platformName}")
    sb.appendLine("- **হার্ডওয়্যার:** ${profile.hardwareLabel}")
    sb.appendLine("- **তারিখ:** ${timestamp()}")
    sb.appendLine("- **সিদ্ধান্ত:** **${profile.verdict.labelBn}** — ${profile.verdict.detailBn}")
    sb.appendLine()
    sb.appendLine("## সারসংক্ষেপ")
    sb.appendLine()
    sb.appendLine("| সূচক | মান |")
    sb.appendLine("| --- | --- |")
    sb.appendLine("| প্রস্তুতির স্কোর | ${profile.readinessPercent}% |")
    sb.appendLine("| যাচাইকৃত / ঝুঁকিপূর্ণ / বাকি / N/A | ${profile.verifiedCount} / ${profile.flaggedCount} / ${profile.pendingCount} / ${profile.naCount} |")
    sb.appendLine("| মাসিক বিদ্যুৎ খরচ | ${formatMoney(calc.monthlyElectricityCost, calc.currency)} (${String.format(Locale.US, "%.1f", calc.monthlyKwh)} kWh) |")
    if (calc.includeDepreciation) {
      sb.appendLine("| মাসিক হার্ডওয়্যার ক্ষয় | ${formatMoney(calc.activeDepreciationCost, calc.currency)} |")
    }
    sb.appendLine("| মোট মাসিক খরচ | ${formatMoney(calc.monthlyTotalCost, calc.currency)} |")
    sb.appendLine("| ব্রেক-ইভেন আয় | ${formatMoney(calc.breakEvenMonthlyPayout, calc.currency)} / মাস |")
    sb.appendLine("| সম্ভাব্য মাসিক আয় | ${formatMoney(calc.monthlyPayout, calc.currency)} |")
    sb.appendLine("| নিট মাসিক ব্যালেন্স | **${formatMoney(calc.netMonthlyBalance, calc.currency)}** |")
    sb.appendLine("| থার্মাল চাপ | ${calc.thermalLoadScore}% (${calc.thermalLabelBn}) |")
    sb.appendLine()

    if (comparisonProfiles.size >= 2) {
      sb.appendLine("## প্রোফাইল তুলনা (Side-by-Side)")
      sb.appendLine()
      sb.appendLine("| প্রোফাইল | সিদ্ধান্ত | স্কোর | ঝুঁকিপূর্ণ | মোট খরচ/মাস | নিট ব্যালেন্স | থার্মাল |")
      sb.appendLine("| --- | --- | --- | --- | --- | --- | --- |")
      comparisonProfiles.forEach { p ->
        val pc = p.calculator
        sb.appendLine(
          "| ${p.name} (${p.platformName}) | ${p.verdict.labelBn} | ${p.readinessPercent}% | ${p.flaggedCount} | ${formatMoney(pc.monthlyTotalCost, pc.currency)} | ${formatMoney(pc.netMonthlyBalance, pc.currency)} | ${pc.thermalLoadScore}% |"
        )
      }
      sb.appendLine()
    }

    if (profile.snapshots.isNotEmpty()) {
      sb.appendLine("## অডিট ইতিহাস (স্ন্যাপশট)")
      sb.appendLine()
      val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.US)
      profile.snapshots.takeLast(8).forEach { snap ->
        sb.appendLine("- ${sdf.format(Date(snap.timestampMs))}: স্কোর **${snap.readinessPercent}%**, ঝুঁকি ${snap.flaggedCount}, ${snap.verdict.labelBn}" + if (snap.note.isNotBlank()) " — _${snap.note}_" else "")
      }
      sb.appendLine()
    }

    sb.appendLine("## বিস্তারিত চেকলিস্ট")
    sb.appendLine()
    NodeAuditContent.checklistCategories.forEach { category ->
      val mult = profile.categoryMultiplier(category.id)
      val weightNote = if (mult != 1.0f) " [গুরুত্ব ${String.format(Locale.US, "%.1f", mult)}x]" else ""
      sb.appendLine("### ${category.indexNumber}. ${category.titleBn} (${category.englishTag})$weightNote")
      profile.itemsForCategory(category.id).forEach { item ->
        val status = profile.checkStatuses[item.id] ?: CheckStatus.PENDING
        val marker =
          when (status) {
            CheckStatus.VERIFIED -> "[x]"
            CheckStatus.FLAGGED -> "[!]"
            CheckStatus.NOT_APPLICABLE -> "[-]"
            CheckStatus.PENDING -> "[ ]"
          }
        val tag = if (item.isCustom) " *(কাস্টম)*" else ""
        sb.appendLine("- $marker **${status.labelBn}** — ${item.questionBn}$tag")
      }
      val note = profile.categoryNotes[category.id]?.trim().orEmpty()
      if (note.isNotEmpty()) sb.appendLine("> **নোট:** $note")
      sb.appendLine()
    }
    sb.appendLine("---")
    sb.appendLine("_Generated offline by NodeAudit_")
    return sb.toString()
  }

  fun exportPdfReport(
    context: Context,
    profile: AuditProfile,
    comparisonProfiles: List<AuditProfile> = emptyList(),
  ): Result<Uri> {
    return runCatching {
      val pageWidth = 595
      val pageHeight = 842
      val margin = 36f
      val contentWidth = (pageWidth - margin * 2).toInt()

      val baseTypeface =
        runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_bengali) }
          .getOrNull() ?: Typeface.DEFAULT
      val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

      val document = PdfDocument()
      var pageNumber = 1
      var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
      var canvas: Canvas = page.canvas
      var cursorY = margin

      val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
      val linePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#CBD5E1")
          strokeWidth = 1f
        }

      fun drawFooter(c: Canvas, pNum: Int) {
        val footerPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 9f
            color = Color.parseColor("#64748B")
          }
        c.drawLine(margin, pageHeight - 30f, pageWidth - margin, pageHeight - 30f, linePaint)
        c.drawText("নোডঅডিট (NodeAudit) — অফলাইন অডিট রিপোর্ট", margin, pageHeight - 16f, footerPaint)
        val pText = "পৃষ্ঠা $pNum"
        c.drawText(pText, pageWidth - margin - footerPaint.measureText(pText), pageHeight - 16f, footerPaint)
      }

      fun ensureSpace(neededHeight: Float) {
        if (cursorY + neededHeight > pageHeight - 44f) {
          drawFooter(canvas, pageNumber)
          document.finishPage(page)
          pageNumber++
          page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
          canvas = page.canvas
          cursorY = margin
        }
      }

      fun drawWrappedText(
        text: String,
        textSize: Float,
        colorHex: String,
        bold: Boolean = false,
        xOffset: Float = 0f,
        maxWidth: Int = contentWidth - xOffset.toInt(),
        extraBottomSpace: Float = 4f,
      ) {
        val paint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = if (bold) boldTypeface else baseTypeface
            this.textSize = textSize
            color = Color.parseColor(colorHex)
          }
        val layout =
          StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(60))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.12f)
            .setIncludePad(false)
            .build()
        ensureSpace(layout.height + extraBottomSpace)
        canvas.save()
        canvas.translate(margin + xOffset, cursorY)
        layout.draw(canvas)
        canvas.restore()
        cursorY += layout.height + extraBottomSpace
      }

      // Header Banner
      bgPaint.color = Color.parseColor("#0A101D")
      canvas.drawRoundRect(RectF(margin, cursorY, pageWidth - margin, cursorY + 94f), 12f, 12f, bgPaint)
      val accentPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = boldTypeface; textSize = 10f; color = Color.parseColor("#22D3EE")
      }
      val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = boldTypeface; textSize = 17f; color = Color.WHITE
      }
      val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = baseTypeface; textSize = 9.5f; color = Color.parseColor("#CBD5E1")
      }
      canvas.drawText("নোডঅডিট • P2P এআই ডিসিশন রিপোর্ট", margin + 16f, cursorY + 25f, accentPaint)
      canvas.drawText(profile.name, margin + 16f, cursorY + 49f, titlePaint)
      canvas.drawText(
        "প্ল্যাটফর্ম: ${profile.platformName}  |  হার্ডওয়্যার: ${profile.hardwareLabel}  |  ${timestamp()}",
        margin + 16f,
        cursorY + 71f,
        subPaint,
      )
      cursorY += 108f

      // Decision Verdict Strip
      val (verdictBg, verdictHex) =
        when (profile.verdict) {
          DecisionVerdict.PROCEED_CAUTIOUSLY -> "#D1FAE5" to "#047857"
          DecisionVerdict.HOLD_AND_VERIFY -> "#FEF3C7" to "#B45309"
          DecisionVerdict.HIGH_RISK_AVOID -> "#FFE4E6" to "#BE123C"
        }
      bgPaint.color = Color.parseColor(verdictBg)
      canvas.drawRoundRect(RectF(margin, cursorY, pageWidth - margin, cursorY + 48f), 10f, 10f, bgPaint)
      canvas.drawText(
        "সিদ্ধান্ত: ${profile.verdict.labelBn}",
        margin + 14f,
        cursorY + 20f,
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTypeface; textSize = 12.5f; color = Color.parseColor(verdictHex) },
      )
      canvas.drawText(
        profile.verdict.detailBn,
        margin + 14f,
        cursorY + 37f,
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = baseTypeface; textSize = 9.5f; color = Color.parseColor(verdictHex) },
      )
      cursorY += 62f

      // Embedded Charts Row: Readiness Arc Gauge (left) + 12-Month Cost vs Payout Chart (right)
      val calc = profile.calculator
      val chartRowHeight = 112f
      bgPaint.color = Color.parseColor("#F8FAFC")
      canvas.drawRoundRect(RectF(margin, cursorY, margin + 150f, cursorY + chartRowHeight), 10f, 10f, bgPaint)
      canvas.drawRoundRect(RectF(margin + 162f, cursorY, pageWidth - margin, cursorY + chartRowHeight), 10f, 10f, bgPaint)

      // Gauge arc
      val gaugeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 10f; strokeCap = Paint.Cap.ROUND; color = Color.parseColor("#E2E8F0")
      }
      val arcRect = RectF(margin + 36f, cursorY + 18f, margin + 114f, cursorY + 96f)
      canvas.drawArc(arcRect, 150f, 240f, false, gaugeStroke)
      gaugeStroke.color = Color.parseColor(
        when {
          profile.readinessPercent >= 75 -> "#059669"
          profile.readinessPercent >= 35 -> "#D97706"
          else -> "#E11D48"
        }
      )
      canvas.drawArc(arcRect, 150f, (profile.readinessPercent / 100f) * 240f, false, gaugeStroke)
      val gValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = boldTypeface; textSize = 16f; color = Color.parseColor("#0F172A"); textAlign = Paint.Align.CENTER
      }
      canvas.drawText("${profile.readinessPercent}%", margin + 75f, cursorY + 61f, gValPaint)
      val gSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = baseTypeface; textSize = 8.5f; color = Color.parseColor("#475569"); textAlign = Paint.Align.CENTER
      }
      canvas.drawText("প্রস্তুতি স্কোর", margin + 75f, cursorY + 76f, gSubPaint)
      canvas.drawText(
        "যাচাই ${profile.verifiedCount} | ঝুঁকি ${profile.flaggedCount} | N/A ${profile.naCount}",
        margin + 75f,
        cursorY + 102f,
        gSubPaint,
      )

      // 12-Month Cumulative Chart
      val cLeft = margin + 178f
      val cRight = pageWidth - margin - 14f
      val cTop = cursorY + 26f
      val cBottom = cursorY + 92f
      val cWidth = cRight - cLeft
      val cHeight = cBottom - cTop

      canvas.drawText(
        "১২ মাসের ক্রমপুঞ্জিত খরচ বনাম আয়",
        cLeft,
        cursorY + 16f,
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTypeface; textSize = 9.5f; color = Color.parseColor("#0F172A") },
      )
      val costSeries = calc.cumulativeCostSeries
      val paySeries = calc.cumulativePayoutSeries
      val maxVal = max(max(costSeries.maxOrNull() ?: 1f, paySeries.maxOrNull() ?: 1f), 10f) * 1.1f

      canvas.drawLine(cLeft, cBottom, cRight, cBottom, linePaint)
      canvas.drawLine(cLeft, cTop, cLeft, cBottom, linePaint)

      val costPath = Path()
      val payPath = Path()
      costSeries.forEachIndexed { idx, v ->
        val x = cLeft + (idx / 11f) * cWidth
        val y = cBottom - (v / maxVal).coerceIn(0f, 1f) * cHeight
        if (idx == 0) costPath.moveTo(x, y) else costPath.lineTo(x, y)
      }
      paySeries.forEachIndexed { idx, v ->
        val x = cLeft + (idx / 11f) * cWidth
        val y = cBottom - (v / maxVal).coerceIn(0f, 1f) * cHeight
        if (idx == 0) payPath.moveTo(x, y) else payPath.lineTo(x, y)
      }
      val chartLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 2.4f; strokeCap = Paint.Cap.ROUND
      }
      chartLine.color = Color.parseColor("#E11D48")
      canvas.drawPath(costPath, chartLine)
      chartLine.color = Color.parseColor("#059669")
      canvas.drawPath(payPath, chartLine)

      val legPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = baseTypeface; textSize = 8f }
      legPaint.color = Color.parseColor("#E11D48")
      canvas.drawText("■ খরচ: ${formatMoney(calc.annualTotalCost, calc.currency)}", cLeft, cursorY + 105f, legPaint)
      legPaint.color = Color.parseColor("#059669")
      canvas.drawText("■ আয়: ${formatMoney(calc.monthlyPayout * 12f, calc.currency)}", cLeft + 115f, cursorY + 105f, legPaint)

      cursorY += chartRowHeight + 14f

      // Key financial line
      drawWrappedText(
        "মাসিক মোট খরচ: ${formatMoney(calc.monthlyTotalCost, calc.currency)}  •  ব্রেক-ইভেন আয়: ${formatMoney(calc.breakEvenMonthlyPayout, calc.currency)}  •  নিট ব্যালেন্স: ${formatMoney(calc.netMonthlyBalance, calc.currency)}  •  থার্মাল চাপ: ${calc.thermalLoadScore}%",
        textSize = 9.5f,
        colorHex = "#334155",
        bold = true,
        extraBottomSpace = 8f,
      )

      // Comparison summary
      if (comparisonProfiles.size >= 2) {
        drawWrappedText("প্রোফাইল তুলনামূলক সারণি", 12f, "#0E7490", bold = true, extraBottomSpace = 4f)
        comparisonProfiles.forEach { p ->
          val pc = p.calculator
          drawWrappedText(
            "• ${p.name} (${p.platformName}): স্কোর ${p.readinessPercent}%, ঝুঁকি ${p.flaggedCount}, খরচ ${formatMoney(pc.monthlyTotalCost, pc.currency)}, নিট ${formatMoney(pc.netMonthlyBalance, pc.currency)} — ${p.verdict.labelBn}",
            9.2f,
            "#1E293B",
            extraBottomSpace = 3f,
          )
        }
        cursorY += 6f
      }

      // Snapshots summary
      if (profile.snapshots.isNotEmpty()) {
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.US)
        drawWrappedText("অডিট ইতিহাস (সাম্প্রতিক স্ন্যাপশট)", 12f, "#0E7490", bold = true, extraBottomSpace = 4f)
        profile.snapshots.takeLast(5).forEach { s ->
          val notePart = if (s.note.isNotBlank()) " — ${s.note}" else ""
          drawWrappedText(
            "• ${sdf.format(Date(s.timestampMs))}: স্কোর ${s.readinessPercent}%, ঝুঁকি ${s.flaggedCount}, ${s.verdict.labelBn}$notePart",
            9.2f,
            "#334155",
            extraBottomSpace = 2f,
          )
        }
        cursorY += 6f
      }

      // Detailed Checklist
      drawWrappedText("বিস্তারিত চেকলিস্ট ও নোট", 12f, "#0E7490", bold = true, extraBottomSpace = 6f)
      NodeAuditContent.checklistCategories.forEach { category ->
        ensureSpace(46f)
        val mult = profile.categoryMultiplier(category.id)
        val wLabel = if (mult != 1.0f) " [ওজন ${String.format(Locale.US, "%.1f", mult)}x]" else ""
        drawWrappedText(
          "${category.indexNumber}. ${category.titleBn} (${category.englishTag})$wLabel",
          10.8f,
          "#0F172A",
          bold = true,
          extraBottomSpace = 3f,
        )
        profile.itemsForCategory(category.id).forEach { item ->
          val status = profile.checkStatuses[item.id] ?: CheckStatus.PENDING
          val statusColor =
            when (status) {
              CheckStatus.VERIFIED -> "#047857"
              CheckStatus.FLAGGED -> "#BE123C"
              CheckStatus.NOT_APPLICABLE -> "#64748B"
              CheckStatus.PENDING -> "#475569"
            }
          val customSuffix = if (item.isCustom) " (কাস্টম)" else ""
          drawWrappedText(
            "[${status.labelBn}] ${item.questionBn}$customSuffix",
            9.5f,
            statusColor,
            xOffset = 10f,
            extraBottomSpace = 2.5f,
          )
        }
        val note = profile.categoryNotes[category.id]?.trim().orEmpty()
        if (note.isNotEmpty()) {
          drawWrappedText("নোট: $note", 9.2f, "#475569", xOffset = 10f, extraBottomSpace = 3f)
        }
        cursorY += 4f
        ensureSpace(8f)
        canvas.drawLine(margin, cursorY, pageWidth - margin, cursorY, linePaint)
        cursorY += 7f
      }

      drawFooter(canvas, pageNumber)
      document.finishPage(page)

      val dir = File(context.cacheDir, "reports").apply { mkdirs() }
      val safeSlug = profile.platformName.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "audit" }
      val file = File(dir, "nodeaudit_${safeSlug}_${System.currentTimeMillis()}.pdf")
      FileOutputStream(file).use { out -> document.writeTo(out) }
      document.close()

      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
  }

  private fun csvCell(raw: String): String {
    val escaped = raw.replace("\"", "\"\"")
    return "\"$escaped\""
  }

  fun buildCsvContent(profiles: List<AuditProfile>): String {
    val sb = StringBuilder()
    // UTF-8 BOM so Microsoft Excel renders Bengali text properly
    sb.append('\uFEFF')
    sb.appendLine(
      listOf(
        "Profile",
        "Platform",
        "Hardware",
        "Verdict",
        "Readiness%",
        "Verified",
        "Flagged",
        "NA",
        "Pending",
        "Currency",
        "Watts",
        "DailyHours",
        "MonthlyKwh",
        "ElectricityCost",
        "DepreciationCost",
        "TotalCost",
        "BreakEvenPayout",
        "MonthlyPayout",
        "NetBalance",
        "ThermalScore%",
      ).joinToString(",") { csvCell(it) }
    )
    profiles.forEach { p ->
      val c = p.calculator
      sb.appendLine(
        listOf(
          p.name,
          p.platformName,
          p.hardwareLabel,
          p.verdict.labelBn,
          p.readinessPercent.toString(),
          p.verifiedCount.toString(),
          p.flaggedCount.toString(),
          p.naCount.toString(),
          p.pendingCount.toString(),
          c.currency.name,
          c.watts.toInt().toString(),
          c.dailyHours.toInt().toString(),
          String.format(Locale.US, "%.1f", c.monthlyKwh),
          String.format(Locale.US, "%.2f", c.monthlyElectricityCost),
          String.format(Locale.US, "%.2f", c.activeDepreciationCost),
          String.format(Locale.US, "%.2f", c.monthlyTotalCost),
          String.format(Locale.US, "%.2f", c.breakEvenMonthlyPayout),
          String.format(Locale.US, "%.2f", c.monthlyPayout),
          String.format(Locale.US, "%.2f", c.netMonthlyBalance),
          c.thermalLoadScore.toString(),
        ).joinToString(",") { csvCell(it) }
      )
    }
    return sb.toString()
  }

  fun exportCsvReport(context: Context, profiles: List<AuditProfile>): Result<Uri> {
    return runCatching {
      val dir = File(context.cacheDir, "reports").apply { mkdirs() }
      val file = File(dir, "nodeaudit_export_${System.currentTimeMillis()}.csv")
      file.writeText(buildCsvContent(profiles), Charsets.UTF_8)
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
  }
}
