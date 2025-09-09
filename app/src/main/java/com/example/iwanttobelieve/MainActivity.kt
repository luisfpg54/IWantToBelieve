package com.example.iwanttobelieve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.iwanttobelieve.data.repository.AuthRepository
import com.example.iwanttobelieve.ui.navigation.AppNavGraph
import com.example.iwanttobelieve.ui.navigation.Destinations
import com.example.iwanttobelieve.ui.profile.ProfileViewModel
import com.example.iwanttobelieve.ui.theme.IWantToBelieveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IWantToBelieveTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authRepository = remember { AuthRepository() }
    val profileViewModel: ProfileViewModel = viewModel()
    var isUserLoggedIn by remember { mutableStateOf(authRepository.currentUser() != null) }

    // Observa mudanças no estado de autenticação
    LaunchedEffect(Unit) {
        authRepository.isUserLoggedIn().collect { loggedIn ->
            isUserLoggedIn = loggedIn
        }
    }

    // Observa se o logout foi completado
    LaunchedEffect(profileViewModel.logoutCompleted) {
        profileViewModel.logoutCompleted.collect { completed ->
            if (completed) {
                isUserLoggedIn = false // Força a volta para a tela de login
                profileViewModel.resetLogoutState()
            }
        }
    }

    if (isUserLoggedIn) {
        AppNavGraph(navController, Destinations.FEED)   // ✅ usa Destinations.FEED
    } else {
        AppNavGraph(navController, Destinations.LOGIN)  // ✅ usa Destinations.LOGIN
    }
}
