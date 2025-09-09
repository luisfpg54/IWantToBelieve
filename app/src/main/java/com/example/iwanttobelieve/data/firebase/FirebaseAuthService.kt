package com.example.iwanttobelieve.data.firebase

import com.google.firebase.auth.FirebaseAuth

// Serviço para lidar com autenticação no Firebase
class FirebaseAuthService(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance() // Instância do FirebaseAuth
) {
    fun getCurrentUser() = auth.currentUser       // Retorna usuário logado (ou null)
    fun signOut() = auth.signOut()               // Faz logout
}
