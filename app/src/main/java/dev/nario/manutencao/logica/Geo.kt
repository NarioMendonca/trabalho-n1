package dev.nario.manutencao.logica

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

const val RAIO_TERRA_KM = 6371.0

const val KM_POR_GRAU = RAIO_TERRA_KM * PI / 180.0

fun distanciaHaversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val deltaLat = Math.toRadians(lat2 - lat1)
    val deltaLon = Math.toRadians(lon2 - lon1)
    val a = sin(deltaLat / 2) * sin(deltaLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(deltaLon / 2) * sin(deltaLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return RAIO_TERRA_KM * c
}

data class PontoPlano(val lesteKm: Double, val norteKm: Double)

fun projetarEmKm(latitudeRef: Double, longitudeRef: Double, latitude: Double, longitude: Double): PontoPlano {
    // Projeção equiretangular: boa aproximação para distâncias curtas.
    var deltaLon = longitude - longitudeRef
    if (deltaLon > 180) deltaLon -= 360
    if (deltaLon < -180) deltaLon += 360
    val leste = deltaLon * KM_POR_GRAU * cos(Math.toRadians(latitudeRef))
    val norte = (latitude - latitudeRef) * KM_POR_GRAU
    return PontoPlano(leste, norte)
}
