package br.edu.unoesc.eduagenda.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtils {

    fun uriToMultipart(context: Context, uri: Uri, fieldName: String = "file"): MultipartBody.Part? {
        return try {

            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val tempFile = File(context.cacheDir, "upload.pdf")

            val outputStream = FileOutputStream(tempFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            val requestBody = RequestBody.create("application/pdf".toMediaTypeOrNull(), tempFile)
            MultipartBody.Part.createFormData(fieldName, tempFile.name, requestBody)

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}