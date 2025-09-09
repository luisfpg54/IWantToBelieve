package com.example.iwanttobelieve.utils

// Classe selada para representar o resultado de operações (sucesso ou erro)
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()  // Caso de sucesso
    data class Error(val exception: Exception) : Result<Nothing>() // Caso de erro
    object Loading : Result<Nothing>()                    // Estado de carregamento
}
