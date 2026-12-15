package dev.nario.manutencao.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.databinding.ActivityMainBinding
import dev.nario.manutencao.ui.bens.BensActivity
import dev.nario.manutencao.ui.painel.PainelActivity
import dev.nario.manutencao.ui.prestadores.BuscaPrestadoresActivity
import dev.nario.manutencao.ui.prestadores.FavoritosActivity
import dev.nario.manutencao.ui.prestadores.PrestadoresActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)

        configurarSecaoManutencao()
        configurarSecaoPrestadores()
    }

    private fun configurarSecaoManutencao() {
        binding.botaoBens.setOnClickListener {
            startActivity(Intent(this, BensActivity::class.java))
        }
        binding.botaoPainel.setOnClickListener {
            startActivity(Intent(this, PainelActivity::class.java))
        }
    }

    private fun configurarSecaoPrestadores() {
        binding.botaoPrestadores.setOnClickListener {
            startActivity(Intent(this, PrestadoresActivity::class.java))
        }
        binding.botaoBuscaPrestadores.setOnClickListener {
            startActivity(Intent(this, BuscaPrestadoresActivity::class.java))
        }
        binding.botaoFavoritos.setOnClickListener {
            startActivity(Intent(this, FavoritosActivity::class.java))
        }
    }
}
