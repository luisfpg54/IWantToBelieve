package com.example.iwanttobelieve.data.remote

import com.example.iwanttobelieve.data.model.ImgbbResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ImgbbApi {

    @Multipart
    @POST("1/upload")
    fun uploadImage(
        @Query("key") apiKey: String,           // Sua API Key do Imgbb
        @Part image: MultipartBody.Part          // A imagem a ser enviada
    ): Call<ImgbbResponse>
}
