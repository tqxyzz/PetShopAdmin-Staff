package com.example.petshopadminstaff.data.remote

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class CloudinaryRepository {

    private val client = OkHttpClient()

    private val cloudName = "gigof2iq"
    private val uploadPreset = "avocado_products"

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri
    ): String = withContext(Dispatchers.IO) {

        // 1. Đọc ảnh từ điện thoại
        val imageBytes = context.contentResolver
            .openInputStream(imageUri)
            ?.use { it.readBytes() }
            ?: throw IOException("Không đọc được ảnh")

        // 2. Đóng gói ảnh
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "product.jpg",
                imageBytes.toRequestBody(
                    "image/jpeg".toMediaType()
                )
            )
            .addFormDataPart(
                "upload_preset",
                uploadPreset
            )
            .build()

        // 3. Gửi ảnh lên Cloudinary
        val request = Request.Builder()
            .url(
                "https://api.cloudinary.com/v1_1/" +
                    "$cloudName/image/upload"
            )
            .post(requestBody)
            .build()

        // 4. Nhận kết quả
        client.newCall(request).execute().use { response ->

            val result = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                throw IOException("Upload thất bại: $result")
            }

            // 5. Lấy URL ảnh
            JSONObject(result).getString("secure_url")
        }
    }
}
