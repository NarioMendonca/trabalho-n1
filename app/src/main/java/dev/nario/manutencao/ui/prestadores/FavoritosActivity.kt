package dev.nario.manutencao.ui.prestadores

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dev.nario.manutencao.R
import dev.nario.manutencao.data.FavoritosRepositorio
import dev.nario.manutencao.data.PrestadorRepositorio
import dev.nario.manutencao.databinding.ActivityFavoritosBinding
import dev.nario.manutencao.model.Prestador
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.mostrarMensagem

class FavoritosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritosBinding
    private lateinit var prestadores: PrestadorRepositorio
    private lateinit var favoritos: FavoritosRepositorio
    private val adapter = PrestadorAdapter(
        aoClicar = { abrirCadastro(it) },
        aoAlternarFavorito = { alternarFavorito(binding.root, favoritos, it) { carregarLista() } }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.favoritos_titulo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prestadores = PrestadorRepositorio(armazenamento)
        favoritos = FavoritosRepositorio(armazenamento)
        binding.listaFavoritos.adapter = adapter
        binding.botaoDesfazer.setOnClickListener { desfazerUltimaAcao() }
    }

    override fun onResume() {
        super.onResume()
        carregarLista()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun carregarLista() {
        val ids = favoritos.listarIds()
        val prestadoresPorId = prestadores.listar().associateBy { it.id }
        val lista = ids.mapNotNull { prestadoresPorId[it] }
        adapter.atualizar(lista, ids.toSet())
        binding.textoVazio.isVisible = lista.isEmpty()
    }

    private fun desfazerUltimaAcao() {
        val acao = favoritos.desfazerUltima()
        if (acao == null) {
            mostrarMensagem(getString(R.string.favoritos_nada_para_desfazer))
            return
        }
        val nome = prestadores.buscarPorId(acao.prestadorId)?.nome
            ?: getString(R.string.favoritos_prestador_desconhecido)
        val mensagem = if (acao.favoritou) {
            getString(R.string.favoritos_desfeito_favoritar, nome)
        } else {
            getString(R.string.favoritos_desfeito_desfavoritar, nome)
        }
        mostrarMensagem(mensagem)
        carregarLista()
    }

    private fun abrirCadastro(prestador: Prestador) {
        val intent = Intent(this, CadastroPrestadorActivity::class.java)
        intent.putExtra(CadastroPrestadorActivity.EXTRA_PRESTADOR_ID, prestador.id)
        startActivity(intent)
    }
}
