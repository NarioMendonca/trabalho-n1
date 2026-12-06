package dev.nario.manutencao.ui.bens

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.databinding.ActivityCadastroBemBinding
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.mostrarMensagem
import java.util.UUID

class CadastroBemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBemBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBemBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_novo_bem)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.grupoTipo.setOnCheckedChangeListener { _, _ -> atualizarCamposVisiveis() }
        atualizarCamposVisiveis()
        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun ehCarro(): Boolean = binding.grupoTipo.checkedRadioButtonId == R.id.opcaoCarro

    private fun atualizarCamposVisiveis() {
        binding.camposCarro.visibility = if (ehCarro()) View.VISIBLE else View.GONE
        binding.camposGeral.visibility = if (ehCarro()) View.GONE else View.VISIBLE
    }

    private fun salvar() {
        val bem = if (ehCarro()) lerCarro() else lerBemGeral()
        if (bem == null) return
        binding.botaoSalvar.isEnabled = false
        BemRepositorio(armazenamento).salvar(bem)
        mostrarMensagem(getString(R.string.bem_salvo))
        finish()
    }

    private fun lerCarro(): Carro? {
        binding.campoPlaca.error = null
        binding.campoQuilometragem.error = null

        val placa = binding.editPlaca.text.toString().trim().uppercase()
        val quilometragem = binding.editQuilometragem.text.toString().trim().toIntOrNull()
        var valido = true

        if (placa.isEmpty()) {
            binding.campoPlaca.error = getString(R.string.campo_obrigatorio)
            valido = false
        } else if (!REGEX_PLACA.matches(placa)) {
            binding.campoPlaca.error = getString(R.string.placa_invalida)
            valido = false
        } else if (placaJaCadastrada(placa)) {
            binding.campoPlaca.error = getString(R.string.placa_duplicada)
            valido = false
        }
        if (quilometragem == null || quilometragem < 0) {
            binding.campoQuilometragem.error = getString(R.string.valor_invalido)
            valido = false
        }
        if (!valido) return null
        return Carro(UUID.randomUUID().toString(), placa, quilometragem!!)
    }

    private fun placaJaCadastrada(placa: String): Boolean =
        BemRepositorio(armazenamento).listar()
            .any { it is Carro && it.placa.replace("-", "") == placa.replace("-", "") }

    private fun lerBemGeral(): Bem? {
        binding.campoNome.error = null
        binding.campoLocal.error = null

        val nome = binding.editNome.text.toString().trim()
        val local = binding.editLocal.text.toString().trim()
        var valido = true

        if (nome.isEmpty()) {
            binding.campoNome.error = getString(R.string.campo_obrigatorio)
            valido = false
        }
        if (local.isEmpty()) {
            binding.campoLocal.error = getString(R.string.campo_obrigatorio)
            valido = false
        }
        if (!valido) return null
        return BemGeral(UUID.randomUUID().toString(), nome, local)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private val REGEX_PLACA = Regex("^([A-Z]{3}-?[0-9]{4}|[A-Z]{3}[0-9][A-Z][0-9]{2})$")
    }
}
