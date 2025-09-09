package com.example.iwanttobelieve.ui.post

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.iwanttobelieve.ui.navigation.Destinations
import com.example.iwanttobelieve.utils.Result

@Composable
fun NewPostScreen(
    navController: NavController,
    viewModel: PostViewModel = viewModel()
) {
    var description by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val postState by viewModel.postState.collectAsState()
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    // Launcher para selecionar imagem da galeria
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    // Altura dinâmica baseada na presença de imagem
    val boxHeight = if (selectedImageUri != null) 0.8f else 0.6f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(boxHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.primary.copy(alpha = 0.3f),
                            colors.secondary.copy(alpha = 0.3f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "Nova Postagem",
                    style = MaterialTheme.typography.headlineMedium.copy(color = colors.onPrimary)
                )

                // Imagem selecionada (opcional) com botão de remover
                selectedImageUri?.let { uri ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(uri),
                            contentDescription = "Imagem selecionada",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { selectedImageUri = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remover imagem",
                                tint = Color.Red
                            )
                        }
                    }
                }

                // Botão de adicionar imagem só aparece se não tiver imagem
                if (selectedImageUri == null) {
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Adicionar Imagem")
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("O que você está pensando?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                // Botão de publicar some durante o carregamento
                if (postState !is Result.Loading) {
                    Button(
                        onClick = {
                            if (description.isNotBlank() || selectedImageUri != null) {
                                viewModel.createPost(description, selectedImageUri, context)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = description.isNotBlank() || selectedImageUri != null,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Publicar", color = colors.onPrimary)
                    }
                }

                // Loading durante a publicação
                when (val state = postState) {
                    is Result.Loading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(color = colors.onPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    is Result.Success -> {
                        LaunchedEffect(Unit) {
                            navController.navigate(Destinations.FEED) {
                                popUpTo(Destinations.FEED) { inclusive = true }
                            }
                        }
                    }
                    is Result.Error -> Text(
                        "Erro: ${state.exception.message}",
                        color = colors.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    else -> {}
                }
            }
        }
    }
}