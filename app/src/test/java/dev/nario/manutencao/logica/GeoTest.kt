package dev.nario.manutencao.logica

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoTest {

    private val tolerancia = 0.01

    @Test
    fun `um grau de longitude no Equador mede cerca de 111,19 km`() {
        assertEquals(111.19, distanciaHaversineKm(0.0, 0.0, 0.0, 1.0), tolerancia)
    }

    @Test
    fun `um grau de latitude mede cerca de 111,19 km`() {
        assertEquals(111.19, distanciaHaversineKm(0.0, 0.0, 1.0, 0.0), tolerancia)
    }

    @Test
    fun `distancia entre o mesmo ponto e zero`() {
        assertEquals(0.0, distanciaHaversineKm(-3.7319, -38.5267, -3.7319, -38.5267), 1e-9)
    }

    @Test
    fun `um quarto da volta no Equador mede pi vezes R dividido por 2`() {
        val esperado = Math.PI * RAIO_TERRA_KM / 2
        assertEquals(esperado, distanciaHaversineKm(0.0, 0.0, 0.0, 90.0), tolerancia)
    }

    @Test
    fun `distancia e a mesma nos dois sentidos`() {
        val ida = distanciaHaversineKm(-3.7319, -38.5267, -3.7900, -38.5000)
        val volta = distanciaHaversineKm(-3.7900, -38.5000, -3.7319, -38.5267)
        assertEquals(ida, volta, 1e-9)
    }

    @Test
    fun `projecao coloca ponto a leste no eixo x e ponto ao norte no eixo y`() {
        val leste = projetarEmKm(0.0, 0.0, 0.0, 1.0)
        assertEquals(111.19, leste.lesteKm, tolerancia)
        assertEquals(0.0, leste.norteKm, tolerancia)

        val sul = projetarEmKm(0.0, 0.0, -1.0, 0.0)
        assertEquals(0.0, sul.lesteKm, tolerancia)
        assertEquals(-111.19, sul.norteKm, tolerancia)
    }

    @Test
    fun `projecao fica proxima da distancia de Haversine em distancias curtas`() {
        val ponto = projetarEmKm(-3.7319, -38.5267, -3.7600, -38.4900)
        val distanciaProjetada = Math.hypot(ponto.lesteKm, ponto.norteKm)
        val distanciaReal = distanciaHaversineKm(-3.7319, -38.5267, -3.7600, -38.4900)
        assertEquals(distanciaReal, distanciaProjetada, 0.05)
    }
}
