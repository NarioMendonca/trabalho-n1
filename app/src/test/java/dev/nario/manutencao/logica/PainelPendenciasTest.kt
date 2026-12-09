package dev.nario.manutencao.logica

import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.Periodicidade
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.model.TarefaManutencao
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PainelPendenciasTest {

    private val hoje = LocalDate.of(2026, 12, 15)
    private val carro = Carro("c", "ABC1D23", 60_000)
    private val caixa = BemGeral("g", "Caixa d'água", "Casa")

    private fun porTempo(id: String, dias: Long) =
        TarefaManutencao(id, caixa.id, "Limpeza $id", Periodicidade(meses = 6), hoje.plusDays(dias).minusMonths(6))

    private fun porKm(id: String, ultimaKm: Int, intervalo: Int = 10_000) =
        TarefaManutencao(id, carro.id, "Óleo $id", Periodicidade(quilometros = intervalo), hoje, ultimaKm)

    @Test
    fun `por tempo - vencida, proxima e em dia`() {
        assertEquals(StatusTarefa.VENCIDA, calcularPendencia(porTempo("a", -1), caixa, hoje).status)
        assertEquals(StatusTarefa.PROXIMA, calcularPendencia(porTempo("b", 0), caixa, hoje).status)
        assertEquals(StatusTarefa.PROXIMA, calcularPendencia(porTempo("c", 30), caixa, hoje).status)
        assertEquals(StatusTarefa.EM_DIA, calcularPendencia(porTempo("d", 31), caixa, hoje).status)
    }

    @Test
    fun `por km - vencida, proxima e em dia`() {
        assertEquals(StatusTarefa.VENCIDA, calcularPendencia(porKm("a", 49_000), carro, hoje).status)
        assertEquals(StatusTarefa.PROXIMA, calcularPendencia(porKm("b", 50_000), carro, hoje).status)
        assertEquals(StatusTarefa.PROXIMA, calcularPendencia(porKm("c", 50_500), carro, hoje).status)
        assertEquals(StatusTarefa.EM_DIA, calcularPendencia(porKm("d", 50_501), carro, hoje).status)
    }

    @Test
    fun `por ambos vale o que vencer primeiro`() {
        val tarefa = TarefaManutencao(
            "x", carro.id, "Revisão", Periodicidade(meses = 6, quilometros = 5_000),
            hoje.minusMonths(1), 54_000
        )
        val pendencia = calcularPendencia(tarefa, carro, hoje)
        assertEquals(StatusTarefa.VENCIDA, pendencia.status)
        assertEquals(-1_000, pendencia.kmRestantes)
    }

    @Test
    fun `painel ordena por urgencia`() {
        val tarefas = listOf(
            porTempo("emDia", 120),
            porTempo("proxima", 10),
            porTempo("vencidaRecente", -2),
            porTempo("vencidaAntiga", -60)
        )
        val painel = montarPainel(tarefas, listOf(caixa, carro), hoje)
        assertEquals(listOf("vencidaAntiga", "vencidaRecente", "proxima", "emDia"), painel.map { it.tarefa.id })
    }
}
