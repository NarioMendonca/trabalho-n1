package dev.nario.manutencao.logica

import dev.nario.manutencao.model.CategoriaPrestador
import dev.nario.manutencao.model.Prestador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuscaPrestadoresTest {

    private fun prestador(
        id: String,
        nome: String,
        categoria: CategoriaPrestador,
        longitude: Double,
        nota: Double
    ) = Prestador(
        id = id,
        nome = nome,
        categoria = categoria,
        telefone = "85999990000",
        latitude = 0.0,
        longitude = longitude,
        notaMedia = nota
    )

    private val joao = prestador("joao", "João Encanador", CategoriaPrestador.ENCANADOR, 0.009, 3.5)
    private val maria = prestador("maria", "Maria Eletricista", CategoriaPrestador.ELETRICISTA, 0.045, 4.8)
    private val jose = prestador("jose", "José Encanamentos", CategoriaPrestador.ENCANADOR, 0.18, 4.2)
    private val ana = prestador("ana", "Ana Diarista", CategoriaPrestador.DIARISTA, 0.9, 5.0)

    private val todos = listOf(ana, jose, maria, joao)

    private fun ids(resultados: List<ResultadoBusca>) = resultados.map { it.prestador.id }

    private fun filtro(
        raioKm: Double? = null,
        nome: String = "",
        categoria: CategoriaPrestador? = null,
        notaMinima: Double? = null,
        ordenacao: OrdenacaoStrategy = OrdenacaoPorDistanciaStrategy
    ) = FiltroBusca(0.0, 0.0, raioKm, nome, categoria, notaMinima, ordenacao)

    @Test
    fun `sem filtros retorna todos ordenados por distancia`() {
        assertEquals(listOf("joao", "maria", "jose", "ana"), ids(buscarPrestadores(todos, filtro())))
    }

    @Test
    fun `raio vazio nao limita mas a distancia continua calculada`() {
        val resultados = buscarPrestadores(todos, filtro(raioKm = null))

        assertEquals(4, resultados.size)
        assertEquals(distanciaHaversineKm(0.0, 0.0, 0.0, 0.9), resultados.last().distanciaKm, 1e-9)
    }

    @Test
    fun `filtra pelo raio usando Haversine`() {
        assertEquals(listOf("joao", "maria"), ids(buscarPrestadores(todos, filtro(raioKm = 10.0))))
    }

    @Test
    fun `filtra por trecho do nome sem diferenciar maiusculas`() {
        assertEquals(listOf("joao", "jose"), ids(buscarPrestadores(todos, filtro(nome = "  ENCAN "))))
    }

    @Test
    fun `filtra por categoria`() {
        val resultados = buscarPrestadores(todos, filtro(categoria = CategoriaPrestador.ELETRICISTA))
        assertEquals(listOf("maria"), ids(resultados))
    }

    @Test
    fun `filtra por nota minima incluindo o proprio valor`() {
        assertEquals(listOf("maria", "jose", "ana"), ids(buscarPrestadores(todos, filtro(notaMinima = 4.2))))
    }

    @Test
    fun `combina todos os filtros`() {
        val resultados = buscarPrestadores(
            todos,
            filtro(raioKm = 30.0, nome = "jo", categoria = CategoriaPrestador.ENCANADOR, notaMinima = 4.0)
        )
        assertEquals(listOf("jose"), ids(resultados))
    }

    @Test
    fun `ordena por nota da maior para a menor`() {
        val resultados = buscarPrestadores(todos, filtro(ordenacao = OrdenacaoPorNotaStrategy))
        assertEquals(listOf("ana", "maria", "jose", "joao"), ids(resultados))
    }

    @Test
    fun `empate de nota fica com o mais proximo primeiro`() {
        val pertoNota5 = prestador("perto", "Perto", CategoriaPrestador.OUTRO, 0.01, 5.0)
        val resultados = buscarPrestadores(listOf(ana, pertoNota5), filtro(ordenacao = OrdenacaoPorNotaStrategy))
        assertEquals(listOf("perto", "ana"), ids(resultados))
    }

    @Test
    fun `nenhum prestador atende aos filtros`() {
        assertTrue(buscarPrestadores(todos, filtro(raioKm = 0.5)).isEmpty())
        assertTrue(buscarPrestadores(todos, filtro(nome = "Pedro")).isEmpty())
    }
}
