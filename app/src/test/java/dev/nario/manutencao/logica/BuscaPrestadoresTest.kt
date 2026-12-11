package dev.nario.manutencao.logica

import dev.nario.manutencao.model.CategoriaPrestador
import dev.nario.manutencao.model.Prestador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuscaPrestadoresTest {

    private val latitude = 0.0
    private val longitude = 0.0

    private fun prestador(id: String, longitude: Double) = Prestador(
        id = id,
        nome = "Prestador $id",
        categoria = CategoriaPrestador.ELETRICISTA,
        telefone = "85999990000",
        latitude = 0.0,
        longitude = longitude,
        notaMedia = 4.0
    )

    private val aUmKm = prestador("a1", 0.009)
    private val aCincoKm = prestador("a5", 0.045)
    private val aVinteKm = prestador("a20", 0.18)

    @Test
    fun `retorna apenas prestadores dentro do raio`() {
        val resultados = buscarPrestadoresProximos(listOf(aVinteKm, aUmKm, aCincoKm), latitude, longitude, 10.0)

        assertEquals(listOf("a1", "a5"), resultados.map { it.prestador.id }.sorted())
    }

    @Test
    fun `ordena do mais proximo para o mais distante`() {
        val resultados = buscarPrestadoresProximos(listOf(aVinteKm, aCincoKm, aUmKm), latitude, longitude, 50.0)

        assertEquals(listOf("a1", "a5", "a20"), resultados.map { it.prestador.id })
    }

    @Test
    fun `informa a distancia calculada por Haversine`() {
        val resultado = buscarPrestadoresProximos(listOf(aCincoKm), latitude, longitude, 10.0).single()

        assertEquals(distanciaHaversineKm(0.0, 0.0, 0.0, 0.045), resultado.distanciaKm, 1e-9)
        assertEquals(5.0, resultado.distanciaKm, 0.01)
    }

    @Test
    fun `nenhum prestador no raio retorna lista vazia`() {
        assertTrue(buscarPrestadoresProximos(listOf(aVinteKm), latitude, longitude, 1.5).isEmpty())
    }
}
