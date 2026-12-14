package dev.nario.manutencao.ui.prestadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.nario.manutencao.R
import dev.nario.manutencao.databinding.ItemResultadoPrestadorBinding
import dev.nario.manutencao.logica.ResultadoBusca
import dev.nario.manutencao.model.Prestador

class ResultadoBuscaAdapter(
    private val aoAlternarFavorito: (Prestador) -> Unit
) : RecyclerView.Adapter<ResultadoBuscaAdapter.ViewHolder>() {

    private var resultados: List<ResultadoBusca> = emptyList()
    private var idsFavoritos: Set<String> = emptySet()

    class ViewHolder(val binding: ItemResultadoPrestadorBinding) : RecyclerView.ViewHolder(binding.root)

    fun atualizar(novaLista: List<ResultadoBusca>, favoritos: Set<String>) {
        resultados = novaLista
        idsFavoritos = favoritos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemResultadoPrestadorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = resultados.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val resultado = resultados[position]
        val prestador = resultado.prestador
        val contexto = holder.itemView.context
        with(holder.binding) {
            textoNome.text = prestador.nome
            textoDistancia.text = contexto.getString(R.string.busca_distancia_formato, formatarDistancia(resultado.distanciaKm))
            textoDetalhes.text = contexto.getString(
                R.string.busca_detalhes_formato,
                prestador.categoria.rotulo,
                contexto.getString(R.string.prestador_nota_formato, formatarNota(prestador.notaMedia))
            )
            textoTelefone.text = prestador.telefone
            botaoLigar.setOnClickListener { contexto.ligarPara(prestador) }
            botaoWhatsApp.setOnClickListener { contexto.abrirWhatsApp(prestador) }
            botaoMapa.setOnClickListener { contexto.abrirNoMapa(prestador) }
            botaoFavorito.mostrarFavorito(prestador.id in idsFavoritos)
            botaoFavorito.setOnClickListener { aoAlternarFavorito(prestador) }
        }
    }
}
