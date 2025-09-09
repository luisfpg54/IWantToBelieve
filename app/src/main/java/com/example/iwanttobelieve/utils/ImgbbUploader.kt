package com.example.iwanttobelieve.utils

import com.example.iwanttobelieve.data.model.ImgbbResponse
import com.example.iwanttobelieve.data.remote.ImgbbApi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

object ImgbbUploader {

    fun uploadImageToImgbb(file: File, apiKey: String, callback: (String?) -> Unit) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.imgbb.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ImgbbApi::class.java)

        val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), file)
        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

        service.uploadImage(apiKey, body).enqueue(object : Callback<ImgbbResponse> {
            override fun onResponse(call: Call<ImgbbResponse>, response: Response<ImgbbResponse>) {
                callback(response.body()?.data?.url)
            }

            override fun onFailure(call: Call<ImgbbResponse>, t: Throwable) {
                callback(null)
            }
        })
    }
}
