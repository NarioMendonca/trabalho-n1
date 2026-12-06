package dev.nario.manutencao.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.databinding.ActivityMainBinding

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
    }

    private fun configurarSecaoPrestadores() {
    }
}
