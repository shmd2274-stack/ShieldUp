package com.example.shieldup.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.example.shieldup.BuildConfig
import com.example.shieldup.data.remote.DailyAppSummary
import com.example.shieldup.data.remote.DailyReportResponse
import com.example.shieldup.data.remote.WeeklyReportResponse
import com.itextpdf.io.font.constants.StandardFonts
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.properties.TextAlignment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
class ReportDownloader(private val context: Context) {

    companion object {
        private const val DATE_FORMAT = "yyyy-MM-dd_HH-mm-ss"
    }

    fun downloadWeeklyReport(
        weeklyReport: WeeklyReportResponse,
        dailyReports: List<DailyReportResponse>
    ) {
        try {
            val fileName = "ShieldUP_Weekly_Report_${getCurrentTimestamp()}.pdf"
            val file = createPdfFile(fileName)

            createWeeklyReportPdf(file, weeklyReport, dailyReports)

            showSuccessMessage("Weekly report downloaded successfully")
            openPdfFile(file)
        } catch (e: Exception) {
            showErrorMessage("Failed to download report: ${e.message}")
            e.printStackTrace()
        }
    }

    fun downloadDailyReport(dailyReport: DailyReportResponse) {
        try {
            val fileName = "ShieldUP_Daily_Report_${dailyReport.date}.pdf"
            val file = createPdfFile(fileName)

            createDailyReportPdf(file, dailyReport)

            showSuccessMessage("Daily report downloaded successfully")
            openPdfFile(file)
        } catch (e: Exception) {
            showErrorMessage("Failed to download report: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun createPdfFile(fileName: String): File {
        val downloadsDir = context.getExternalFilesDir(null) ?: context.filesDir
        val reportsDir = File(downloadsDir, "ShieldUP_Reports")

        if (!reportsDir.exists()) {
            reportsDir.mkdirs()
        }

        return File(reportsDir, fileName)
    }

    private fun createWeeklyReportPdf(
        file: File,
        weeklyReport: WeeklyReportResponse,
        dailyReports: List<DailyReportResponse>
    ) {
        val pdfWriter = PdfWriter(FileOutputStream(file))
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)

        val font = PdfFontFactory.createFont(StandardFonts.HELVETICA)
        val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

        // Title
        val title = Paragraph()
            .add(Text("ShieldUP Weekly Report").setFont(boldFont).setFontSize(20f).setFontColor(DeviceRgb(1, 54, 109)))
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(20f)
        document.add(title)

        // Period
        val period = Paragraph()
            .add(Text("Period: ${weeklyReport.week_start} to ${weeklyReport.week_end}")
                .setFont(font).setFontSize(12f))
            .setMarginBottom(15f)
        document.add(period)

        // Summary
        val summaryTitle = Paragraph()
            .add(Text("Summary").setFont(boldFont).setFontSize(14f).setFontColor(ColorConstants.BLUE))
            .setMarginBottom(10f)
        document.add(summaryTitle)

        val overallRisk = calculateOverallRisk(dailyReports)
        document.add(Paragraph("Overall Risk Level: $overallRisk").setFont(font).setFontSize(11f))

        weeklyReport.most_dangerous_app?.let {
            document.add(Paragraph("Most Dangerous App: $it").setFont(font).setFontSize(11f))
        }
        document.add(Paragraph("\n"))

        // Apps Analysis
        val appsTitle = Paragraph()
            .add(Text("Apps Analysis").setFont(boldFont).setFontSize(14f).setFontColor(ColorConstants.BLUE))
            .setMarginBottom(10f)
        document.add(appsTitle)

        weeklyReport.apps.forEach { app ->
            document.add(Paragraph("App: ${app.app_name}").setFont(boldFont).setFontSize(12f))
            document.add(Paragraph("  • Average Confidence: ${String.format("%.2f", app.avg_confidence * 100)}%").setFont(font).setFontSize(10f))
            document.add(Paragraph("  • Peak Risk: ${app.peak_risk} on ${app.peak_risk_day}").setFont(font).setFontSize(10f))
            document.add(Paragraph("  • Daily Details:").setFont(font).setFontSize(10f))

            app.daily_risks.entries
                .sortedBy { it.key }
                .forEach { (date, risk) ->
                    document.add(Paragraph("    - $date: $risk").setFont(font).setFontSize(9f))
                }
            document.add(Paragraph("\n"))
        }

        // Daily Reports
        val dailyTitle = Paragraph()
            .add(Text("Daily Reports").setFont(boldFont).setFontSize(14f).setFontColor(ColorConstants.BLUE))
            .setMarginBottom(10f)
        document.add(dailyTitle)

        val validDailyReports = dailyReports.ifEmpty {
            createDailyReportsFromWeekly(weeklyReport)
        }

        validDailyReports.sortedByDescending { it.date }.forEach { daily ->
            if (daily.apps.isNotEmpty()) {
                document.add(Paragraph("Date: ${daily.date}").setFont(boldFont).setFontSize(11f))
                document.add(Paragraph("  • Overall Level: ${daily.overall_risk_level}").setFont(font).setFontSize(10f))
                daily.most_dangerous_app?.let {
                    document.add(Paragraph("  • Most Dangerous: $it").setFont(font).setFontSize(10f))
                }
                daily.safest_app?.let {
                    document.add(Paragraph("  • Safest: $it").setFont(font).setFontSize(10f))
                }

                daily.apps.forEach { app ->
                    document.add(Paragraph("  • ${app.app_name}:").setFont(font).setFontSize(10f))
                    document.add(Paragraph("    - Total Sessions: ${app.total_sessions}").setFont(font).setFontSize(9f))
                    document.add(Paragraph("    - Highest Risk: ${app.highest_risk}").setFont(font).setFontSize(9f))
                    document.add(Paragraph("    - Avg Confidence: ${String.format("%.2f", app.avg_confidence * 100)}%").setFont(font).setFontSize(9f))
                }
                document.add(Paragraph("\n"))
            }
        }

        // Footer
        val footer = Paragraph()
            .add(Text("\n" + "=" * 50 + "\n").setFont(font).setFontSize(8f))
            .add(Text("This report was generated by ShieldUP App\n").setFont(font).setFontSize(9f))
            .add(Text("Generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}").setFont(font).setFontSize(9f))
            .setTextAlignment(TextAlignment.CENTER)
        document.add(footer)

        document.close()
    }

    private fun createDailyReportPdf(file: File, dailyReport: DailyReportResponse) {
        val pdfWriter = PdfWriter(FileOutputStream(file))
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)

        val font = PdfFontFactory.createFont(StandardFonts.HELVETICA)
        val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

        // Title
        val title = Paragraph()
            .add(Text("ShieldUP Daily Report").setFont(boldFont).setFontSize(20f).setFontColor(DeviceRgb(1, 54, 109)))
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(20f)
        document.add(title)

        // Date
        document.add(Paragraph("Date: ${dailyReport.date}").setFont(font).setFontSize(12f))
        document.add(Paragraph("\n"))

        // Summary
        val summaryTitle = Paragraph()
            .add(Text("Daily Summary").setFont(boldFont).setFontSize(14f).setFontColor(ColorConstants.BLUE))
            .setMarginBottom(10f)
        document.add(summaryTitle)

        document.add(Paragraph("Overall Risk Level: ${dailyReport.overall_risk_level}").setFont(font).setFontSize(11f))
        dailyReport.most_dangerous_app?.let {
            document.add(Paragraph("Most Dangerous App: $it").setFont(font).setFontSize(11f))
        }
        dailyReport.safest_app?.let {
            document.add(Paragraph("Safest App: $it").setFont(font).setFontSize(11f))
        }
        document.add(Paragraph("\n"))

        // Apps Details
        val appsTitle = Paragraph()
            .add(Text("Apps Details").setFont(boldFont).setFontSize(14f).setFontColor(ColorConstants.BLUE))
            .setMarginBottom(10f)
        document.add(appsTitle)

        dailyReport.apps.forEach { app ->
            document.add(Paragraph("App: ${app.app_name}").setFont(boldFont).setFontSize(12f))
            document.add(Paragraph("  • Total Sessions: ${app.total_sessions}").setFont(font).setFontSize(10f))
            document.add(Paragraph("  • Highest Risk: ${app.highest_risk}").setFont(font).setFontSize(10f))
            document.add(Paragraph("  • Average Confidence: ${String.format("%.2f", app.avg_confidence * 100)}%").setFont(font).setFontSize(10f))
            document.add(Paragraph("\n"))
        }

        // Footer
        val footer = Paragraph()
            .add(Text("\n" + "=" * 50 + "\n").setFont(font).setFontSize(8f))
            .add(Text("This report was generated by ShieldUP App\n").setFont(font).setFontSize(9f))
            .add(Text("Generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}").setFont(font).setFontSize(9f))
            .setTextAlignment(TextAlignment.CENTER)
        document.add(footer)

        document.close()
    }

