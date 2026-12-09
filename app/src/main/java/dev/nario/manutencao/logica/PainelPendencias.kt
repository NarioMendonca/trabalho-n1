package dev.nario.manutencao.logica

import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.model.TarefaManutencao
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class Pendencia(
    val tarefa: TarefaManutencao,
    val bem: Bem,
    val status: StatusTarefa,
    val diasRestantes: Long?,
    val kmRestantes: Int?
)

const val DIAS_PARA_ALERTA = 30
const val KM_PARA_ALERTA = 500

fun calcularPendencia(tarefa: TarefaManutencao, bem: Bem, hoje: LocalDate): Pendencia {
    val dias = tarefa.proximaData?.let { ChronoUnit.DAYS.between(hoje, it) }
    val kmAtual = (bem as? Carro)?.quilometragemAtual
    val proximaKm = tarefa.proximaQuilometragem
    val km = if (proximaKm != null && kmAtual != null) proximaKm - kmAtual else null

    val status = when {
        (dias != null && dias < 0) || (km != null && km < 0) -> StatusTarefa.VENCIDA
        (dias != null && dias <= DIAS_PARA_ALERTA) || (km != null && km <= KM_PARA_ALERTA) -> StatusTarefa.PROXIMA
        else -> StatusTarefa.EM_DIA
    }
    return Pendencia(tarefa, bem, status, dias, km)
}

fun montarPainel(tarefas: List<TarefaManutencao>, bens: List<Bem>, hoje: LocalDate): List<Pendencia> {
    val bensPorId = bens.associateBy { it.id }
    return tarefas
        .mapNotNull { tarefa -> bensPorId[tarefa.bemId]?.let { calcularPendencia(tarefa, it, hoje) } }
        .sortedWith(
            compareBy<Pendencia> { it.status.ordinal }
                .thenBy { it.diasRestantes ?: Long.MAX_VALUE }
                .thenBy { it.kmRestantes ?: Int.MAX_VALUE }
        )
}

fun Pendencia.descricaoPrazo(): String {
    val partes = mutableListOf<String>()
    diasRestantes?.let { dias ->
        val data = tarefa.proximaData!!.format(FORMATO_DATA)
        partes += when {
            dias < 0 -> "Venceu há ${-dias} ${if (dias == -1L) "dia" else "dias"} ($data)"
            dias == 0L -> "Vence hoje ($data)"
            else -> "Vence em $dias ${if (dias == 1L) "dia" else "dias"} ($data)"
        }
    }
    kmRestantes?.let { km ->
        val limite = formatarNumero(tarefa.proximaQuilometragem!!)
        partes += if (km < 0) {
            "Passou ${formatarNumero(-km)} km do limite ($limite km)"
        } else {
            "Faltam ${formatarNumero(km)} km ($limite km)"
        }
    }
    return partes.joinToString(" • ")
}

private val FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun formatarNumero(valor: Int): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(valor)
