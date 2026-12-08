package dev.nario.manutencao.ui.tarefas

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityCadastroTarefaBinding
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.Periodicidade
import dev.nario.manutencao.model.TarefaManutencao
import dev.nario.manutencao.model.nomeExibicao
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.escolherData
import dev.nario.manutencao.ui.formatar
import dev.nario.manutencao.ui.mostrarMensagem
import java.time.LocalDate
import java.util.UUID

class CadastroTarefaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroTarefaBinding
    private lateinit var bem: Bem
    private var dataUltima: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroTarefaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_nova_tarefa)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val bemId = intent.getStringExtra(EXTRA_BEM_ID)
        bem = bemId?.let { BemRepositorio(armazenamento).buscar(it) } ?: run { finish(); return }
        binding.textoBem.text = getString(R.string.tarefa_do_bem, bem.nomeExibicao)

        val carro = bem as? Carro
        if (carro == null) {
            binding.grupoPeriodicidade.visibility = View.GONE
            binding.opcaoTempo.isChecked = true
        } else {
            binding.editKmUltima.setText(carro.quilometragemAtual.toString())
        }

        savedInstanceState?.getString(ESTADO_DATA)?.let { dataUltima = LocalDate.parse(it) }
        binding.editDataUltima.setText(dataUltima.formatar())
        binding.editDataUltima.setOnClickListener {
            escolherData(dataUltima) { data ->
                dataUltima = data
                binding.editDataUltima.setText(data.formatar())
            }
        }

        binding.grupoPeriodicidade.setOnCheckedChangeListener { _, _ -> atualizarCamposVisiveis() }
        atualizarCamposVisiveis()
        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun usaTempo(): Boolean = binding.grupoPeriodicidade.checkedRadioButtonId != R.id.opcaoKm

    private fun usaKm(): Boolean = binding.grupoPeriodicidade.checkedRadioButtonId != R.id.opcaoTempo

    private fun atualizarCamposVisiveis() {
        binding.campoMeses.visibility = if (usaTempo()) View.VISIBLE else View.GONE
        binding.campoKm.visibility = if (usaKm()) View.VISIBLE else View.GONE
        binding.campoKmUltima.visibility = if (usaKm()) View.VISIBLE else View.GONE
    }

    private fun salvar() {
        binding.campoDescricao.error = null
        binding.campoMeses.error = null
        binding.campoKm.error = null
        binding.campoKmUltima.error = null
        binding.campoDataUltima.error = null

        val descricao = binding.editDescricao.text.toString().trim()
        val meses = if (usaTempo()) binding.editMeses.text.toString().toIntOrNull() else null
        val km = if (usaKm()) binding.editKm.text.toString().toIntOrNull() else null
        val kmUltima = if (usaKm()) binding.editKmUltima.text.toString().toIntOrNull() else null
        var valido = true

        if (descricao.isEmpty()) {
            binding.campoDescricao.error = getString(R.string.campo_obrigatorio)
            valido = false
        }
        if (usaTempo() && (meses == null || meses <= 0)) {
            binding.campoMeses.error = getString(R.string.valor_invalido)
            valido = false
        }
        if (usaKm() && (km == null || km <= 0)) {
            binding.campoKm.error = getString(R.string.valor_invalido)
            valido = false
        }
        if (usaKm()) {
            val kmAtual = (bem as Carro).quilometragemAtual
            if (kmUltima == null || kmUltima < 0 || kmUltima > kmAtual) {
                binding.campoKmUltima.error = getString(R.string.km_ultima_invalida, kmAtual)
                valido = false
            }
        }
        if (dataUltima.isAfter(LocalDate.now())) {
            binding.campoDataUltima.error = getString(R.string.data_futura)
            valido = false
        }
        if (!valido) return
        binding.botaoSalvar.isEnabled = false

        val tarefa = TarefaManutencao(
            id = UUID.randomUUID().toString(),
            bemId = bem.id,
            descricao = descricao,
            periodicidade = Periodicidade(meses = meses, quilometros = km),
            dataUltimaRealizacao = dataUltima,
            quilometragemUltimaRealizacao = kmUltima
        )
        TarefaRepositorio(armazenamento).salvar(tarefa)
        mostrarMensagem(getString(R.string.tarefa_salva))
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ESTADO_DATA, dataUltima.toString())
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_BEM_ID = "bem_id"
        private const val ESTADO_DATA = "data_ultima"
    }
}
