package dev.nario.manutencao.ui.painel

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.R
import dev.nario.manutencao.databinding.ItemPendenciaBinding
import dev.nario.manutencao.logica.Pendencia
import dev.nario.manutencao.logica.descricaoPrazo
import dev.nario.manutencao.model.StatusTarefa
import dev.nario.manutencao.model.nomeExibicao

class PendenciaAdapter(
    private val aoClicar: (Pendencia) -> Unit
) : RecyclerView.Adapter<PendenciaAdapter.PendenciaViewHolder>() {

    private var pendencias: List<Pendencia> = emptyList()

    fun atualizar(novas: List<Pendencia>) {
        pendencias = novas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendenciaViewHolder {
        val binding = ItemPendenciaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PendenciaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PendenciaViewHolder, position: Int) {
        val pendencia = pendencias[position]
        val contexto = holder.binding.root.context
        val cor = when (pendencia.status) {
            StatusTarefa.VENCIDA -> R.color.status_vencida
            StatusTarefa.PROXIMA -> R.color.status_proxima
            StatusTarefa.EM_DIA -> R.color.status_em_dia
        }
        holder.binding.textoStatus.text = pendencia.status.rotulo
        holder.binding.textoStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(contexto, cor))
        holder.binding.textoTarefa.text = pendencia.tarefa.descricao
        holder.binding.textoBem.text = pendencia.bem.nomeExibicao
        holder.binding.textoPrazo.text = pendencia.descricaoPrazo()
        holder.binding.root.setOnClickListener { aoClicar(pendencia) }
    }

    override fun getItemCount(): Int = pendencias.size

    class PendenciaViewHolder(val binding: ItemPendenciaBinding) : RecyclerView.ViewHolder(binding.root)
}
