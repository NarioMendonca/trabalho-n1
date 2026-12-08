@file:UseSerializers(LocalDateSerializer::class)

package dev.nario.manutencao.model

import dev.nario.manutencao.data.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

@Serializable
data class Periodicidade(
    val meses: Int? = null,
    val quilometros: Int? = null
) {
    val porTempo: Boolean get() = meses != null
    val porQuilometragem: Boolean get() = quilometros != null
}

@Serializable
data class TarefaManutencao(
    val id: String,
    val bemId: String,
    val descricao: String,
    val periodicidade: Periodicidade,
    val dataUltimaRealizacao: LocalDate,
    val quilometragemUltimaRealizacao: Int? = null
) {
    val proximaData: LocalDate?
        get() = periodicidade.meses?.let { dataUltimaRealizacao.plusMonths(it.toLong()) }

    val proximaQuilometragem: Int?
        get() {
            val intervalo = periodicidade.quilometros ?: return null
            val base = quilometragemUltimaRealizacao ?: return null
            return base + intervalo
        }

    fun comNovaRealizacao(data: LocalDate, quilometragem: Int?): TarefaManutencao {
        // Usa a realização mais recente: registrar uma antiga não pode recuar o vencimento.
        val novaData = maxOf(dataUltimaRealizacao, data)
        val novaQuilometragem = when {
            quilometragem == null -> quilometragemUltimaRealizacao
            quilometragemUltimaRealizacao == null -> quilometragem
            else -> maxOf(quilometragemUltimaRealizacao, quilometragem)
        }
        return copy(dataUltimaRealizacao = novaData, quilometragemUltimaRealizacao = novaQuilometragem)
    }
}
