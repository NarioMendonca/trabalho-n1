package dev.nario.manutencao.ui.tarefas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.databinding.ItemManutencaoBinding
import dev.nario.manutencao.model.ManutencaoRealizada
import dev.nario.manutencao.ui.formatar
import dev.nario.manutencao.ui.formatarKm
import dev.nario.manutencao.ui.formatarMoeda

class ManutencaoAdapter : RecyclerView.Adapter<ManutencaoAdapter.ManutencaoViewHolder>() {

    private var manutencoes: List<ManutencaoRealizada> = emptyList()

    fun atualizar(novas: List<ManutencaoRealizada>) {
        manutencoes = novas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManutencaoViewHolder {
        val binding = ItemManutencaoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ManutencaoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ManutencaoViewHolder, position: Int) {
        val manutencao = manutencoes[position]
        val cabecalho = listOfNotNull(
            manutencao.data.formatar(),
            manutencao.quilometragem?.let { formatarKm(it) },
            formatarMoeda(manutencao.custo)
        )
        holder.binding.textoCabecalho.text = cabecalho.joinToString(" • ")
        holder.binding.textoPrestador.text = "Prestador: ${manutencao.prestador}"
        holder.binding.textoObservacao.text = manutencao.observacao
        holder.binding.textoObservacao.visibility =
            if (manutencao.observacao.isBlank()) View.GONE else View.VISIBLE
    }

    override fun getItemCount(): Int = manutencoes.size

    class ManutencaoViewHolder(val binding: ItemManutencaoBinding) : RecyclerView.ViewHolder(binding.root)
}
