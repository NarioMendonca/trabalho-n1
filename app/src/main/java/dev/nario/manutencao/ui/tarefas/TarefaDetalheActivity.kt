package dev.nario.manutencao.ui.tarefas

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.ManutencaoRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityTarefaDetalheBinding
import dev.nario.manutencao.model.nomeExibicao
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.formatar
import dev.nario.manutencao.ui.formatarKm
import dev.nario.manutencao.ui.formatarMoeda

class TarefaDetalheActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTarefaDetalheBinding
    private lateinit var tarefaId: String
    private val manutencaoAdapter = ManutencaoAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTarefaDetalheBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_detalhe_tarefa)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        tarefaId = intent.getStringExtra(EXTRA_TAREFA_ID) ?: run { finish(); return }
        binding.listaManutencoes.adapter = manutencaoAdapter
        binding.botaoRegistrar.setOnClickListener {
            val intent = Intent(this, RegistrarManutencaoActivity::class.java)
            intent.putExtra(RegistrarManutencaoActivity.EXTRA_TAREFA_ID, tarefaId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val tarefa = TarefaRepositorio(armazenamento).buscar(tarefaId) ?: run { finish(); return }
        val bem = BemRepositorio(armazenamento).buscar(tarefa.bemId)

        binding.textoDescricao.text = tarefa.descricao
        binding.textoBem.text = bem?.nomeExibicao.orEmpty()
        binding.textoPeriodicidade.text = descreverPeriodicidade(tarefa.periodicidade)
        val ultima = listOfNotNull(
            tarefa.dataUltimaRealizacao.formatar(),
            tarefa.quilometragemUltimaRealizacao?.let { formatarKm(it) }
        )
        binding.textoUltima.text = getString(R.string.ultima_realizacao_valor, ultima.joinToString(" • "))
        binding.textoVencimento.text = descreverProximoVencimento(tarefa)

        val manutencoes = ManutencaoRepositorio(armazenamento).listarPorTarefa(tarefaId)
        manutencaoAdapter.atualizar(manutencoes)
        binding.textoSemManutencoes.visibility = if (manutencoes.isEmpty()) View.VISIBLE else View.GONE
        binding.textoTotal.text = getString(
            R.string.total_gasto, formatarMoeda(manutencoes.sumOf { it.custo })
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_TAREFA_ID = "tarefa_id"
    }
}
