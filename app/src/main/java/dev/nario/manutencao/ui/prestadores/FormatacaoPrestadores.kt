package dev.nario.manutencao.ui.prestadores

import dev.nario.manutencao.ui.LOCALE_BR

fun formatarNota(nota: Double): String = String.format(LOCALE_BR, "%.1f", nota)

fun lerDecimal(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()
