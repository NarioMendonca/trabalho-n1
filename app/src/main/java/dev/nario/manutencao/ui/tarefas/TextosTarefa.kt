package dev.nario.manutencao.ui.tarefas

import dev.nario.manutencao.model.Periodicidade
import dev.nario.manutencao.model.TarefaManutencao
import dev.nario.manutencao.ui.formatarKm
import dev.nario.manutencao.ui.formatar

fun descreverPeriodicidade(periodicidade: Periodicidade): String {
    val meses = periodicidade.meses
    val km = periodicidade.quilometros
    return when {
        meses != null && km != null ->
            "A cada ${textoMeses(meses)} ou ${formatarKm(km)} (o que vencer primeiro)"
        meses != null -> "A cada ${textoMeses(meses)}"
        km != null -> "A cada ${formatarKm(km)}"
        else -> "Sem periodicidade"
    }
}

fun descreverProximoVencimento(tarefa: TarefaManutencao): String {
    val partes = listOfNotNull(
        tarefa.proximaData?.formatar(),
        tarefa.proximaQuilometragem?.let { formatarKm(it) }
    )
    return "Próximo vencimento: " + partes.joinToString(" ou ")
}

private fun textoMeses(meses: Int): String = if (meses == 1) "1 mês" else "$meses meses"
