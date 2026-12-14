package dev.nario.manutencao.data

import dev.nario.manutencao.model.AcaoFavorito
import dev.nario.manutencao.ui.prestadores.ehUltimaAcao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FavoritosRepositorioTest {

    @get:Rule
    val pastaTemporaria = TemporaryFolder()

    private lateinit var favoritos: FavoritosRepositorio

    @Before
    fun preparar() {
        favoritos = FavoritosRepositorio(ArmazenamentoJson(pastaTemporaria.root))
    }

    @Test
    fun `comeca sem favoritos e sem acao para desfazer`() {
        assertTrue(favoritos.listarIds().isEmpty())
        assertFalse(favoritos.ehFavorito("a"))
        assertNull(favoritos.desfazerUltima())
    }

    @Test
    fun `alternar favorita e alternar de novo desfavorita`() {
        assertTrue(favoritos.alternar("a"))
        assertTrue(favoritos.ehFavorito("a"))
        assertEquals(listOf("a"), favoritos.listarIds())

        assertFalse(favoritos.alternar("a"))
        assertFalse(favoritos.ehFavorito("a"))
        assertTrue(favoritos.listarIds().isEmpty())
    }

    @Test
    fun `lista os favoritos na ordem em que foram favoritados`() {
        favoritos.alternar("b")
        favoritos.alternar("a")
        favoritos.alternar("c")

        assertEquals(listOf("b", "a", "c"), favoritos.listarIds())
    }

    @Test
    fun `desfazer depois de favoritar remove dos favoritos`() {
        favoritos.alternar("a")

        val desfeita = favoritos.desfazerUltima()

        assertEquals(AcaoFavorito("a", favoritou = true), desfeita)
        assertFalse(favoritos.ehFavorito("a"))
    }

    @Test
    fun `desfazer depois de desfavoritar volta para os favoritos`() {
        favoritos.alternar("a")
        favoritos.alternar("a")

        val desfeita = favoritos.desfazerUltima()

        assertEquals(AcaoFavorito("a", favoritou = false), desfeita)
        assertTrue(favoritos.ehFavorito("a"))
    }

    @Test
    fun `desfazer so afeta a ultima acao`() {
        favoritos.alternar("a")
        favoritos.alternar("b")

        favoritos.desfazerUltima()

        assertEquals(listOf("a"), favoritos.listarIds())
    }

    @Test
    fun `desfazer varias vezes volta ao estado inicial`() {
        favoritos.alternar("a")
        favoritos.alternar("b")
        favoritos.alternar("a")

        assertEquals(AcaoFavorito("a", favoritou = false), favoritos.desfazerUltima())
        assertEquals(listOf("a", "b"), favoritos.listarIds().sorted())
        assertEquals(AcaoFavorito("b", favoritou = true), favoritos.desfazerUltima())
        assertEquals(AcaoFavorito("a", favoritou = true), favoritos.desfazerUltima())
        assertTrue(favoritos.listarIds().isEmpty())
        assertNull(favoritos.desfazerUltima())
    }

    @Test
    fun `favoritos e historico ficam salvos no arquivo`() {
        favoritos.alternar("a")
        favoritos.alternar("b")

        val outraInstancia = FavoritosRepositorio(ArmazenamentoJson(pastaTemporaria.root))

        assertEquals(listOf("a", "b"), outraInstancia.listarIds())
        assertEquals(AcaoFavorito("b", favoritou = true), outraInstancia.desfazerUltima())
        assertEquals(listOf("a"), favoritos.listarIds())
    }

    @Test
    fun `desfazer do snackbar nao age se a acao ja foi desfeita pelo botao`() {
        favoritos.alternar("b")
        favoritos.alternar("a")
        val acaoDoSnackbar = AcaoFavorito("a", true)
        val tamanho = favoritos.historico().size
        assertTrue(ehUltimaAcao(favoritos.historico(), acaoDoSnackbar, tamanho))

        favoritos.desfazerUltima()

        assertFalse(ehUltimaAcao(favoritos.historico(), acaoDoSnackbar, tamanho))
        assertTrue(favoritos.ehFavorito("b"))
    }
}
