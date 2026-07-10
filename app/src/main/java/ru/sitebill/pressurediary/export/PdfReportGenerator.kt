package ru.sitebill.pressurediary.export

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.ui.common.label
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val PAGE_WIDTH = 595
private const val PAGE_HEIGHT = 842
private const val MARGIN = 40f
private const val ROW_HEIGHT = 22f
private const val ROWS_PER_PAGE = 30

object PdfReportGenerator {

    /** Renders the whole diary as a simple paginated table and writes it to the cache dir. */
    fun generate(context: Context, entries: List<MeasurementEntry>): File {
        val document = PdfDocument()
        val zone = ZoneId.systemDefault()
        val dateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

        val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true }
        val headerPaint = Paint().apply { textSize = 11f; isFakeBoldText = true }
        val bodyPaint = Paint().apply { textSize = 10f }
        val notePaint = Paint().apply { textSize = 9f; color = android.graphics.Color.DKGRAY }

        val sorted = entries.sortedByDescending { it.timestampMillis }
        val pages = if (sorted.isEmpty()) listOf(emptyList()) else sorted.chunked(ROWS_PER_PAGE)

        pages.forEachIndexed { pageIndex, rows ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            var y = MARGIN

            if (pageIndex == 0) {
                canvas.drawText("Дневник артериального давления", MARGIN, y, titlePaint)
                y += 22f
                canvas.drawText("Сформировано: ${java.time.LocalDate.now(zone).format(dateFmt)}", MARGIN, y, notePaint)
                y += 24f
            }

            val columns = listOf("Дата" to 0f, "Время" to 70f, "Сист." to 130f, "Диаст." to 190f, "Пульс" to 250f, "Самочувствие" to 310f)
            columns.forEach { (label, offset) -> canvas.drawText(label, MARGIN + offset, y, headerPaint) }
            y += ROW_HEIGHT

            rows.forEach { entry ->
                val dt = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone)
                canvas.drawText(dt.format(dateFmt), MARGIN + 0f, y, bodyPaint)
                canvas.drawText(dt.format(timeFmt), MARGIN + 70f, y, bodyPaint)
                canvas.drawText("${entry.systolic}", MARGIN + 130f, y, bodyPaint)
                canvas.drawText("${entry.diastolic}", MARGIN + 190f, y, bodyPaint)
                canvas.drawText("${entry.pulse}", MARGIN + 250f, y, bodyPaint)
                canvas.drawText(entry.wellbeing.label(), MARGIN + 310f, y, bodyPaint)
                y += ROW_HEIGHT
            }

            if (pageIndex == pages.lastIndex && sorted.isNotEmpty()) {
                y += 12f
                canvas.drawText("Средние показатели за период", MARGIN, y, headerPaint)
                y += ROW_HEIGHT
                val avgSys = sorted.map { it.systolic }.average().toInt()
                val avgDia = sorted.map { it.diastolic }.average().toInt()
                val avgPulse = sorted.map { it.pulse }.average().toInt()
                canvas.drawText("Среднее давление: $avgSys/$avgDia мм рт. ст.", MARGIN, y, bodyPaint)
                y += ROW_HEIGHT
                canvas.drawText("Средний пульс: $avgPulse уд/мин", MARGIN, y, bodyPaint)
                y += ROW_HEIGHT
                canvas.drawText("Всего измерений: ${sorted.size}", MARGIN, y, bodyPaint)
            }

            document.finishPage(page)
        }

        val file = File(context.cacheDir, "diary-export.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }
}
