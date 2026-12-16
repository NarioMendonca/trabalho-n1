package dev.nario.manutencao.logica

import dev.nario.manutencao.data.ArmazenamentoJson
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.ManutencaoRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.ManutencaoRealizada
import dev.nario.manutencao.model.TarefaManutencao
import java.time.LocalDate
import java.util.UUID

// Facade: uma única entrada para registrar uma manutenção, escondendo os três repositórios
// e as regras envolvidas (recalcular o vencimento da tarefa e atualizar o km do carro).
class RegistroManutencaoFacade(armazenamento: ArmazenamentoJson) {

    private val tarefas = TarefaRepositorio(armazenamento)
    private val bens = BemRepositorio(armazenamento)
    private val manutencoes = ManutencaoRepositorio(armazenamento)

    fun buscarTarefa(tarefaId: String): TarefaManutencao? = tarefas.buscar(tarefaId)

    fun buscarBem(tarefa: TarefaManutencao): Bem? = bens.buscar(tarefa.bemId)

    fun registrar(
        tarefa: TarefaManutencao,
        data: LocalDate,
        quilometragem: Int?,
        custo: Double,
        prestador: String,
        observacao: String
    ): TarefaManutencao {
        manutencoes.adicionar(
            ManutencaoRealizada(
                id = UUID.randomUUID().toString(),
                tarefaId = tarefa.id,
                data = data,
                quilometragem = quilometragem,
                custo = custo,
                prestador = prestador,
                observacao = observacao
            )
        )

        val tarefaAtualizada = tarefa.comNovaRealizacao(data, quilometragem)
        tarefas.salvar(tarefaAtualizada)

        val carro = bens.buscar(tarefa.bemId) as? Carro
        if (carro != null && quilometragem != null && quilometragem > carro.quilometragemAtual) {
            bens.salvar(carro.copy(quilometragemAtual = quilometragem))
        }
        return tarefaAtualizada
    }
}
