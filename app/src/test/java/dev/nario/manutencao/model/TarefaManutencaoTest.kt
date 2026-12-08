package dev.nario.manutencao.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TarefaManutencaoTest {

    private val base = LocalDate.of(2026, 1, 31)

    @Test
    fun `regra por tempo calcula a proxima data`() {
        val tarefa = TarefaManutencao("t", "b", "Limpeza", Periodicidade(meses = 6), base)
        assertEquals(LocalDate.of(2026, 7, 31), tarefa.proximaData)
        assertNull(tarefa.proximaQuilometragem)
    }

    @Test
    fun `regra por km calcula a proxima quilometragem`() {
        val tarefa = TarefaManutencao("t", "b", "Óleo", Periodicidade(quilometros = 10_000), base, 42_000)
        assertNull(tarefa.proximaData)
        assertEquals(52_000, tarefa.proximaQuilometragem)
    }

    @Test
    fun `regra por ambos calcula data e quilometragem`() {
        val tarefa = TarefaManutencao(
            "t", "b", "Revisão", Periodicidade(meses = 12, quilometros = 10_000), base, 42_000
        )
        assertEquals(LocalDate.of(2027, 1, 31), tarefa.proximaData)
        assertEquals(52_000, tarefa.proximaQuilometragem)
    }

    @Test
    fun `nova realizacao recalcula o proximo vencimento`() {
        val tarefa = TarefaManutencao(
            "t", "b", "Revisão", Periodicidade(meses = 6, quilometros = 10_000), base, 42_000
        )
        val atualizada = tarefa.comNovaRealizacao(LocalDate.of(2026, 5, 10), 50_500)

        assertEquals(LocalDate.of(2026, 11, 10), atualizada.proximaData)
        assertEquals(60_500, atualizada.proximaQuilometragem)
    }

    @Test
    fun `realizacao antiga nao faz o vencimento voltar`() {
        val tarefa = TarefaManutencao("t", "b", "Óleo", Periodicidade(meses = 6), base)
        val atualizada = tarefa.comNovaRealizacao(LocalDate.of(2025, 6, 1), null)

        assertEquals(base, atualizada.dataUltimaRealizacao)
    }
}
