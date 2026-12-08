package dev.nario.manutencao.ui.bens

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import dev.nario.manutencao.R
import dev.nario.manutencao.data.BemRepositorio
import dev.nario.manutencao.data.TarefaRepositorio
import dev.nario.manutencao.databinding.ActivityBemDetalheBinding
import dev.nario.manutencao.databinding.DialogoNumeroBinding
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.nomeExibicao
import dev.nario.manutencao.ui.aplicarInsetsSistema
import dev.nario.manutencao.ui.armazenamento
import dev.nario.manutencao.ui.formatarKm
import dev.nario.manutencao.ui.mostrarMensagem
import dev.nario.manutencao.ui.tarefas.CadastroTarefaActivity
import dev.nario.manutencao.ui.tarefas.TarefaAdapter
import dev.nario.manutencao.ui.tarefas.TarefaDetalheActivity

class BemDetalheActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBemDetalheBinding
    private lateinit var bemRepositorio: BemRepositorio
    private lateinit var tarefaRepositorio: TarefaRepositorio
    private lateinit var bemId: String
    private val tarefaAdapter = TarefaAdapter { tarefa ->
        val intent = Intent(this, TarefaDetalheActivity::class.java)
        intent.putExtra(TarefaDetalheActivity.EXTRA_TAREFA_ID, tarefa.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBemDetalheBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsetsSistema(binding.root)
        title = getString(R.string.titulo_detalhe_bem)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bemRepositorio = BemRepositorio(armazenamento)
        tarefaRepositorio = TarefaRepositorio(armazenamento)
        bemId = intent.getStringExtra(EXTRA_BEM_ID) ?: run { finish(); return }

        binding.listaTarefas.adapter = tarefaAdapter
        binding.botaoAtualizarKm.setOnClickListener { pedirNovaQuilometragem() }
        binding.botaoNovaTarefa.setOnClickListener {
            val intent = Intent(this, CadastroTarefaActivity::class.java)
            intent.putExtra(CadastroTarefaActivity.EXTRA_BEM_ID, bemId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val bem = bemRepositorio.buscar(bemId) ?: run { finish(); return }
        mostrarBem(bem)

        val tarefas = tarefaRepositorio.listarPorBem(bemId)
        tarefaAdapter.atualizar(tarefas)
        binding.textoSemTarefas.visibility = if (tarefas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun mostrarBem(bem: Bem) {
        binding.textoNome.text = bem.nomeExibicao
        when (bem) {
            is Carro -> {
                binding.textoDetalhe.text = getString(
                    R.string.detalhe_carro, bem.placa, formatarKm(bem.quilometragemAtual)
                )
                binding.botaoAtualizarKm.visibility = View.VISIBLE
            }
            is BemGeral -> {
                binding.textoDetalhe.text = getString(R.string.detalhe_bem_geral, bem.local)
                binding.botaoAtualizarKm.visibility = View.GONE
            }
        }
    }

    private fun pedirNovaQuilometragem() {
        val carro = bemRepositorio.buscar(bemId) as? Carro ?: return
        val dialogo = DialogoNumeroBinding.inflate(layoutInflater)
        dialogo.campoValor.hint = getString(R.string.quilometragem_atual)
        dialogo.editValor.setText(carro.quilometragemAtual.toString())
        AlertDialog.Builder(this)
            .setTitle(R.string.atualizar_quilometragem)
            .setView(dialogo.root)
            .setPositiveButton(R.string.salvar) { _, _ ->
                val novaKm = dialogo.editValor.text.toString().trim().toIntOrNull()
                if (novaKm == null) {
                    mostrarMensagem(getString(R.string.valor_invalido))
                } else if (novaKm < carro.quilometragemAtual) {
                    mostrarMensagem(getString(R.string.quilometragem_menor_que_atual))
                } else {
                    bemRepositorio.salvar(carro.copy(quilometragemAtual = novaKm))
                    mostrarBem(bemRepositorio.buscar(bemId)!!)
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_BEM_ID = "bem_id"
    }
}
