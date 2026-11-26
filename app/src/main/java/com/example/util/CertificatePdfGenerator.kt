package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.CertificateRecord
import com.example.data.InstitutionInfo
import java.io.File
import java.io.FileOutputStream

object CertificatePdfGenerator {

    fun generateAndSharePdf(context: Context, certificate: CertificateRecord): Result<File> {
        return try {
            val doc = PdfDocument()
            // A4 Landscape in points (72 dpi): 842 x 595
            val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
            val page = doc.startPage(pageInfo)
            drawCertificate(context, page.canvas, certificate)
            doc.finishPage(page)

            val certDir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val outFile = File(certDir, "${certificate.certificateNumber}.pdf")
            FileOutputStream(outFile).use { fos ->
                doc.writeTo(fos)
            }
            doc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(viewIntent, "Open / Print Alor Dishari Certificate")
            context.startActivity(chooser)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawCertificate(context: Context, canvas: Canvas, cert: CertificateRecord) {
        val w = 842f
        val h = 595f

        val bgPaint = Paint().apply { color = Color.parseColor("#FAF7F0") }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val navyBorder = Paint().apply {
            color = Color.parseColor("#0B1D3A")
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRect(22f, 22f, w - 22f, h - 22f, navyBorder)

        val goldBorder = Paint().apply {
            color = Color.parseColor("#C9A227")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(36f, 36f, w - 36f, h - 36f, goldBorder)

        val displayFont = ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF
        val bengaliFont = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT

        val instPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1D3A")
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(displayFont, Typeface.BOLD)
        }
        canvas.drawText(InstitutionInfo.INSTITUTION_NAME, w / 2f, 88f, instPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#163A70")
            textSize = 13f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bengaliFont, Typeface.NORMAL)
        }
        canvas.drawText("${InstitutionInfo.LOCATION}  •  ${InstitutionInfo.TAGLINE}", w / 2f, 110f, subPaint)

        // Draw Seal Bitmap
        try {
            val sealBmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_institution_seal)
            if (sealBmp != null) {
                canvas.drawBitmap(sealBmp, null, Rect(68, 56, 146, 134), null)
            }
        } catch (_: Exception) {
        }

        val titleText = if (cert.certificateType == "COMPLETION") {
            "CERTIFICATE OF COMPLETION"
        } else {
            "CERTIFICATE OF ENROLLMENT & PARTICIPATION"
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A67C00")
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(displayFont, Typeface.BOLD)
        }
        canvas.drawText(titleText, w / 2f, 170f, titlePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D2B44")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bengaliFont, Typeface.NORMAL)
        }
        val leadText = if (cert.certificateType == "COMPLETION") {
            "This is to certify that"
        } else {
            "This is to certify that"
        }
        canvas.drawText(leadText, w / 2f, 212f, bodyPaint)

        val studentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1D3A")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bengaliFont, Typeface.BOLD)
        }
        canvas.drawText(cert.studentName, w / 2f, 260f, studentPaint)

        val idLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475A78")
            textSize = 13f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bengaliFont, Typeface.NORMAL)
        }
        canvas.drawText(
            "Student ID: ${cert.studentCode}   |   Class: ${cert.classLevel}   |   Session: ${cert.session}",
            w / 2f,
            286f,
            idLinePaint
        )

        val statement = if (cert.certificateType == "COMPLETION") {
            "has successfully completed the ${cert.courseTitle} offered by"
        } else {
            "is actively enrolled and participating in the ${cert.courseTitle} offered by"
        }
        canvas.drawText(statement, w / 2f, 326f, bodyPaint)
        canvas.drawText(
            "Jamtora Alor Dishari English Tuition under the guidance of ${cert.teacherName} (${cert.teacherQualification}).",
            w / 2f,
            352f,
            bodyPaint
        )

        if (cert.status == "REVOKED") {
            val revokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B3261E")
                textSize = 26f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("REVOKED — INVALID CERTIFICATE", w / 2f, 396f, revokePaint)
        }

        // Bottom Left: Certificate Metadata & Verification URL
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D2B44")
            textSize = 12f
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(bengaliFont, Typeface.NORMAL)
        }
        canvas.drawText("Certificate No: ${cert.certificateNumber}", 68f, 456f, metaPaint)
        canvas.drawText("Issue Date: ${cert.issuedDateText}", 68f, 476f, metaPaint)
        canvas.drawText("Status: ${cert.status}", 68f, 496f, metaPaint)
        canvas.drawText("Verify ID: ${cert.certificateNumber}", 68f, 516f, metaPaint)

        // Bottom Center: QR Code
        val qrPayload = "ALOR_DISHARI|CERT=${cert.certificateNumber}|STUDENT=${cert.studentCode}|STATUS=${cert.status}"
        val matrix = QrCodeGenerator.encode(qrPayload)
        val qrSize = 94f
        val qrLeft = (w - qrSize) / 2f
        val qrTop = 428f
        val qrCell = qrSize / matrix.size
        val qrBg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(qrLeft - 6f, qrTop - 6f, qrLeft + qrSize + 6f, qrTop + qrSize + 6f, qrBg)
        val qrFg = Paint().apply { color = Color.parseColor("#0B1D3A") }
        for (y in matrix.indices) {
            for (x in matrix[y].indices) {
                if (matrix[y][x]) {
                    canvas.drawRect(
                        qrLeft + x * qrCell,
                        qrTop + y * qrCell,
                        qrLeft + (x + 1) * qrCell,
                        qrTop + (y + 1) * qrCell,
                        qrFg
                    )
                }
            }
        }

        // Bottom Right: Teacher Signature
        val sigLinePaint = Paint().apply {
            color = Color.parseColor("#0B1D3A")
            strokeWidth = 1.5f
        }
        canvas.drawLine(580f, 492f, 774f, 492f, sigLinePaint)
        val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1D3A")
            textSize = 14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(displayFont, Typeface.BOLD)
        }
        canvas.drawText(cert.teacherName, 677f, 512f, sigPaint)
        val qualPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475A78")
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${cert.teacherQualification} • Educator & Founder", 677f, 528f, qualPaint)
    }
}
