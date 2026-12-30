package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.data.local.AuditLogEntity
import com.example.data.local.DispatchRecordEntity
import com.example.data.local.FleetTruckEntity
import com.example.data.local.MaterialExitEntity
import com.example.data.local.SupplyReceiptEntity
import com.example.data.security.KeystoreCryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GeneratedReportResult(
    val file: File,
    val uri: Uri,
    val sha256: String
)

object ReportExporter {

    suspend fun generateCorporatePdf(
        context: Context,
        operatorName: String,
        roleLabel: String,
        fleet: List<FleetTruckEntity>,
        dispatches: List<DispatchRecordEntity>,
        materialExits: List<MaterialExitEntity>,
        receipts: List<SupplyReceiptEntity>,
        auditLogs: List<AuditLogEntity>
    ): GeneratedReportResult = withContext(Dispatchers.IO) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 44f

        val headerBgPaint = Paint().apply { color = Color.rgb(10, 18, 32) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(0, 229, 255)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 50f) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 42f
            }
        }

        // Corporate Banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 92f, headerBgPaint)
        canvas.drawText("EMBUTIDOS FRÍO CARNES, C.A. — RIF J-30788196-8", 28f, 34f, titlePaint)
        canvas.drawText("REPORTE OFICIAL DE SEGURIDAD FÍSICA, CONTROL DE PÉRDIDAS Y GARITA", 28f, 52f, subtitlePaint)
        val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        canvas.drawText("Zona Industrial Santa Cruz, Aragua | Emisión: $nowStr", 28f, 70f, subtitlePaint.apply { color = Color.rgb(226, 232, 240); textSize = 8.5f })
        y = 114f

        canvas.drawText("OPERADOR EMISOR: $operatorName ($roleLabel)", 28f, y, sectionPaint)
        y += 18f
        canvas.drawLine(28f, y, pageWidth - 28f, y, linePaint)
        y += 16f

        // 1. Fleet Summary
        val enPlanta = fleet.count { it.status == "EN_PLANTA" }
        val fuera = fleet.count { it.status == "PERNOCTA_FUERA" }
        val taller = fleet.count { it.status == "EN_TALLER" }
        canvas.drawText("1. CONTROL DE FLOTA (${fleet.size} UNIDADES)", 28f, y, sectionPaint)
        y += 14f
        canvas.drawText("En Planta: $enPlanta | Pernoctan Fuera: $fuera | En Taller: $taller", 28f, y, bodyPaint)
        y += 14f
        fleet.forEach { truck ->
            ensureSpace(14f)
            canvas.drawText("- [${truck.unitCode}] ${truck.plate} (${truck.brand}) -> ${truck.status} | Chofer: ${truck.driverName}", 32f, y, bodyPaint)
            y += 12f
        }
        y += 10f

        // 2. Dispatches
        ensureSpace(32f)
        canvas.drawText("2. DESPACHOS Y TRANSPORTE (GARITA / OMEGA 2 & 3) [${dispatches.size}]", 28f, y, sectionPaint)
        y += 14f
        dispatches.take(15).forEach { d ->
            ensureSpace(26f)
            canvas.drawText(
                "- ${d.dateStr} ${d.timeStr} | ${d.plate} | Chofer: ${d.driverName} (${d.driverCedula}) | SADA: ${d.guiaSada}",
                32f,
                y,
                bodyPaint
            )
            y += 11f
            canvas.drawText(
                "  Cestas: ${d.basketCount} (${d.guiaCesta}) | ${d.weightKg}kg | Precinto: ${d.sealNumber} | Estado: ${d.validationState}",
                32f,
                y,
                bodyPaint
            )
            y += 13f
        }
        y += 10f

        // 3. Material Exits
        ensureSpace(32f)
        canvas.drawText("3. SALIDAS DE MATERIALES, GARANTÍAS Y PCP [${materialExits.size}]", 28f, y, sectionPaint)
        y += 14f
        materialExits.take(10).forEach { m ->
            ensureSpace(16f)
            canvas.drawText("- [${m.exitType}] ${m.serialDescription} | Prov: ${m.providerOrTech} | Estado: ${m.validationState}", 32f, y, bodyPaint)
            y += 12f
        }
        y += 10f

        // 4. Supply Receipts
        ensureSpace(32f)
        canvas.drawText("4. RECEPCIÓN DE INSUMOS Y MATERIA PRIMA [${receipts.size}]", 28f, y, sectionPaint)
        y += 14f
        receipts.take(10).forEach { r ->
            ensureSpace(16f)
            canvas.drawText("- Fact: ${r.invoiceNumber} | RIF: ${r.providerRif} | Alm: ${r.warehouseCode} | ${r.quantity} ${r.unit} | ${r.reconciliationStatus}", 32f, y, bodyPaint)
            y += 12f
        }
        y += 10f

        // 5. Audit & Signature Block
        ensureSpace(70f)
        canvas.drawLine(28f, y, pageWidth - 28f, y, linePaint)
        y += 16f
        canvas.drawText("5. VALIDACIÓN DUAL OBLIGATORIA Y SELLO DE AUDITORÍA", 28f, y, sectionPaint)
        y += 16f
        canvas.drawText("LINCE 1 (Juana Rabanales): ___________________   LINCE 2: ___________________", 28f, y, bodyPaint)
        y += 16f
        val digest = KeystoreCryptoManager.sha256("${nowStr}|${fleet.size}|${dispatches.size}|${auditLogs.firstOrNull()?.entryHash.orEmpty()}")
        canvas.drawText("SHA-256 INTEGRIDAD: $digest", 28f, y, bodyPaint)

        pdf.finishPage(page)

        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        if (!docsDir.exists()) docsDir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val outFile = File(docsDir, "FrioCarnes_Reporte_$stamp.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        GeneratedReportResult(outFile, uri, digest)
    }

    suspend fun generateCsvReport(
        context: Context,
        dispatches: List<DispatchRecordEntity>,
        auditLogs: List<AuditLogEntity>
    ): GeneratedReportResult = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("EMBUTIDOS FRIO CARNES C.A.,RIF J-30788196-8,EXPORTACION OPERATIVA")
        sb.appendLine("TIPO,FECHA_HORA,ACTOR_O_CHOFER,PLACA_O_MODULO,GUIA_SADA_O_ACCION,CESTAS_PESO,PRECINTO,ESTADO_VALIDACION,HASH_SHA256")
        dispatches.forEach { d ->
            sb.appendLine(
                "DESPACHO,\"${d.dateStr} ${d.timeStr}\",\"${d.driverName.replace("\"", "'")}\",\"${d.plate}\",\"${d.guiaSada}\",\"${d.basketCount} / ${d.weightKg}kg\",\"${d.sealNumber}\",\"${d.validationState}\",\"${d.recordHash}\""
            )
        }
        auditLogs.take(50).forEach { a ->
            val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(a.timestamp))
            sb.appendLine(
                "AUDITORIA,\"$fmt\",\"${a.actorName.replace("\"", "'")}\",\"${a.moduleName}\",\"${a.action.replace("\"", "'")}\",\"-\",\"-\",\"${a.syncStatus}\",\"${a.entryHash}\""
            )
        }
        val content = sb.toString()
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        if (!docsDir.exists()) docsDir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val outFile = File(docsDir, "FrioCarnes_Data_$stamp.csv")
        outFile.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        GeneratedReportResult(outFile, uri, KeystoreCryptoManager.sha256(content))
    }

    fun shareFile(context: Context, uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte Operativo - Embutidos Frío Carnes, C.A. (RIF J-30788196-8)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
