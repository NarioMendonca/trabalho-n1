package dev.nario.manutencao.ui

import android.app.DatePickerDialog
import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import dev.nario.manutencao.data.ArmazenamentoJson
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val LOCALE_BR: Locale = Locale.forLanguageTag("pt-BR")
private val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

val Context.armazenamento: ArmazenamentoJson
    get() = ArmazenamentoJson(filesDir)

fun LocalDate.formatar(): String = format(FORMATO_DATA)

fun formatarMoeda(valor: Double): String = NumberFormat.getCurrencyInstance(LOCALE_BR).format(valor)

fun formatarKm(km: Int): String = NumberFormat.getIntegerInstance(LOCALE_BR).format(km) + " km"

fun Context.escolherData(inicial: LocalDate, aoEscolher: (LocalDate) -> Unit) {
    DatePickerDialog(
        this,
        { _, ano, mes, dia -> aoEscolher(LocalDate.of(ano, mes + 1, dia)) },
        inicial.year,
        inicial.monthValue - 1,
        inicial.dayOfMonth
    ).show()
}

fun Context.mostrarMensagem(texto: String) {
    Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
}

fun aplicarInsetsSistema(raiz: View) {
    val esquerda = raiz.paddingLeft
    val direita = raiz.paddingRight
    val base = raiz.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { view, insets ->
        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        view.updatePadding(
            left = esquerda + barras.left,
            right = direita + barras.right,
            bottom = base + barras.bottom
        )
        insets
    }
}
