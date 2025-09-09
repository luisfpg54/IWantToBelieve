package com.example.iwanttobelieve.data.repository

import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.utils.Result
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class PostRepository @Inject constructor(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = firestore.collection("posts")

    // Cria um novo post COM ID SEMPRE PREENCHIDO
    suspend fun createPost(post: Post): Result<Post> {
        return try {
            // Gera um ID único para o post
            val postId = UUID.randomUUID().toString()

            // Cria o post com ID garantido
            val postWithId = post.copy(id = postId)

            // Salva no Firestore com o ID específico
            collection.document(postId).set(postWithId).await()

            Result.Success(postWithId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Busca todos os posts em ordem decrescente de data
    suspend fun getPosts(): Result<List<Post>> {
        return try {
            val snapshot = collection
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val posts = snapshot.documents.map { document ->
                // Garante que o ID seja sempre preenchido
                val postData = document.toObject(Post::class.java)
                if (postData != null) {
                    // Se já tiver ID, mantém; se não, usa o ID do documento
                    if (postData.id.isNullOrEmpty()) {
                        postData.copy(id = document.id)
                    } else {
                        postData
                    }
                } else {
                    // Se for null, cria um post com ID
                    Post(
                        id = document.id,
                        authorUid = "",
                        authorName = "",
                        description = "Post não encontrado",
                        timestamp = null
                    )
                }
            }

            Result.Success(posts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Deleta um post pelo ID
    suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            if (postId.isNotEmpty()) {
                collection.document(postId).delete().await()
                Result.Success(Unit)
            } else {
                Result.Error(Exception("ID do post inválido"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}