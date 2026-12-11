package dev.nario.manutencao.logica

import dev.nario.manutencao.model.Prestador

data class ResultadoBusca(val prestador: Prestador, val distanciaKm: Double)

fun buscarPrestadoresProximos(
    prestadores: List<Prestador>,
    latitude: Double,
    longitude: Double,
    raioKm: Double
): List<ResultadoBusca> =
    prestadores
        .map { ResultadoBusca(it, distanciaHaversineKm(latitude, longitude, it.latitude, it.longitude)) }
        .filter { it.distanciaKm <= raioKm }
        .sortedBy { it.distanciaKm }
