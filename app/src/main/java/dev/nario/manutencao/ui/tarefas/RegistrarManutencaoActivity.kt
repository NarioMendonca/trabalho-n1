package dev.nario.manutencao.ui.tarefas

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.ManutencaoRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityRegistrarManutencaoBinding
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.ManutencaoRealizada
import dev.nario.manutencao.model.TarefaManutencao
import dev.nario.manutencao.model.nomeExibicao
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.escolherData
import dev.nario.manutencao.ui.formatar
import dev.nario.manutencao.ui.mostrarMensagem
import java.time.LocalDate
import java.util.UUID

class RegistrarManutencaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrarManutencaoBinding
    private lateinit var tarefa: TarefaManutencao
    private var bem: Bem? = null
    private var data: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarManutencaoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_registrar_manutencao)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val tarefaId = intent.getStringExtra(EXTRA_TAREFA_ID)
        tarefa = tarefaId?.let { TarefaRepositorio(armazenamento).buscar(it) } ?: run { finish(); return }
        bem = BemRepositorio(armazenamento).buscar(tarefa.bemId)
        binding.textoTarefa.text = "${tarefa.descricao} — ${bem?.nomeExibicao.orEmpty()}"

        val carro = bem as? Carro
        if (carro == null) {
            binding.campoQuilometragem.visibility = View.GONE
        } else {
            binding.editQuilometragem.setText(carro.quilometragemAtual.toString())
        }

        savedInstanceState?.getString(ESTADO_DATA)?.let { data = LocalDate.parse(it) }
        binding.editData.setText(data.formatar())
        binding.editData.setOnClickListener {
            escolherData(data) { escolhida ->
                data = escolhida
                binding.editData.setText(escolhida.formatar())
            }
        }
        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun salvar() {
        binding.campoData.error = null
        binding.campoQuilometragem.error = null
        binding.campoCusto.error = null
        binding.campoPrestador.error = null

        val carro = bem as? Carro
        val quilometragem = if (carro != null) binding.editQuilometragem.text.toString().trim().toIntOrNull() else null
        val custo = binding.editCusto.text.toString().trim().replace(",", ".").toDoubleOrNull()
        val prestador = binding.editPrestador.text.toString().trim()
        val observacao = binding.editObservacao.text.toString().trim()
        var valido = true

        if (data.isAfter(LocalDate.now())) {
            binding.campoData.error = getString(R.string.data_futura)
            valido = false
        }
        if (carro != null && (quilometragem == null || quilometragem < 0)) {
            binding.campoQuilometragem.error = getString(R.string.valor_invalido)
            valido = false
        }
        if (custo == null || custo < 0) {
            binding.campoCusto.error = getString(R.string.valor_invalido)
            valido = false
        }
        if (prestador.isEmpty()) {
            binding.campoPrestador.error = getString(R.string.campo_obrigatorio)
            valido = false
        }
        if (!valido) return
        binding.botaoSalvar.isEnabled = false

        val manutencao = ManutencaoRealizada(
            id = UUID.randomUUID().toString(),
            tarefaId = tarefa.id,
            data = data,
            quilometragem = quilometragem,
            custo = custo!!,
            prestador = prestador,
            observacao = observacao
        )
        ManutencaoRepositorio(armazenamento).adicionar(manutencao)

        val tarefaAtualizada = tarefa.comNovaRealizacao(data, quilometragem)
        TarefaRepositorio(armazenamento).salvar(tarefaAtualizada)

        if (carro != null && quilometragem != null && quilometragem > carro.quilometragemAtual) {
            BemRepositorio(armazenamento).salvar(carro.copy(quilometragemAtual = quilometragem))
        }

        mostrarMensagem(descreverProximoVencimento(tarefaAtualizada))
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ESTADO_DATA, data.toString())
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_TAREFA_ID = "tarefa_id"
        private const val ESTADO_DATA = "data"
    }
}
