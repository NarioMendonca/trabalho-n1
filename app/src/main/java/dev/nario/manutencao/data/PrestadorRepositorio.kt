package dev.nario.manutencao.data

import dev.nario.manutencao.model.Prestador
import kotlinx.serialization.builtins.ListSerializer

private const val ARQUIVO_PRESTADORES = "prestadores.json"

class PrestadorRepositorio(private val armazenamento: ArmazenamentoJson) {

    private val serializador = ListSerializer(Prestador.serializer())

    fun listar(): List<Prestador> =
        armazenamento.ler(ARQUIVO_PRESTADORES, serializador, emptyList())

    fun buscarPorId(id: String): Prestador? = listar().find { it.id == id }

    fun salvar(prestador: Prestador) {
        val prestadores = listar().toMutableList()
        val indice = prestadores.indexOfFirst { it.id == prestador.id }
        if (indice >= 0) {
            prestadores[indice] = prestador
        } else {
            prestadores.add(prestador)
        }
        armazenamento.salvar(ARQUIVO_PRESTADORES, serializador, prestadores)
    }
}
