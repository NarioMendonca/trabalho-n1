package dev.nario.manutencao.data

import dev.nario.manutencao.model.AcaoFavorito
import dev.nario.manutencao.model.DadosFavoritos

private const val ARQUIVO_FAVORITOS = "favoritos.json"

class FavoritosRepositorio(private val armazenamento: ArmazenamentoJson) {

    fun ehFavorito(prestadorId: String): Boolean = prestadorId in carregar().ids

    fun listarIds(): List<String> = carregar().ids

    fun historico(): List<AcaoFavorito> = carregar().historico

    fun alternar(prestadorId: String): Boolean {
        val dados = carregar()
        val favoritou = prestadorId !in dados.ids
        val ids = if (favoritou) dados.ids + prestadorId else dados.ids - prestadorId
        gravar(DadosFavoritos(ids, dados.historico + AcaoFavorito(prestadorId, favoritou)))
        return favoritou
    }

    fun desfazerUltima(): AcaoFavorito? {
        val dados = carregar()
        val ultima = dados.historico.lastOrNull() ?: return null
        val ids = if (ultima.favoritou) {
            dados.ids - ultima.prestadorId
        } else {
            (dados.ids + ultima.prestadorId).distinct()
        }
        gravar(DadosFavoritos(ids, dados.historico.dropLast(1)))
        return ultima
    }

    private fun carregar(): DadosFavoritos =
        armazenamento.ler(ARQUIVO_FAVORITOS, DadosFavoritos.serializer(), DadosFavoritos())

    private fun gravar(dados: DadosFavoritos) {
        armazenamento.salvar(ARQUIVO_FAVORITOS, DadosFavoritos.serializer(), dados)
    }
}
