package dev.nario.manutencao.logica

import dev.nario.manutencao.model.CategoriaPrestador
import dev.nario.manutencao.model.Prestador

enum class OrdenacaoBusca {
    DISTANCIA,
    NOTA
}

data class FiltroBusca(
    val latitude: Double,
    val longitude: Double,
    val raioKm: Double? = null,
    val nome: String = "",
    val categoria: CategoriaPrestador? = null,
    val notaMinima: Double? = null,
    val ordenacao: OrdenacaoBusca = OrdenacaoBusca.DISTANCIA
)

data class ResultadoBusca(val prestador: Prestador, val distanciaKm: Double)

fun buscarPrestadores(prestadores: List<Prestador>, filtro: FiltroBusca): List<ResultadoBusca> {
    val nomeBuscado = filtro.nome.trim()

    val resultados = prestadores
        .map { ResultadoBusca(it, distanciaHaversineKm(filtro.latitude, filtro.longitude, it.latitude, it.longitude)) }
        .filter { nomeBuscado.isEmpty() || it.prestador.nome.contains(nomeBuscado, ignoreCase = true) }
        .filter { filtro.categoria == null || it.prestador.categoria == filtro.categoria }
        .filter { filtro.notaMinima == null || it.prestador.notaMedia >= filtro.notaMinima }
        .filter { filtro.raioKm == null || it.distanciaKm <= filtro.raioKm }

    return when (filtro.ordenacao) {
        OrdenacaoBusca.DISTANCIA -> resultados.sortedBy { it.distanciaKm }
        OrdenacaoBusca.NOTA -> resultados.sortedWith(
            compareByDescending<ResultadoBusca> { it.prestador.notaMedia }.thenBy { it.distanciaKm }
        )
    }
}
