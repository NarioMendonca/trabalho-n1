@file:UseSerializers(LocalDateSerializer::class)

package dev.nario.manutencao.model

import dev.nario.manutencao.data.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

@Serializable
data class ManutencaoRealizada(
    val id: String,
    val tarefaId: String,
    val data: LocalDate,
    val quilometragem: Int? = null,
    val custo: Double,
    val prestador: String,
    val observacao: String = ""
)
