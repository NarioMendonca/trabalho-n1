package dev.nario.manutencao.ui.prestadores

import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dev.nario.manutencao.R
import dev.nario.manutencao.data.PrestadorRepositorio
import dev.nario.manutencao.databinding.ActivityBuscaPrestadoresBinding
import dev.nario.manutencao.logica.buscarPrestadoresProximos
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento

class BuscaPrestadoresActivity : AppCompatActivity() {

    companion object {
        private const val LATITUDE_PADRAO = "-3.7319"
        private const val LONGITUDE_PADRAO = "-38.5267"
        private const val RAIO_PADRAO_KM = "10"

        private const val RAIO_MINIMO_KM = 0.1
        private const val RAIO_MAXIMO_KM = 20_000.0
    }

    private lateinit var binding: ActivityBuscaPrestadoresBinding
    private lateinit var repositorio: PrestadorRepositorio
    private val adapter = ResultadoBuscaAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuscaPrestadoresBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.busca_titulo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repositorio = PrestadorRepositorio(armazenamento)
        binding.listaResultados.adapter = adapter

        if (savedInstanceState == null) {
            binding.inputLatitude.setText(LATITUDE_PADRAO)
            binding.inputLongitude.setText(LONGITUDE_PADRAO)
            binding.inputRaio.setText(RAIO_PADRAO_KM)
        }

        binding.botaoBuscar.setOnClickListener {
            esconderTeclado()
            buscar()
        }
    }

    override fun onResume() {
        super.onResume()
        buscar()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun buscar() {
        val latitude = binding.campoLatitude.lerNumero(-90.0..90.0)
        val longitude = binding.campoLongitude.lerNumero(-180.0..180.0)
        val raioKm = binding.campoRaio.lerNumero(RAIO_MINIMO_KM..RAIO_MAXIMO_KM)
        if (latitude == null || longitude == null || raioKm == null) return

        val resultados = buscarPrestadoresProximos(repositorio.listar(), latitude, longitude, raioKm)

        adapter.atualizar(resultados)
        binding.mapa.exibir(latitude, longitude, raioKm, resultados)
        binding.textoQuantidade.text = getString(R.string.busca_quantidade_formato, resultados.size)
        binding.textoVazio.isVisible = resultados.isEmpty()
    }

    private fun esconderTeclado() {
        val teclado = getSystemService(InputMethodManager::class.java)
        teclado.hideSoftInputFromWindow(binding.root.windowToken, 0)
        currentFocus?.clearFocus()
    }
}
