package com.example.generator

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.GeneratedFile
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ProjectZipExporter {

    fun exportAndShareProject(
        context: Context,
        packageName: String,
        files: List<GeneratedFile>
    ): Result<File> {
        return runCatching {
            val safeName = FlutterProjectGenerator.sanitizePackageName(packageName)
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val zipFile = File(exportsDir, "${safeName}_flutter_template.zip")

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                files.forEach { generated ->
                    val entryPath = "$safeName/${generated.path}"
                    zos.putNextEntry(ZipEntry(entryPath))
                    zos.write(generated.content.toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                zipFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Flutter Template: $safeName")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "مشاركة أو حفظ مشروع Flutter (.zip)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            zipFile
        }
    }
}
