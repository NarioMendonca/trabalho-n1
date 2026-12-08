package dev.nario.manutencao.data

import dev.nario.manutencao.model.ManutencaoRealizada
import kotlinx.serialization.builtins.ListSerializer

class ManutencaoRepositorio(private val armazenamento: ArmazenamentoJson) {

    private val serializador = ListSerializer(ManutencaoRealizada.serializer())

    fun listar(): List<ManutencaoRealizada> = armazenamento.ler(ARQUIVO, serializador, emptyList())

    fun listarPorTarefa(tarefaId: String): List<ManutencaoRealizada> =
        listar().filter { it.tarefaId == tarefaId }.sortedByDescending { it.data }

    fun adicionar(manutencao: ManutencaoRealizada) {
        armazenamento.salvar(ARQUIVO, serializador, listar() + manutencao)
    }

    companion object {
        private const val ARQUIVO = "manutencoes.json"
    }
}
