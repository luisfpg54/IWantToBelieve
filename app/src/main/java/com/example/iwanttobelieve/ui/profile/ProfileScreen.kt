package com.example.iwanttobelieve.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.utils.Result
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsState()
    val postsState by viewModel.postsState.collectAsState()
    val colors = MaterialTheme.colorScheme
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) // formato da data atualizado

    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var postToDelete by remember { mutableStateOf<Post?>(null) }

    // Dialog de confirmação
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
                postToDelete = null
            },
            title = { Text("Confirmar exclusão") },
            text = { Text("Tem certeza que deseja deletar este post? Esta ação não pode ser desfeita.") },
            confirmButton = {
                Button(
                    onClick = {
                        postToDelete?.id?.let { postId -> viewModel.deletePost(postId) }
                        showDeleteConfirmation = false
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Sim, deletar") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteConfirmation = false
                        postToDelete = null
                    }
                ) { Text("Cancelar") }
            }
        )
    }

    when (userState) {
        is Result.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is Result.Success -> {
            val user = (userState as Result.Success).data
            if (user != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Gradiente do perfil + avatar + nome + email
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(colors.primary, colors.secondary)
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Avatar
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape)
                                        .background(colors.onPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Avatar",
                                        tint = colors.onPrimary,
                                        modifier = Modifier.size(60.dp)
                                    )
                                }

                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 22.sp,
                                        color = colors.onPrimary
                                    )
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.onPrimary.copy(alpha = 0.85f)
                                    )
                                )
                            }

                            // Botão Sair
                            OutlinedButton(
                                onClick = { viewModel.logout() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(16.dp)
                                    .height(36.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Text("Sair", fontSize = 14.sp)
                            }
                        }
                    }

                    // Título "Minhas Postagens" clicável
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.loadUserPosts() }
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Minhas Postagens",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }

                    // Lista de posts do usuário
                    when (postsState) {
                        is Result.Loading -> item {
                            Box(
                                Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator() }
                        }

                        is Result.Success -> {
                            val userPosts = (postsState as Result.Success<List<Post>>).data
                            items(userPosts) { post ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(post.authorName, style = MaterialTheme.typography.titleMedium)
                                            IconButton(
                                                onClick = {
                                                    postToDelete = post
                                                    showDeleteConfirmation = true
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Deletar post",
                                                    tint = Color.Red
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(8.dp))

                                        // Exibir imagem, se houver
                                        post.imageUrl?.let { url ->
                                            Image(
                                                painter = rememberAsyncImagePainter(url),
                                                contentDescription = "Imagem do post",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(200.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(Modifier.height(8.dp))
                                        }

                                        Text(post.description, style = MaterialTheme.typography.bodyLarge)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = post.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }

                        is Result.Error -> item {
                            Text(
                                "Erro ao carregar posts",
                                color = colors.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        null -> {} // cobre o caso de null
                        else -> {}
                    }
                }
            }
        }

        is Result.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Erro ao carregar perfil")
        }

        null -> {} // cobre o caso de null
        else -> {}
    }
}
