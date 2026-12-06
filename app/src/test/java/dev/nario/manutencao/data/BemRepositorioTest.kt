package dev.nario.manutencao.data

import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Carro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BemRepositorioTest {

    @get:Rule
    val pasta = TemporaryFolder()

    @Test
    fun `salva e le carros e outros bens no JSON`() {
        val repositorio = BemRepositorio(ArmazenamentoJson(pasta.root))
        repositorio.salvar(Carro("1", "ABC1D23", 50_000))
        repositorio.salvar(BemGeral("2", "Caixa d'água", "Casa"))

        val bens = BemRepositorio(ArmazenamentoJson(pasta.root)).listar()

        assertEquals(2, bens.size)
        assertTrue(bens[0] is Carro)
        assertEquals(BemGeral("2", "Caixa d'água", "Casa"), bens[1])
    }

    @Test
    fun `salvar com mesmo id substitui o bem`() {
        val repositorio = BemRepositorio(ArmazenamentoJson(pasta.root))
        repositorio.salvar(Carro("1", "ABC1D23", 50_000))
        repositorio.salvar(Carro("1", "ABC1D23", 51_000))

        assertEquals(51_000, (repositorio.buscar("1") as Carro).quilometragemAtual)
        assertEquals(1, repositorio.listar().size)
    }
}
