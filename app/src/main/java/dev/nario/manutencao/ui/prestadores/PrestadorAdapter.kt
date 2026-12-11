package dev.nario.manutencao.ui.prestadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.R
import dev.nario.manutencao.databinding.ItemPrestadorBinding
import dev.nario.manutencao.model.Prestador

class PrestadorAdapter(
    private val aoClicar: (Prestador) -> Unit
) : RecyclerView.Adapter<PrestadorAdapter.ViewHolder>() {

    private var prestadores: List<Prestador> = emptyList()

    class ViewHolder(val binding: ItemPrestadorBinding) : RecyclerView.ViewHolder(binding.root)

    fun atualizar(novaLista: List<Prestador>) {
        prestadores = novaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPrestadorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = prestadores.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val prestador = prestadores[position]
        val contexto = holder.itemView.context
        with(holder.binding) {
            textoNome.text = prestador.nome
            textoCategoria.text = prestador.categoria.rotulo
            textoTelefone.text = prestador.telefone
            textoNota.text = contexto.getString(R.string.prestador_nota_formato, formatarNota(prestador.notaMedia))
            root.setOnClickListener { aoClicar(prestador) }
        }
    }
}
