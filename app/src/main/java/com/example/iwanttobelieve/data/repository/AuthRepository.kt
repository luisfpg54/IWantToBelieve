package com.example.iwanttobelieve.data.repository

import com.example.iwanttobelieve.utils.Result
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Cadastro com email e senha
    suspend fun register(email: String, password: String): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            Result.Success(result.user?.uid ?: "")
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Login com email e senha
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.Success(result.user?.uid ?: "")
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Logout
    fun logout() {
        auth.signOut()
    }

    // Usuário logado atualmente
    fun currentUser() = auth.currentUser

    // Fluxo do estado de autenticação (NOVO)
    fun isUserLoggedIn(): Flow<Boolean> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser != null)
        }

        auth.addAuthStateListener(authStateListener)

        // Envia o estado inicial
        trySend(auth.currentUser != null)

        awaitClose {
            auth.removeAuthStateListener(authStateListener)
        }
    }
}