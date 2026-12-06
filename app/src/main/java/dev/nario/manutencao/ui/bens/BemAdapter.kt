package dev.nario.manutencao.ui.bens

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.databinding.ItemBemBinding
import dev.nario.manutencao.model.Bem
import dev.nario.manutencao.model.BemGeral
import dev.nario.manutencao.model.Carro
import dev.nario.manutencao.model.nomeExibicao
import dev.nario.manutencao.ui.formatarKm

class BemAdapter(
    private val aoClicar: (Bem) -> Unit
) : RecyclerView.Adapter<BemAdapter.BemViewHolder>() {

    private var bens: List<Bem> = emptyList()

    fun atualizar(novosBens: List<Bem>) {
        bens = novosBens
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BemViewHolder {
        val binding = ItemBemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BemViewHolder, position: Int) {
        val bem = bens[position]
        holder.binding.textoNome.text = bem.nomeExibicao
        holder.binding.textoDetalhe.text = when (bem) {
            is Carro -> "Quilometragem atual: ${formatarKm(bem.quilometragemAtual)}"
            is BemGeral -> "Local: ${bem.local}"
        }
        holder.binding.root.setOnClickListener { aoClicar(bem) }
    }

    override fun getItemCount(): Int = bens.size

    class BemViewHolder(val binding: ItemBemBinding) : RecyclerView.ViewHolder(binding.root)
}
