package dev.nario.manutencao.model

import kotlinx.serialization.Serializable

@Serializable
data class AcaoFavorito(
    val prestadorId: String,
    val favoritou: Boolean
)

@Serializable
data class DadosFavoritos(
    val ids: List<String> = emptyList(),
    val historico: List<AcaoFavorito> = emptyList()
)
