package dev.nario.manutencao.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.databinding.ActivityMainBinding
import dev.nario.manutencao.ui.bens.BensActivity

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
    }

    private fun configurarSecaoPrestadores() {
    }
}
