package dev.nario.manutencao.ui.prestadores

import com.google.android.material.textfield.TextInputLayout
import dev.nario.manutencao.R

fun TextInputLayout.lerNumero(
    faixa: ClosedFloatingPointRange<Double>,
    obrigatorio: Boolean = true
): Double? {
    val texto = editText?.text?.toString().orEmpty()
    val valor = lerDecimal(texto)
    error = when {
        texto.isBlank() -> if (obrigatorio) context.getString(R.string.campo_obrigatorio) else null
        valor == null || valor !in faixa -> context.getString(R.string.valor_invalido)
        else -> null
    }
    return if (error == null) valor else null
}
