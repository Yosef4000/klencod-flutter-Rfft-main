package com.example.data.files

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class StoredFileResult(
    val path: String,
    val sizeBytes: Long
)

class AppFileManager(private val context: Context) {
    private val pdfDir: File
        get() = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }

    private val imageDir: File
        get() = File(context.filesDir, "subject_images").apply { if (!exists()) mkdirs() }

    suspend fun copyPdfToInternalStorage(uri: Uri): Result<StoredFileResult> = withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = pdfDir.canonicalFile
            val destFile = File(targetDir, "${UUID.randomUUID()}.pdf").canonicalFile
            require(destFile.path.startsWith(targetDir.path + File.separator)) {
                "مسار غير صالح لحفظ الملف"
            }

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: error("تعذر قراءة ملف PDF المحدد")
            inputStream.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (destFile.length() == 0L) {
                destFile.delete()
                error("الملف المحدد فارغ أو غير صالح")
            }

            StoredFileResult(path = destFile.absolutePath, sizeBytes = destFile.length())
        }
    }

    suspend fun copyImageToInternalStorage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = imageDir.canonicalFile
            val destFile = File(targetDir, "${UUID.randomUUID()}.jpg").canonicalFile
            require(destFile.path.startsWith(targetDir.path + File.separator)) {
                "مسار غير صالح لحفظ الصورة"
            }

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: error("تعذر قراءة الصورة المحددة")
            inputStream.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        }
    }

    suspend fun exportPdfToUri(internalPath: String, destinationUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceFile = resolveConfinedFile(internalPath)
                ?: error("الملف غير موجود على الجهاز")
            val outputStream = context.contentResolver.openOutputStream(destinationUri)
                ?: error("تعذر الحفظ إلى الوجهة المحددة")
            sourceFile.inputStream().use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            Unit
        }
    }

    fun resolveConfinedFile(path: String): File? {
        if (path.isBlank()) return null
        return runCatching {
            val candidate = File(path).canonicalFile
            val filesRoot = context.filesDir.canonicalFile
            if (candidate.path.startsWith(filesRoot.path + File.separator) && candidate.exists()) {
                candidate
            } else {
                null
            }
        }.getOrNull()
    }

    fun deleteInternalFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            resolveConfinedFile(path)?.delete()
        }
    }
}
