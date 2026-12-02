package com.farmconnect.app.data.remote.cloudinary

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object CloudinaryUploader {

    const val CLOUD_NAME = "wq4e86gu"
    const val PRESET_NAME = "farmerupload"
    const val API_KEY = "935116647859741"
    const val API_SECRET = "0QdtzN-7zIZYpf2zJF7TGvSTsqc"

    private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"

    /**
     * Uploads a single image [imageUri] to Cloudinary.
     * Returns the HTTPS secure URL of the uploaded image upon success.
     */
    suspend fun uploadImage(
        context: Context,
        imageUri: Uri,
        folder: String = "farmconnect"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uriString = imageUri.toString()
            if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
                if (uriString.contains("cloudinary.com")) {
                    return@withContext Result.success(uriString)
                }
            }

            val timestamp = (System.currentTimeMillis() / 1000).toString()
            val boundary = "*****CloudinaryBoundary" + System.currentTimeMillis()
            val lineEnd = "\r\n"
            val twoHyphens = "--"

            val paramsToSign = mutableMapOf<String, String>()
            paramsToSign["timestamp"] = timestamp
            paramsToSign["upload_preset"] = PRESET_NAME
            if (folder.isNotBlank()) {
                paramsToSign["folder"] = folder
            }

            val signature = generateSignature(paramsToSign, API_SECRET)

            val url = URL(UPLOAD_URL)
            val conn = url.openConnection() as HttpURLConnection
            conn.doInput = true
            conn.doOutput = true
            conn.useCaches = false
            conn.requestMethod = "POST"
            conn.setRequestProperty("Connection", "Keep-Alive")
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            conn.connectTimeout = 30000
            conn.readTimeout = 30000

            val outputStream = DataOutputStream(conn.outputStream)

            fun addFormField(name: String, value: String) {
                outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"$lineEnd")
                outputStream.writeBytes("Content-Type: text/plain; charset=UTF-8$lineEnd")
                outputStream.writeBytes(lineEnd)
                outputStream.write(value.toByteArray(Charsets.UTF_8))
                outputStream.writeBytes(lineEnd)
            }

            addFormField("upload_preset", PRESET_NAME)
            addFormField("api_key", API_KEY)
            addFormField("timestamp", timestamp)
            addFormField("signature", signature)
            if (folder.isNotBlank()) {
                addFormField("folder", folder)
            }

            // Read image bytes
            val inputStream: InputStream? = if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
                URL(uriString).openStream()
            } else {
                context.contentResolver.openInputStream(imageUri)
            }

            if (inputStream == null) {
                return@withContext Result.failure(Exception("Unable to open stream for URI: $imageUri"))
            }

            val mimeType = context.contentResolver.getType(imageUri) ?: "image/jpeg"
            val filename = "crop_image_${System.currentTimeMillis()}.jpg"

            outputStream.writeBytes(twoHyphens + boundary + lineEnd)
            outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$filename\"$lineEnd")
            outputStream.writeBytes("Content-Type: $mimeType$lineEnd")
            outputStream.writeBytes(lineEnd)

            val buffer = ByteArray(4096)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }
            outputStream.writeBytes(lineEnd)
            inputStream.close()

            outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
            outputStream.flush()
            outputStream.close()

            val responseCode = conn.responseCode
            val responseStream = if (responseCode in 200..299) {
                conn.inputStream
            } else {
                conn.errorStream
            }

            val responseText = responseStream?.bufferedReader()?.use { it.readText() } ?: ""

            if (responseCode in 200..299) {
                val json = JSONObject(responseText)
                val secureUrl = json.optString("secure_url", json.optString("url", ""))
                if (secureUrl.isNotBlank()) {
                    Result.success(secureUrl)
                } else {
                    Result.failure(Exception("Cloudinary response missing URL: $responseText"))
                }
            } else {
                Result.failure(Exception("Cloudinary upload failed (HTTP $responseCode): $responseText"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Uploads multiple images [imageUris] to Cloudinary in sequence.
     */
    suspend fun uploadImages(
        context: Context,
        imageUris: List<Uri>,
        folder: String = "farmconnect"
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        val uploadedUrls = mutableListOf<String>()
        for (uri in imageUris) {
            val result = uploadImage(context, uri, folder)
            if (result.isSuccess) {
                uploadedUrls.add(result.getOrThrow())
            } else {
                return@withContext Result.failure(result.exceptionOrNull() ?: Exception("Failed to upload image $uri"))
            }
        }
        Result.success(uploadedUrls)
    }

    private fun generateSignature(params: Map<String, String>, apiSecret: String): String {
        val sortedString = params.toSortedMap().map { "${it.key}=${it.value}" }.joinToString("&")
        val stringToSign = sortedString + apiSecret
        val md = MessageDigest.getInstance("SHA-1")
        val digest = md.digest(stringToSign.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
