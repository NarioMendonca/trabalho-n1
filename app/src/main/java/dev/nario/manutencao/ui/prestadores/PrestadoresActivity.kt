package dev.nario.manutencao.ui.prestadores

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dev.nario.manutencao.R
import dev.nario.manutencao.data.FavoritosRepositorio
import dev.nario.manutencao.data.PrestadorRepositorio
import dev.nario.manutencao.databinding.ActivityPrestadoresBinding
import dev.nario.manutencao.model.Prestador
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento

class PrestadoresActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrestadoresBinding
    private lateinit var repositorio: PrestadorRepositorio
    private lateinit var favoritos: FavoritosRepositorio
    private val adapter = PrestadorAdapter(
        aoClicar = { abrirCadastro(it) },
        aoAlternarFavorito = { alternarFavorito(binding.root, favoritos, it) { carregarLista() } }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrestadoresBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.prestadores_titulo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repositorio = PrestadorRepositorio(armazenamento)
        favoritos = FavoritosRepositorio(armazenamento)
        binding.listaPrestadores.adapter = adapter
        binding.botaoNovo.setOnClickListener { abrirCadastro(null) }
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
        val prestadores = repositorio.listar().sortedBy { it.nome.lowercase() }
        adapter.atualizar(prestadores, favoritos.listarIds().toSet())
        binding.textoVazio.isVisible = prestadores.isEmpty()
    }

    private fun abrirCadastro(prestador: Prestador?) {
        val intent = Intent(this, CadastroPrestadorActivity::class.java)
        if (prestador != null) {
            intent.putExtra(CadastroPrestadorActivity.EXTRA_PRESTADOR_ID, prestador.id)
        }
        startActivity(intent)
    }
}
