package com.example.iwanttobelieve.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.data.repository.PostRepository
import com.example.iwanttobelieve.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FeedViewModel(
    private val postRepository: PostRepository = PostRepository()
) : ViewModel() {

    private val _posts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val posts: StateFlow<Result<List<Post>>> = _posts

    // Estado para mensagens de erro específicas
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Estado para imagem selecionada
    private val _selectedImage = MutableStateFlow<String?>(null)
    val selectedImage: StateFlow<String?> = _selectedImage

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _posts.value = Result.Loading
            _errorMessage.value = null

            try {
                val result = postRepository.getPosts()
                _posts.value = result

                // Tratamento específico de erros
                if (result is Result.Error) {
                    _errorMessage.value = when (result.exception.message) {
                        "Network error" -> "Erro de conexão. Verifique sua internet."
                        "Failed to get documents" -> "Falha ao carregar posts."
                        else -> "Erro ao carregar feed: ${result.exception.message}"
                    }
                }
            } catch (e: Exception) {
                _posts.value = Result.Error(e)
                _errorMessage.value = "Erro inesperado: ${e.message}"
            }
        }
    }

    // Abrir imagem em tela cheia
    fun openImage(url: String) {
        _selectedImage.value = url
    }

    // Fechar imagem
    fun closeImage() {
        _selectedImage.value = null
    }
}