    private fun createDailyReportsFromWeekly(weeklyReport: WeeklyReportResponse): List<DailyReportResponse> {
        val reports = mutableListOf<DailyReportResponse>()

        val dateAppMap = mutableMapOf<String, MutableList<DailyAppSummary>>()

        weeklyReport.apps.forEach { app ->
            app.daily_risks.forEach { (date, risk) ->
                val summary = DailyAppSummary(
                    app_name = app.app_name,
                    total_sessions = 1,
                    highest_risk = risk,
                    avg_confidence = app.avg_confidence,
                    risk_counts = com.example.shieldup.data.remote.RiskCounts()
                )
                dateAppMap.getOrPut(date) { mutableListOf() }.add(summary)
            }
        }

        dateAppMap.forEach { (date, apps) ->
            val overallRisk = when {
                apps.any { it.highest_risk == "High Risk" } -> "High"
                apps.any { it.highest_risk == "Medium Risk" } -> "Medium"
                else -> "Low"
            }

            val mostDangerous = apps.maxByOrNull {
                when(it.highest_risk) {
                    "High Risk" -> 3
                    "Medium Risk" -> 2
                    else -> 1
                }
            }?.app_name

            val safest = apps.minByOrNull {
                when(it.highest_risk) {
                    "High Risk" -> 3
                    "Medium Risk" -> 2
                    else -> 1
                }
            }?.app_name

            reports.add(
                DailyReportResponse(
                    date = date,
                    overall_risk_level = overallRisk,
                    most_dangerous_app = mostDangerous,
                    safest_app = safest,
                    apps = apps
                )
            )
        }

        return reports
    }

