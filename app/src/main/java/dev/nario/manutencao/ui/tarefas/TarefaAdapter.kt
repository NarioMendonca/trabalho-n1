package dev.nario.manutencao.ui.tarefas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.databinding.ItemTarefaBinding
import dev.nario.manutencao.model.TarefaManutencao

class TarefaAdapter(
    private val aoClicar: (TarefaManutencao) -> Unit
) : RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder>() {

    private var tarefas: List<TarefaManutencao> = emptyList()

    fun atualizar(novasTarefas: List<TarefaManutencao>) {
        tarefas = novasTarefas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarefaViewHolder {
        val binding = ItemTarefaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TarefaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TarefaViewHolder, position: Int) {
        val tarefa = tarefas[position]
        holder.binding.textoDescricao.text = tarefa.descricao
        holder.binding.textoPeriodicidade.text = descreverPeriodicidade(tarefa.periodicidade)
        holder.binding.textoVencimento.text = descreverProximoVencimento(tarefa)
        holder.binding.root.setOnClickListener { aoClicar(tarefa) }
    }

    override fun getItemCount(): Int = tarefas.size

    class TarefaViewHolder(val binding: ItemTarefaBinding) : RecyclerView.ViewHolder(binding.root)
}
