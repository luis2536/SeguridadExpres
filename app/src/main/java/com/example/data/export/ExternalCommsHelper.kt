package com.example.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

object ExternalCommsHelper {

    fun openWhatsApp(context: Context, phoneRaw: String?, message: String) {
        val cleanPhone = phoneRaw?.replace(Regex("[^0-9+]"), "")?.removePrefix("+") ?: ""
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = if (cleanPhone.isNotBlank()) {
            Uri.parse("https://wa.me/$cleanPhone?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Enviar alerta operativa").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    fun dialPhone(context: Context, phoneOrExtension: String) {
        val clean = phoneOrExtension.trim()
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun sendOperationalEmail(context: Context, subject: String, body: String, recipient: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$recipient")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openCameraStream(context: Context, streamUrl: String) {
        val uri = Uri.parse(streamUrl.trim())
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun createTempImageUri(context: Context, tag: String): Uri {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.cacheDir
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "fc_${tag}_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
