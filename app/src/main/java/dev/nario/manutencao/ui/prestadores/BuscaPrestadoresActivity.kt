package dev.nario.manutencao.ui.prestadores

import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dev.nario.manutencao.R
import dev.nario.manutencao.data.FavoritosRepositorio
import dev.nario.manutencao.data.PrestadorRepositorio
import dev.nario.manutencao.databinding.ActivityBuscaPrestadoresBinding
import dev.nario.manutencao.logica.FiltroBusca
import dev.nario.manutencao.logica.OrdenacaoPorDistanciaStrategy
import dev.nario.manutencao.logica.OrdenacaoPorNotaStrategy
import dev.nario.manutencao.logica.buscarPrestadores
import dev.nario.manutencao.model.CategoriaPrestador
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
    private lateinit var favoritos: FavoritosRepositorio
    private val adapter = ResultadoBuscaAdapter(
        aoAlternarFavorito = { alternarFavorito(binding.root, favoritos, it) { buscar() } }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuscaPrestadoresBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.busca_titulo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repositorio = PrestadorRepositorio(armazenamento)
        favoritos = FavoritosRepositorio(armazenamento)
        binding.listaResultados.adapter = adapter

        carregarOpcoesCategoria()

        if (savedInstanceState == null) {
            binding.inputLatitude.setText(LATITUDE_PADRAO)
            binding.inputLongitude.setText(LONGITUDE_PADRAO)
            binding.inputRaio.setText(RAIO_PADRAO_KM)
            binding.inputCategoria.setText(getString(R.string.busca_categoria_todas), false)
        }

        binding.botaoBuscar.setOnClickListener {
            esconderTeclado()
            buscar()
        }
        binding.grupoOrdenacao.setOnCheckedChangeListener { _, _ -> buscar() }
        binding.inputCategoria.setOnItemClickListener { _, _, _, _ -> buscar() }
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        carregarOpcoesCategoria()
    }

    override fun onResume() {
        super.onResume()
        buscar()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun carregarOpcoesCategoria() {
        val opcoes = listOf(getString(R.string.busca_categoria_todas)) + CategoriaPrestador.entries.map { it.rotulo }
        binding.inputCategoria.setSimpleItems(opcoes.toTypedArray())
    }

    private fun buscar() {
        val filtro = lerFiltro() ?: return
        val resultados = buscarPrestadores(repositorio.listar(), filtro)

        adapter.atualizar(resultados, favoritos.listarIds().toSet())
        binding.mapa.exibir(filtro.latitude, filtro.longitude, filtro.raioKm, resultados)
        binding.textoQuantidade.text = getString(R.string.busca_quantidade_formato, resultados.size)
        binding.textoVazio.isVisible = resultados.isEmpty()
    }

    private fun lerFiltro(): FiltroBusca? {
        val latitude = binding.campoLatitude.lerNumero(-90.0..90.0)
        val longitude = binding.campoLongitude.lerNumero(-180.0..180.0)
        val notaMinima = binding.campoNotaMinima.lerNumero(0.0..5.0, obrigatorio = false)
        val raioKm = binding.campoRaio.lerNumero(RAIO_MINIMO_KM..RAIO_MAXIMO_KM, obrigatorio = false)

        val campos = listOf(binding.campoLatitude, binding.campoLongitude, binding.campoNotaMinima, binding.campoRaio)
        if (campos.any { it.error != null } || latitude == null || longitude == null) return null

        val textoCategoria = binding.inputCategoria.text.toString()
        val ordenacao = if (binding.opcaoNota.isChecked) OrdenacaoPorNotaStrategy else OrdenacaoPorDistanciaStrategy

        return FiltroBusca(
            latitude = latitude,
            longitude = longitude,
            raioKm = raioKm,
            nome = binding.inputNome.text.toString(),
            categoria = CategoriaPrestador.entries.find { it.rotulo == textoCategoria },
            notaMinima = notaMinima,
            ordenacao = ordenacao
        )
    }

    private fun esconderTeclado() {
        val teclado = getSystemService(InputMethodManager::class.java)
        teclado.hideSoftInputFromWindow(binding.root.windowToken, 0)
        currentFocus?.clearFocus()
    }
}
