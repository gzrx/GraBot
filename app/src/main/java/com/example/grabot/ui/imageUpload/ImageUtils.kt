package com.example.grabot.ui.imageUpload

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

suspend fun getPartFromUri(uri: Uri, context: Context): MultipartBody.Part {
    val contentResolver = context.contentResolver
    val inputStream = contentResolver.openInputStream(uri)

    val tempFile = withContext(Dispatchers.IO) {
        val fileExtension = context.contentResolver.getType(uri)?.let {
            MimeTypeMap.getSingleton().getExtensionFromMimeType(it)
        } ?: "tmp"
        File.createTempFile("upload_temp", ".$fileExtension", context.cacheDir)

    }.apply {
        inputStream?.let { inputStream ->
            outputStream().use { fileOut ->
                inputStream.copyTo(fileOut)
            }
        }
    }

    val requestBody = tempFile.asRequestBody("multipart/form-data".toMediaTypeOrNull())

    return MultipartBody.Part.createFormData("file", tempFile.name, requestBody)
}