package com.example.iwanttobelieve.ui.feed

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.iwanttobelieve.data.model.Post
import com.example.iwanttobelieve.utils.Result
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FeedScreen(
    viewModel: FeedViewModel = viewModel()
) {
    val postsState by viewModel.posts.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val selectedImage by viewModel.selectedImage.collectAsState()
    val colors = MaterialTheme.colorScheme
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    // Dialog para imagem em tela cheia
    if (selectedImage != null) {
        Dialog(
            onDismissRequest = { viewModel.closeImage() }
        ) {
            Image(
                painter = rememberAsyncImagePainter(selectedImage),
                contentDescription = "Imagem em tela cheia",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(colors.primary, colors.secondary)
                            )
                        )
                        .clickable { viewModel.loadPosts() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "IWantToBelieve",
                        color = colors.onPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (postsState is Result.Loading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Carregando posts...")
                        }
                    }
                }
            }

            if (postsState is Result.Error) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Refresh, "Erro", tint = colors.error, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = errorMessage ?: "Erro ao carregar feed",
                            color = colors.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadPosts() }, colors = ButtonDefaults.buttonColors(containerColor = colors.primary)) {
                            Text("Tentar Novamente")
                        }
                    }
                }
            }

            if (postsState is Result.Success) {
                val posts = (postsState as Result.Success<List<Post>>).data

                if (posts.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Nenhum post encontrado", style = MaterialTheme.typography.bodyLarge, color = colors.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Seja o primeiro a compartilhar algo!", style = MaterialTheme.typography.bodyMedium, color = colors.onSurface.copy(alpha = 0.4f))
                        }
                    }
                } else {
                    items(posts) { post ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {

                                // Nome do usuário acima da imagem
                                Text(
                                    post.authorName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                // Exibir imagem se houver - layout mais suave
                                post.imageUrl?.let { url ->
                                    Image(
                                        painter = rememberAsyncImagePainter(url),
                                        contentDescription = "Imagem do post",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.openImage(url) },
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Text(post.description, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(post.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "", style = MaterialTheme.typography.bodySmall, color = colors.onSurface.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}