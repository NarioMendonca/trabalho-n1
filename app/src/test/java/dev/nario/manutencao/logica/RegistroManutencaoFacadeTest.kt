package dev.nario.manutencao.logica

import dev.nario.manutencao.data.ArmazenamentoJson
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.ManutencaoRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.Periodicidade
import dev.nario.manutencao.model.TarefaManutencao
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

class RegistroManutencaoFacadeTest {

    @get:Rule
    val pasta = TemporaryFolder()

    private lateinit var armazenamento: ArmazenamentoJson
    private lateinit var registro: RegistroManutencaoFacade

    private val carro = Carro("c", "ABC1D23", 50_000)
    private val tarefa = TarefaManutencao(
        id = "t",
        bemId = carro.id,
        descricao = "Troca de óleo",
        periodicidade = Periodicidade(meses = 6, quilometros = 10_000),
        dataUltimaRealizacao = LocalDate.of(2026, 1, 10),
        quilometragemUltimaRealizacao = 45_000
    )

    @Before
    fun preparar() {
        armazenamento = ArmazenamentoJson(pasta.root)
        BemRepositorio(armazenamento).salvar(carro)
        TarefaRepositorio(armazenamento).salvar(tarefa)
        registro = RegistroManutencaoFacade(armazenamento)
    }

    @Test
    fun `registrar grava a manutencao, recalcula o vencimento e atualiza o km do carro`() {
        val atualizada = registro.registrar(tarefa, LocalDate.of(2026, 6, 1), 52_000, 300.0, "Oficina", "")

        val manutencoes = ManutencaoRepositorio(armazenamento).listarPorTarefa("t")
        assertEquals(1, manutencoes.size)
        assertEquals(300.0, manutencoes[0].custo, 0.0)

        assertEquals(atualizada, TarefaRepositorio(armazenamento).buscar("t"))
        assertEquals(LocalDate.of(2026, 12, 1), atualizada.proximaData)
        assertEquals(62_000, atualizada.proximaQuilometragem)

        assertEquals(52_000, (BemRepositorio(armazenamento).buscar("c") as Carro).quilometragemAtual)
    }

    @Test
    fun `registro com km menor que o atual nao reduz o km do carro`() {
        registro.registrar(tarefa, LocalDate.of(2026, 3, 1), 48_000, 100.0, "Oficina", "")

        assertEquals(50_000, (BemRepositorio(armazenamento).buscar("c") as Carro).quilometragemAtual)
        assertEquals(48_000, TarefaRepositorio(armazenamento).buscar("t")!!.quilometragemUltimaRealizacao)
    }
}
