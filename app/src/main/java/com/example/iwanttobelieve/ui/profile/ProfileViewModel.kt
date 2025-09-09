package com.example.iwanttobelieve.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.data.model.User
import com.example.iwanttobelieve.data.repository.AuthRepository
import com.example.iwanttobelieve.data.repository.PostRepository
import com.example.iwanttobelieve.data.repository.UserRepository
import com.example.iwanttobelieve.utils.Result
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val postRepository: PostRepository = PostRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    // Estado do usuário
    private val _userState = MutableStateFlow<Result<User?>?>(null)
    val userState: StateFlow<Result<User?>?> = _userState

    // Estado dos posts do usuário
    private val _postsState = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val postsState: StateFlow<Result<List<Post>>> = _postsState

    // Estado para notificar logout completo (NOVO)
    private val _logoutCompleted = MutableStateFlow(false)
    val logoutCompleted: StateFlow<Boolean> = _logoutCompleted

    init {
        loadUserProfile()
        loadUserPosts()
    }

    // Carrega dados do usuário
    private fun loadUserProfile() {
        val currentUser = authRepository.currentUser()
        if (currentUser != null) {
            viewModelScope.launch {
                _userState.value = Result.Loading
                _userState.value = userRepository.getUser(currentUser.uid)
            }
        } else {
            _userState.value = Result.Error(Exception("Nenhum usuário logado"))
        }
    }

    // Carrega posts do usuário atual
    fun loadUserPosts() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            viewModelScope.launch {
                _postsState.value = Result.Loading
                try {
                    val allPostsResult = postRepository.getPosts()
                    if (allPostsResult is Result.Success) {
                        val userPosts = allPostsResult.data.filter { it.authorUid == currentUser.uid }
                        _postsState.value = Result.Success(userPosts)
                    } else if (allPostsResult is Result.Error) {
                        _postsState.value = Result.Error(allPostsResult.exception)
                    }
                } catch (e: Exception) {
                    _postsState.value = Result.Error(e)
                }
            }
        } else {
            _postsState.value = Result.Error(Exception("Nenhum usuário logado"))
        }
    }

    // Função para criar post e recarregar automaticamente
    fun createPost(description: String) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    // Pega o nome do usuário
                    val userResult = userRepository.getUser(currentUser.uid)
                    val name = if (userResult is Result.Success && userResult.data != null) {
                        userResult.data.name
                    } else "Usuário"

                    val post = Post(
                        authorUid = currentUser.uid,
                        authorName = name,
                        description = description,
                        timestamp = com.google.firebase.Timestamp.now()
                    )

                    val result = postRepository.createPost(post)
                    if (result is Result.Success) {
                        loadUserPosts() // Atualiza os posts do usuário
                    }
                }
            } catch (e: Exception) {
                // Trate erro caso queira
            }
        }
    }

    // Função para deletar post
    fun deletePost(postId: String) {
        viewModelScope.launch {
            try {
                if (postId.isBlank()) {
                    return@launch
                }

                val result = postRepository.deletePost(postId)
                if (result is Result.Success) {
                    loadUserPosts() // Recarrega os posts após deletar
                }
            } catch (e: Exception) {
                // Trate erro caso queira
            }
        }
    }

    // Logout (MODIFICADO)
    fun logout() {
        authRepository.logout()
        _logoutCompleted.value = true
    }

    // Resetar estado de logout (NOVO)
    fun resetLogoutState() {
        _logoutCompleted.value = false
    }
}