package dev.nario.manutencao.data

import dev.nario.manutencao.model.TarefaManutencao
import kotlinx.serialization.builtins.ListSerializer

class TarefaRepositorio(private val armazenamento: ArmazenamentoJson) {

    private val serializador = ListSerializer(TarefaManutencao.serializer())

    fun listar(): List<TarefaManutencao> = armazenamento.ler(ARQUIVO, serializador, emptyList())

    fun listarPorBem(bemId: String): List<TarefaManutencao> = listar().filter { it.bemId == bemId }

    fun buscar(id: String): TarefaManutencao? = listar().find { it.id == id }

    fun salvar(tarefa: TarefaManutencao) {
        val tarefas = listar().toMutableList()
        val indice = tarefas.indexOfFirst { it.id == tarefa.id }
        if (indice >= 0) tarefas[indice] = tarefa else tarefas.add(tarefa)
        armazenamento.salvar(ARQUIVO, serializador, tarefas)
    }

    companion object {
        private const val ARQUIVO = "tarefas.json"
    }
}
