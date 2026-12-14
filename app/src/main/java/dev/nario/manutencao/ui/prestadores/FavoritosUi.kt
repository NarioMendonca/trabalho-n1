package dev.nario.manutencao.ui.prestadores

import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import dev.nario.manutencao.R
import dev.nario.manutencao.data.FavoritosRepositorio
import dev.nario.manutencao.model.AcaoFavorito
import dev.nario.manutencao.model.Prestador

fun MaterialButton.mostrarFavorito(favorito: Boolean) {
    setIconResource(if (favorito) R.drawable.ic_estrela_cheia else R.drawable.ic_estrela_vazia)
    contentDescription = context.getString(
        if (favorito) R.string.favoritos_desfavoritar else R.string.favoritos_favoritar
    )
}

fun alternarFavorito(
    raiz: View,
    favoritos: FavoritosRepositorio,
    prestador: Prestador,
    aoAlterar: () -> Unit
) {
    val favoritou = favoritos.alternar(prestador.id)
    val acao = AcaoFavorito(prestador.id, favoritou)
    val tamanhoHistorico = favoritos.historico().size
    aoAlterar()

    val mensagem = raiz.context.getString(
        if (favoritou) R.string.favorito_adicionado else R.string.favorito_removido,
        prestador.nome
    )
    Snackbar.make(raiz, mensagem, Snackbar.LENGTH_LONG)
        .setAction(R.string.favoritos_desfazer) {
            // A ação pode já ter sido desfeita pelo botão "Desfazer última ação".
            if (ehUltimaAcao(favoritos.historico(), acao, tamanhoHistorico)) {
                favoritos.desfazerUltima()
                aoAlterar()
            }
        }
        .show()
}

fun ehUltimaAcao(historico: List<AcaoFavorito>, acao: AcaoFavorito, tamanhoEsperado: Int): Boolean =
    historico.size == tamanhoEsperado && historico.lastOrNull() == acao