    private fun openPdfFile(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }

            context.startActivity(intent)
        } catch (e: Exception) {
            sharePdfFile(file)
        }
    }

    private fun sharePdfFile(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            context.startActivity(Intent.createChooser(shareIntent, "Share Report").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (e: Exception) {
            showErrorMessage("Report saved to: ${file.absolutePath}")
        }
    }

    private fun calculateOverallRisk(dailyReports: List<DailyReportResponse>): String {
        if (dailyReports.isEmpty()) return "Unknown"

        val riskCounts = mutableMapOf("Low" to 0, "Medium" to 0, "High" to 0)

        dailyReports.forEach { report ->
            val risk = when (report.overall_risk_level) {
                "منخفض" -> "Low"
                "متوسط" -> "Medium"
                "مرتفع" -> "High"
                else -> report.overall_risk_level
            }
            riskCounts[risk] = riskCounts.getOrDefault(risk, 0) + 1
        }

        return when {
            (riskCounts["High"] ?: 0) > 0 -> "High"
            (riskCounts["Medium"] ?: 0) > (riskCounts["Low"] ?: 0) -> "Medium"
            else -> "Low"
        }
    }

    private fun showSuccessMessage(message: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun showErrorMessage(message: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(Date())
    }

    private operator fun String.times(count: Int): String {
        return this.repeat(count)
    }
}