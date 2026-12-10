package dev.nario.manutencao.logica.lembretes

import dev.nario.manutencao.logica.Pendencia
import dev.nario.manutencao.logica.descricaoPrazo
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.model.nomeExibicao

data class Lembrete(
    val status: StatusTarefa,
    val titulo: String,
    val mensagem: String
) {
    fun textoCompleto(): String = "[${status.rotulo}] $titulo: $mensagem"
}

fun gerarLembretes(pendencias: List<Pendencia>): List<Lembrete> =
    pendencias
        .filter { it.status != StatusTarefa.EM_DIA }
        .map { pendencia ->
            Lembrete(
                status = pendencia.status,
                titulo = "${pendencia.tarefa.descricao} (${pendencia.bem.nomeExibicao})",
                mensagem = pendencia.descricaoPrazo()
            )
        }

fun enviarLembretes(lembretes: List<Lembrete>, canais: List<CanalLembrete>) {
    for (canal in canais) {
        canal.enviar(lembretes)
    }
}
