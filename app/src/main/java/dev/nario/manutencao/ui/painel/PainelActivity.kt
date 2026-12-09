package dev.nario.manutencao.ui.painel

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityPainelBinding
import dev.nario.manutencao.logica.Pendencia
import dev.nario.manutencao.logica.montarPainel
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.tarefas.TarefaDetalheActivity
import java.time.LocalDate

class PainelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPainelBinding
    private val adapter = PendenciaAdapter { pendencia ->
        val intent = Intent(this, TarefaDetalheActivity::class.java)
        intent.putExtra(TarefaDetalheActivity.EXTRA_TAREFA_ID, pendencia.tarefa.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPainelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_painel)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.lista.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val pendencias = carregarPainel()
        adapter.atualizar(pendencias)
        binding.textoVazio.visibility = if (pendencias.isEmpty()) View.VISIBLE else View.GONE
        binding.textoResumo.text = getString(
            R.string.resumo_painel,
            pendencias.count { it.status == StatusTarefa.VENCIDA },
            pendencias.count { it.status == StatusTarefa.PROXIMA },
            pendencias.count { it.status == StatusTarefa.EM_DIA }
        )
    }

    private fun carregarPainel(): List<Pendencia> {
        val tarefas = TarefaRepositorio(armazenamento).listar()
        val bens = BemRepositorio(armazenamento).listar()
        return montarPainel(tarefas, bens, LocalDate.now())
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
