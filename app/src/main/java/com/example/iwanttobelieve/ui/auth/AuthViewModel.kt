package com.example.iwanttobelieve.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iwanttobelieve.data.repository.AuthRepository
import com.example.iwanttobelieve.data.repository.UserRepository
import com.example.iwanttobelieve.data.model.User
import com.example.iwanttobelieve.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel que controla login, cadastro e estado de autenticação
class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    // Estado de autenticação (loading, sucesso ou erro)
    private val _authState = MutableStateFlow<Result<String>?>(null)
    val authState: StateFlow<Result<String>?> = _authState

    // Estados para erros visuais específicos
    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError

    // Login
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = Result.Loading
            _emailError.value = null
            _passwordError.value = null

            // Validações antes de tentar login
            if (email.isBlank()) {
                _emailError.value = "E-mail é obrigatório"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            if (password.isBlank()) {
                _passwordError.value = "Senha é obrigatória"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            _authState.value = authRepository.login(email, password)
        }
    }

    // Cadastro
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = Result.Loading
            _nameError.value = null
            _emailError.value = null
            _passwordError.value = null

            // Validações visuais
            if (name.isBlank()) {
                _nameError.value = "Nome é obrigatório"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            if (email.isBlank()) {
                _emailError.value = "E-mail é obrigatório"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _emailError.value = "E-mail inválido"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            if (password.isBlank()) {
                _passwordError.value = "Senha é obrigatória"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            if (password.length < 6) {
                _passwordError.value = "Senha deve ter pelo menos 6 caracteres"
                _authState.value = Result.Error(Exception("Campos inválidos"))
                return@launch
            }

            val result = authRepository.register(email, password)
            if (result is Result.Success) {
                val uid = result.data
                userRepository.createUser(User(uid, name, email))
            }
            _authState.value = result
        }
    }

    // Limpar erros
    fun clearErrors() {
        _nameError.value = null
        _emailError.value = null
        _passwordError.value = null
        _authState.value = null
    }

    // Logout
    fun logout() {
        authRepository.logout()
    }

    // Usuário logado
    fun currentUser() = authRepository.currentUser()
}