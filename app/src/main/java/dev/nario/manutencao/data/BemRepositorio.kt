package dev.nario.manutencao.data

import dev.nario.manutencao.model.Bem
import kotlinx.serialization.builtins.ListSerializer

class BemRepositorio(private val armazenamento: ArmazenamentoJson) {

    private val serializador = ListSerializer(Bem.serializer())

    fun listar(): List<Bem> = armazenamento.ler(ARQUIVO, serializador, emptyList())

    fun buscar(id: String): Bem? = listar().find { it.id == id }

    fun salvar(bem: Bem) {
        val bens = listar().toMutableList()
        val indice = bens.indexOfFirst { it.id == bem.id }
        if (indice >= 0) bens[indice] = bem else bens.add(bem)
        armazenamento.salvar(ARQUIVO, serializador, bens)
    }

    companion object {
        private const val ARQUIVO = "bens.json"
    }
}
