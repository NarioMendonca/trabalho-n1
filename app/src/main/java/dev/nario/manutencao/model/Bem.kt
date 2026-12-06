package dev.nario.manutencao.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class Bem {
    abstract val id: String
}

@Serializable
@SerialName("carro")
data class Carro(
    override val id: String,
    val placa: String,
    val quilometragemAtual: Int
) : Bem()

@Serializable
@SerialName("geral")
data class BemGeral(
    override val id: String,
    val nome: String,
    val local: String
) : Bem()

val Bem.nomeExibicao: String
    get() = when (this) {
        is Carro -> "Carro $placa"
        is BemGeral -> nome
    }
