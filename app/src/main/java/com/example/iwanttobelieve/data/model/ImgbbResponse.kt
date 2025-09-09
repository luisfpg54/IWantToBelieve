package com.example.iwanttobelieve.data.model

// Model para receber a resposta da API do Imgbb
data class ImgbbResponse(
    val data: Data
) {
    data class Data(
        val url: String,          // URL principal da imagem
        val display_url: String   // URL para exibição
    )
}