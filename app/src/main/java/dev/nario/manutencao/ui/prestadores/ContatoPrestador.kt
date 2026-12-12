package dev.nario.manutencao.ui.prestadores

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import dev.nario.manutencao.R
import dev.nario.manutencao.logica.montarLinkWhatsApp
import dev.nario.manutencao.model.Prestador
import dev.nario.manutencao.ui.mostrarMensagem
import java.util.Locale

fun Context.ligarPara(prestador: Prestador) {
    abrirIntent(Intent(Intent.ACTION_DIAL, ("tel:" + Uri.encode(prestador.telefone)).toUri()))
}

fun Context.abrirWhatsApp(prestador: Prestador) {
    abrirIntent(Intent(Intent.ACTION_VIEW, montarLinkWhatsApp(prestador.telefone).toUri()))
}

fun Context.abrirNoMapa(prestador: Prestador) {
    val coordenadas = String.format(Locale.US, "%f,%f", prestador.latitude, prestador.longitude)
    val uri = "geo:$coordenadas?q=$coordenadas(${Uri.encode(prestador.nome)})"
    abrirIntent(Intent(Intent.ACTION_VIEW, uri.toUri()))
}

private fun Context.abrirIntent(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        mostrarMensagem(getString(R.string.contato_sem_aplicativo))
    }
}
