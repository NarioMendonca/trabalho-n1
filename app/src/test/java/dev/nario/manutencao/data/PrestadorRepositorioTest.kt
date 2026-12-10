package dev.nario.manutencao.data

import dev.nario.manutencao.model.CategoriaPrestador
import dev.nario.manutencao.model.Prestador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PrestadorRepositorioTest {

    @get:Rule
    val pastaTemporaria = TemporaryFolder()

    private lateinit var armazenamento: ArmazenamentoJson
    private lateinit var repositorio: PrestadorRepositorio

    private val joao = Prestador(
        id = "1",
        nome = "João Encanador",
        categoria = CategoriaPrestador.ENCANADOR,
        telefone = "(85) 99999-0001",
        latitude = -3.7319,
        longitude = -38.5267,
        notaMedia = 4.5
    )

    @Before
    fun preparar() {
        armazenamento = ArmazenamentoJson(pastaTemporaria.root)
        repositorio = PrestadorRepositorio(armazenamento)
    }

    @Test
    fun `lista vazia quando ainda nao existe arquivo`() {
        assertTrue(repositorio.listar().isEmpty())
    }

    @Test
    fun `salvar insere um novo prestador`() {
        repositorio.salvar(joao)

        assertEquals(listOf(joao), repositorio.listar())
        assertEquals(joao, repositorio.buscarPorId("1"))
    }

    @Test
    fun `salvar com o mesmo id atualiza o prestador`() {
        repositorio.salvar(joao)
        val atualizado = joao.copy(telefone = "(85) 98888-0002", notaMedia = 3.0)

        repositorio.salvar(atualizado)

        assertEquals(listOf(atualizado), repositorio.listar())
    }

    @Test
    fun `dados persistem em uma nova instancia do repositorio`() {
        repositorio.salvar(joao)

        val outroRepositorio = PrestadorRepositorio(ArmazenamentoJson(pastaTemporaria.root))

        assertEquals(joao, outroRepositorio.buscarPorId("1"))
    }

    @Test
    fun `buscar id inexistente retorna null`() {
        repositorio.salvar(joao)

        assertNull(repositorio.buscarPorId("nao-existe"))
    }
}
