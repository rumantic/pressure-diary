package ru.sitebill.pressurediary.export

import android.app.DownloadManager
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

object PdfActions {

    private fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun share(context: Context, file: File) {
        val uri = uriFor(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Поделиться отчётом"))
    }

    fun print(context: Context, file: File) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        printManager.print(
            "Дневник давления",
            PdfPrintAdapter(file, "Дневник давления"),
            PrintAttributes.Builder().build(),
        )
    }

    /**
     * Saves into the public Downloads collection and registers the file with DownloadManager
     * so the system shows the usual "download complete" notification and icon.
     * Returns the resulting content Uri, or null on failure.
     */
    fun saveToDownloads(context: Context, file: File, displayName: String): Uri? {
        val resolver = context.contentResolver
        val mimeType = "application/pdf"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        try {
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
                ?: run { resolver.delete(uri, null, null); return null }
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            return null
        }

        registerAsCompletedDownload(context, resolver, uri, displayName, mimeType, file.length())
        return uri
    }

    /** Best-effort: the file is already saved even if the DownloadManager registration fails. */
    private fun registerAsCompletedDownload(
        context: Context,
        resolver: ContentResolver,
        uri: Uri,
        displayName: String,
        mimeType: String,
        length: Long,
    ) {
        val path = queryDataPath(resolver, uri) ?: return
        try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.addCompletedDownload(displayName, displayName, true, mimeType, path, length, true)
        } catch (e: Exception) {
            // Ignore: notification is a nice-to-have, the saved file itself is what matters.
        }
    }

    private fun queryDataPath(resolver: ContentResolver, uri: Uri): String? {
        resolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
            if (index >= 0 && cursor.moveToFirst()) return cursor.getString(index)
        }
        return null
    }
}
