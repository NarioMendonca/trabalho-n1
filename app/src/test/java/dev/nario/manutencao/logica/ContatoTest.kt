package dev.nario.manutencao.logica

import org.junit.Assert.assertEquals
import org.junit.Test

class ContatoTest {

    @Test
    fun `remove a formatacao e adiciona o codigo do Brasil`() {
        assertEquals("https://wa.me/5585999991234", montarLinkWhatsApp("(85) 99999-1234"))
    }

    @Test
    fun `mantem o numero que ja comeca com 55`() {
        assertEquals("https://wa.me/5585999991234", montarLinkWhatsApp("+55 85 99999-1234"))
    }

    @Test
    fun `DDD 55 sem codigo do pais tambem recebe o 55`() {
        assertEquals("https://wa.me/5555999991234", montarLinkWhatsApp("(55) 99999-1234"))
    }

    @Test
    fun `ignora zero inicial de discagem`() {
        assertEquals("https://wa.me/5585999991234", montarLinkWhatsApp("0 85 99999-1234"))
    }
}
