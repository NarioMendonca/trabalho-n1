package dev.nario.manutencao.ui.painel

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityPainelBinding
import dev.nario.manutencao.logica.Pendencia
import dev.nario.manutencao.logica.lembretes.CanalLembreteFactory
import dev.nario.manutencao.logica.lembretes.enviarLembretes
import dev.nario.manutencao.logica.lembretes.gerarLembretes
import dev.nario.manutencao.logica.montarPainel
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.mostrarMensagem
import dev.nario.manutencao.ui.tarefas.TarefaDetalheActivity
import java.time.LocalDate

class PainelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPainelBinding
    private val fabricaCanais by lazy { CanalLembreteFactory(filesDir) }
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
        binding.botaoGerarLembretes.setOnClickListener { gerarEEnviarLembretes() }
        binding.botaoVerArquivo.setOnClickListener { mostrarArquivoLembretes() }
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

    private fun gerarEEnviarLembretes() {
        val lembretes = gerarLembretes(carregarPainel())
        if (lembretes.isEmpty()) {
            mostrarMensagem(getString(R.string.nenhum_lembrete))
            return
        }
        val canais = fabricaCanais.criarCanais()
        enviarLembretes(lembretes, canais)

        val textoLembretes = lembretes.joinToString("\n\n") { it.textoCompleto() }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.lembretes_enviados, lembretes.size))
            .setMessage(
                getString(R.string.lembretes_canais, canais.joinToString(", ") { it.nome }) +
                    "\n\n" + textoLembretes
            )
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun mostrarArquivoLembretes() {
        val arquivo = fabricaCanais.arquivoLembretes
        val conteudo = if (arquivo.exists()) arquivo.readText() else ""
        AlertDialog.Builder(this)
            .setTitle(arquivo.name)
            .setMessage(conteudo.ifBlank { getString(R.string.arquivo_lembretes_vazio) })
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(R.string.limpar_arquivo) { _, _ ->
                arquivo.delete()
                mostrarMensagem(getString(R.string.arquivo_limpo))
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
