package dev.nario.manutencao.logica.lembretes

import dev.nario.manutencao.logica.montarPainel
import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Periodicidade
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.model.TarefaManutencao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime

class LembretesTest {

    @get:Rule
    val pasta = TemporaryFolder()

    private val hoje = LocalDate.of(2026, 12, 15)
    private val casa = BemGeral("g", "Caixa d'água", "Casa")

    private fun tarefaVencendoEm(id: String, dias: Long) =
        TarefaManutencao(id, casa.id, "Tarefa $id", Periodicidade(meses = 6), hoje.plusDays(dias).minusMonths(6))

    private val painel = montarPainel(
        listOf(tarefaVencendoEm("vencida", -3), tarefaVencendoEm("proxima", 10), tarefaVencendoEm("emDia", 90)),
        listOf(casa),
        hoje
    )

    private class CanalMemoria : CanalLembrete {
        override val nome = "Memória"
        val recebidos = mutableListOf<Lembrete>()
        override fun enviar(lembretes: List<Lembrete>) {
            recebidos += lembretes
        }
    }

    @Test
    fun `gera lembretes apenas de tarefas vencidas ou proximas`() {
        val lembretes = gerarLembretes(painel)
        assertEquals(listOf(StatusTarefa.VENCIDA, StatusTarefa.PROXIMA), lembretes.map { it.status })
    }

    @Test
    fun `envia os lembretes para todos os canais`() {
        val canal1 = CanalMemoria()
        val canal2 = CanalMemoria()
        enviarLembretes(gerarLembretes(painel), listOf(canal1, canal2))
        assertEquals(2, canal1.recebidos.size)
        assertEquals(2, canal2.recebidos.size)
    }

    @Test
    fun `canal de arquivo acrescenta os lembretes no arquivo`() {
        val arquivo = File(pasta.root, "lembretes.txt")
        val canal = CanalArquivoTexto(arquivo) { LocalDateTime.of(2026, 12, 15, 9, 30) }
        val lembretes = gerarLembretes(painel)

        canal.enviar(lembretes)
        canal.enviar(lembretes)

        val texto = arquivo.readText()
        assertEquals(2, Regex("=== Lembretes gerados em 15/12/2026 09:30 ===").findAll(texto).count())
        assertTrue(texto.contains("[VENCIDA] Tarefa vencida (Caixa d'água): Venceu há 3 dias"))
    }

    @Test
    fun `canal de console nao falha`() {
        CanalConsole().enviar(gerarLembretes(painel))
    }

    @Test
    fun `fabrica cria console e arquivo, e o arquivo fica onde o painel le`() {
        val fabrica = CanalLembreteFactory(pasta.root)
        val canais = fabrica.criarCanais()

        assertEquals(listOf(CanalConsole::class, CanalArquivoTexto::class), canais.map { it::class })

        canais.filterIsInstance<CanalArquivoTexto>().single().enviar(gerarLembretes(painel))
        assertEquals(File(pasta.root, "lembretes.txt"), fabrica.arquivoLembretes)
        assertTrue(fabrica.arquivoLembretes.readText().contains("Tarefa vencida"))
    }
}
