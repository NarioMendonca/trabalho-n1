package dev.nario.manutencao.model

import kotlinx.serialization.Serializable

@Serializable
enum class CategoriaPrestador(val rotulo: String) {
    MECANICO("Mecânico"),
    ENCANADOR("Encanador"),
    ELETRICISTA("Eletricista"),
    DIARISTA("Diarista"),
    DEDETIZADOR("Dedetizador"),
    OUTRO("Outro")
}

@Serializable
data class Prestador(
    val id: String,
    val nome: String,
    val categoria: CategoriaPrestador,
    val telefone: String,
    val latitude: Double,
    val longitude: Double,
    val notaMedia: Double
)
