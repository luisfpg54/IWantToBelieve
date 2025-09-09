package com.example.iwanttobelieve.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.iwanttobelieve.ui.navigation.Destinations
import com.example.iwanttobelieve.utils.Result

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val authState by viewModel.authState.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val colors = MaterialTheme.colorScheme

    // 🔹 Fundo em degradê
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.primary.copy(alpha = 0.9f),
                        colors.secondary.copy(alpha = 0.8f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(12.dp, RoundedCornerShape(16.dp))
                .background(colors.surface, RoundedCornerShape(16.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 🔹 Nome do app em degradê
                Text(
                    text = "IWantToBelieve",
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(colors.primary, colors.secondary)
                        ),
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                )

                // 🔹 Campo e-mail COM ERRO VISUAL
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.clearErrors() // Limpa erro ao digitar
                        },
                        label = { Text("E-mail") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "E-mail") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = emailError != null,
                        colors = TextFieldDefaults.colors(
                            errorIndicatorColor = Color.Red,
                            errorLabelColor = Color.Red,
                            errorLeadingIconColor = Color.Red
                        )
                    )
                    if (emailError != null) {
                        Text(
                            text = emailError!!,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                }

                // 🔹 Campo senha COM ERRO VISUAL
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearErrors() // Limpa erro ao digitar
                        },
                        label = { Text("Senha") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Senha") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(image, contentDescription = if (passwordVisible) "Esconder senha" else "Mostrar senha")
                            }
                        },
                        isError = passwordError != null,
                        colors = TextFieldDefaults.colors(
                            errorIndicatorColor = Color.Red,
                            errorLabelColor = Color.Red,
                            errorLeadingIconColor = Color.Red,
                            errorTrailingIconColor = Color.Red
                        )
                    )
                    if (passwordError != null) {
                        Text(
                            text = passwordError!!,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                }

                // 🔹 Botão entrar
                Button(
                    onClick = { viewModel.login(email, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("ENTRAR")
                }

                // 🔹 Criar conta
                TextButton(onClick = {
                    viewModel.clearErrors()
                    navController.navigate(Destinations.REGISTER)
                }) {
                    Text(
                        "Criar conta",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.primary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // 🔹 Estado de autenticação
                when (authState) {
                    is Result.Loading -> CircularProgressIndicator()
                    is Result.Success -> {
                        LaunchedEffect(Unit) {
                            navController.navigate(Destinations.FEED) {
                                popUpTo(Destinations.LOGIN) { inclusive = true }
                            }
                        }
                    }
                    is Result.Error -> {
                        val errorMessage = when ((authState as Result.Error).exception.message) {
                            "The email address is badly formatted." -> "E-mail inválido"
                            "There is no user record corresponding to this identifier." -> "Usuário não encontrado"
                            "The password is invalid or the user does not have a password." -> "Senha incorreta"
                            "A network error (such as timeout, interrupted connection or unreachable host) has occurred." -> "Erro de conexão"
                            else -> "Erro ao fazer login"
                        }
                        Text(
                            text = errorMessage,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}