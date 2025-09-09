package com.example.iwanttobelieve.ui.post

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.data.repository.PostRepository
import com.example.iwanttobelieve.data.repository.UserRepository
import com.example.iwanttobelieve.utils.Result
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

class PostViewModel(
    private val postRepository: PostRepository = PostRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _postState = MutableStateFlow<Result<Post>?>(null)
    val postState: StateFlow<Result<Post>?> = _postState

    // SUA CHAVE IMGBBB AQUI (depois mova para local.properties)
    private val imgbbApiKey = "f224adffab45e239dea3867e8ee39aeb"

    fun createPost(description: String, imageUri: Uri? = null, context: Context) {
        viewModelScope.launch {
            _postState.value = Result.Loading
            try {
                val currentUser = auth.currentUser
                val uid = currentUser?.uid ?: throw Exception("Usuário não autenticado")

                val userResult = userRepository.getUser(uid)
                val name = if (userResult is Result.Success && userResult.data != null) {
                    userResult.data.name
                } else {
                    "Usuário"
                }

                var imageUrl: String? = null
                if (imageUri != null) {
                    imageUrl = uploadImageToImgbb(imageUri, context)
                }

                val post = Post(
                    authorUid = uid,
                    authorName = name,
                    description = description,
                    timestamp = Timestamp.now(),
                    imageUrl = imageUrl
                )

                val result = postRepository.createPost(post)
                _postState.value = result
            } catch (e: Exception) {
                _postState.value = Result.Error(e)
            }
        }
    }

    private suspend fun uploadImageToImgbb(imageUri: Uri, context: Context): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val bytes = inputStream?.readBytes() ?: return@withContext null
            inputStream.close()

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image",
                    "upload_${System.currentTimeMillis()}.jpg",
                    RequestBody.create("image/*".toMediaTypeOrNull(), bytes)
                )
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload?key=$imgbbApiKey")
                .post(requestBody)
                .build()

            val client = OkHttpClient()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                throw IOException("Erro no upload: ${response.code}")
            }

            val responseBody = response.body?.string() ?: throw IOException("Resposta vazia")
            val json = JSONObject(responseBody)

            if (json.has("data")) {
                return@withContext json.getJSONObject("data").getString("url")
            } else {
                throw IOException("Resposta inválida: $responseBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}