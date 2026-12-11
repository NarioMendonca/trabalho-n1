package dev.nario.manutencao.ui.prestadores

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import dev.nario.manutencao.R
import dev.nario.manutencao.data.PrestadorRepositorio
import dev.nario.manutencao.databinding.ActivityCadastroPrestadorBinding
import dev.nario.manutencao.model.CategoriaPrestador
import dev.nario.manutencao.model.Prestador
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.mostrarMensagem
import java.util.UUID

class CadastroPrestadorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRESTADOR_ID = "prestador_id"
        private const val MINIMO_DIGITOS_TELEFONE = 8
    }

    private lateinit var binding: ActivityCadastroPrestadorBinding
    private lateinit var repositorio: PrestadorRepositorio

    private var prestadorEmEdicao: Prestador? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroPrestadorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repositorio = PrestadorRepositorio(armazenamento)
        binding.inputCategoria.setSimpleItems(CategoriaPrestador.entries.map { it.rotulo }.toTypedArray())

        val id = intent.getStringExtra(EXTRA_PRESTADOR_ID)
        if (id != null) {
            prestadorEmEdicao = repositorio.buscarPorId(id)
            if (prestadorEmEdicao == null) {
                mostrarMensagem(getString(R.string.prestador_nao_encontrado))
                finish()
                return
            }
        }

        val prestador = prestadorEmEdicao
        if (prestador == null) {
            title = getString(R.string.prestadores_novo)
        } else {
            title = getString(R.string.prestador_editar)
            if (savedInstanceState == null) preencherCampos(prestador)
        }

        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun preencherCampos(prestador: Prestador) {
        binding.inputNome.setText(prestador.nome)
        binding.inputCategoria.setText(prestador.categoria.rotulo, false)
        binding.inputTelefone.setText(prestador.telefone)
        binding.inputLatitude.setText(prestador.latitude.toString())
        binding.inputLongitude.setText(prestador.longitude.toString())
        binding.inputNota.setText(prestador.notaMedia.toString())
    }

    private fun salvar() {
        val nome = binding.inputNome.text.toString().trim()
        val telefone = binding.inputTelefone.text.toString().trim()
        val textoCategoria = binding.inputCategoria.text.toString()
        val categoria = CategoriaPrestador.entries.find { it.rotulo == textoCategoria }

        var valido = true

        binding.campoNome.error = null
        if (nome.isEmpty()) {
            binding.campoNome.error = getString(R.string.campo_obrigatorio)
            valido = false
        }

        binding.campoCategoria.error = null
        if (categoria == null) {
            binding.campoCategoria.error = getString(R.string.campo_obrigatorio)
            valido = false
        }

        binding.campoTelefone.error = null
        if (telefone.isEmpty()) {
            binding.campoTelefone.error = getString(R.string.campo_obrigatorio)
            valido = false
        } else if (telefone.count { it.isDigit() } < MINIMO_DIGITOS_TELEFONE) {
            binding.campoTelefone.error = getString(R.string.valor_invalido)
            valido = false
        }

        val latitude = validarDecimal(binding.campoLatitude, -90.0..90.0)
        val longitude = validarDecimal(binding.campoLongitude, -180.0..180.0)
        val nota = validarDecimal(binding.campoNota, 0.0..5.0)

        if (!valido || categoria == null || latitude == null || longitude == null || nota == null) return
        binding.botaoSalvar.isEnabled = false

        val prestador = Prestador(
            id = prestadorEmEdicao?.id ?: UUID.randomUUID().toString(),
            nome = nome,
            categoria = categoria,
            telefone = telefone,
            latitude = latitude,
            longitude = longitude,
            notaMedia = nota
        )
        repositorio.salvar(prestador)
        mostrarMensagem(getString(R.string.prestador_salvo))
        finish()
    }

    private fun validarDecimal(campo: TextInputLayout, faixa: ClosedFloatingPointRange<Double>): Double? {
        val texto = campo.editText?.text?.toString().orEmpty()
        val valor = lerDecimal(texto)
        campo.error = when {
            texto.isBlank() -> getString(R.string.campo_obrigatorio)
            valor == null || valor !in faixa -> getString(R.string.valor_invalido)
            else -> null
        }
        return if (campo.error == null) valor else null
    }
}
