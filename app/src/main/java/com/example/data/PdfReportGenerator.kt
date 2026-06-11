package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generateHIPAAReport(context: Context, logs: List<ScanAuditLogEntity>): File {
        val pdfDocument = PdfDocument()
        
        // A4 page size in points (1/72 inch): 595 x 842
        val pageWidth = 595
        val pageHeight = 842
        
        // Items per page
        val logsPerPage = 12
        val totalPages = Math.max(1, (logs.size + logsPerPage - 1) / logsPerPage)
        
        val paintText = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 10f
        }
        
        val paintHeader = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#1B365D") // Midnight Blue style
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val paintTitle = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#111827")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        val paintSub = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#6B7280")
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        
        val paintLine = Paint().apply {
            color = Color.parseColor("#E5E7EB")
            strokeWidth = 1f
        }

        val paintBold = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
        val generatedTime = dateFormat.format(Date())

        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            
            var yPosition = 40f
            
            // Draw Doc Header (only on first page, otherwise shorter form on next pages)
            if (pageIndex == 0) {
                // Header Brand Accent Bar (Blue)
                val paintAccent = Paint().apply { color = Color.parseColor("#0052CC") }
                canvas.drawRect(30f, yPosition, pageWidth.toFloat() - 30f, yPosition + 5f, paintAccent)
                yPosition += 25f
                
                canvas.drawText("BIOGATE BIOMETRIC SYSTEM", 30f, yPosition, paintTitle)
                yPosition += 16f
                canvas.drawText("HIPAA Access Control Audit & Verification Logs Ledger", 30f, yPosition, paintHeader)
                yPosition += 14f
                canvas.drawText("Generated: $generatedTime | Compliance standard: HIPAA Title II Security Rule §164.312", 30f, yPosition, paintSub)
                yPosition += 20f
                
                // Draw metrics boxes
                val successLogs = logs.count { it.outcome == "MATCHED" || it.outcome == "STAFF_AUTHORIZED" }
                val failedLogs = logs.count { it.outcome == "NO_MATCH" || it.outcome == "STAFF_DENIED" }
                val passRate = if (logs.isNotEmpty()) (successLogs.toFloat() / logs.size * 100).toInt() else 100
                
                // Outer Metrics box background
                val paintMetricsBg = Paint().apply { color = Color.parseColor("#F9FAFB") }
                canvas.drawRect(30f, yPosition, pageWidth.toFloat() - 30f, yPosition + 50f, paintMetricsBg)
                
                // Draw internal boundary
                val paintMetricsBorder = Paint().apply {
                    color = Color.parseColor("#E5E7EB")
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                canvas.drawRect(30f, yPosition, pageWidth.toFloat() - 30f, yPosition + 50f, paintMetricsBorder)
                
                yPosition += 18f
                canvas.drawText("SUMMARY STATISTICS:", 45f, yPosition, paintBold)
                canvas.drawText("TOTAL CHECK ATTEMPTS: ${logs.size}", 45f, yPosition + 18f, paintText)
                canvas.drawText("PASSES: $successLogs", 200f, yPosition + 18f, paintText)
                canvas.drawText("DEFLECTIONS: $failedLogs", 300f, yPosition + 18f, paintText)
                canvas.drawText("PASS RATE: $passRate%", 400f, yPosition + 18f, paintBold)
                
                yPosition += 45f
                
                // Section Title
                canvas.drawText("CHRONOLOGICAL ACCESS LEDGER HISTORY", 30f, yPosition, paintBold)
                yPosition += 8f
                canvas.drawLine(30f, yPosition, pageWidth.toFloat() - 30f, yPosition, paintLine)
                yPosition += 15f
            } else {
                canvas.drawText("BIOGATE COMPLIANCE AUDIT LEDGER - CONTINUED (Page ${pageIndex + 1})", 30f, yPosition, paintHeader)
                yPosition += 8f
                canvas.drawLine(30f, yPosition, pageWidth.toFloat() - 30f, yPosition, paintLine)
                yPosition += 20f
            }
            
            // Draw Table column headers
            paintBold.textSize = 9f
            canvas.drawText("TIMESTAMP", 35f, yPosition, paintBold)
            canvas.drawText("METHOD & SCORE", 155f, yPosition, paintBold)
            canvas.drawText("SUBJECT DETAILS [IDENTITY REF]", 265f, yPosition, paintBold)
            canvas.drawText("STAFF ID", 450f, yPosition, paintBold)
            canvas.drawText("OUTCOME", 525f, yPosition, paintBold)
            
            yPosition += 6f
            canvas.drawLine(30f, yPosition, pageWidth.toFloat() - 30f, yPosition, paintLine)
            yPosition += 14f
            
            // List logs corresponding to the current page
            val startIndex = pageIndex * logsPerPage
            val endIndex = Math.min(startIndex + logsPerPage, logs.size)
            
            val logItemPaint = Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val logItemBoldPaint = Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            
            for (i in startIndex until endIndex) {
                val log = logs[i]
                
                // Timestamp
                val logTime = dateFormat.format(Date(log.timestamp))
                canvas.drawText(logTime, 35f, yPosition, logItemPaint)
                
                // Modality & Score
                val isSuccess = log.outcome == "MATCHED" || log.outcome == "STAFF_AUTHORIZED"
                val scoreStr = if (isSuccess) " (%.2f%%)".format(log.accuracyScore) else " (0.00%)"
                canvas.drawText(log.scannedBiometricType + scoreStr, 155f, yPosition, logItemPaint)
                
                // Subject Name / ID
                val nameRef = if (log.subjectName.length > 20) log.subjectName.substring(0, 18) + "..." else log.subjectName
                canvas.drawText("$nameRef [${log.identityRef}]", 265f, yPosition, logItemBoldPaint)
                
                // Operator Staff ID/Username
                val opName = if (log.operatorUsername.length > 12) log.operatorUsername.substring(0, 10) + ".." else log.operatorUsername
                canvas.drawText(opName, 450f, yPosition, logItemPaint)
                
                // Outcome Status
                val statusLabel = if (isSuccess) "PASSED" else "FAILED"
                val statusColorPaint = Paint().apply {
                    isAntiAlias = true
                    color = if (isSuccess) Color.parseColor("#00875A") else Color.parseColor("#D32F2F")
                    textSize = 8.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                
                canvas.drawText(statusLabel, 525f, yPosition, statusColorPaint)
                
                yPosition += 18f
                // Separator line
                canvas.drawLine(30f, yPosition - 6f, pageWidth.toFloat() - 30f, yPosition - 6f, paintLine)
                yPosition += 5f
            }
            
            // Draw HIPAA Legal Confidential Footer
            val paintFooterText = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#9CA3AF")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            canvas.drawText("CONFIDENTIAL - SECURE LOG GENERATED UNDER HIPAA COMPLIANCE MANDATES. FIELD-LEVEL TEMPLATES AES-256 ENCRYPTED.", 30f, 810f, paintFooterText)
            canvas.drawText("Page ${pageIndex + 1} of $totalPages", 520f, 810f, paintFooterText)
            
            pdfDocument.finishPage(page)
        }
        
        val fileName = "BioGate_HIPAA_Compliance_Audit_Report_${System.currentTimeMillis()}.pdf"
        val file = File(context.cacheDir, fileName)
        
        file.outputStream().use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        
        return file
    }
}
