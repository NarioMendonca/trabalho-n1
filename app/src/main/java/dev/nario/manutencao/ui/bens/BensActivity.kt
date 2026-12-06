package dev.nario.manutencao.ui.bens

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.databinding.ActivityBensBinding
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento

class BensActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBensBinding
    private lateinit var repositorio: BemRepositorio
    private val adapter = BemAdapter { bem ->
        val intent = Intent(this, BemDetalheActivity::class.java)
        intent.putExtra(BemDetalheActivity.EXTRA_BEM_ID, bem.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBensBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_bens)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repositorio = BemRepositorio(armazenamento)
        binding.lista.adapter = adapter
        binding.botaoNovo.setOnClickListener {
            startActivity(Intent(this, CadastroBemActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val bens = repositorio.listar()
        adapter.atualizar(bens)
        binding.textoVazio.visibility = if (bens.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
