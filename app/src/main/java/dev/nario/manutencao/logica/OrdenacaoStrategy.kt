package dev.nario.manutencao.logica

// Strategy: cada critério de ordenação da busca é um algoritmo intercambiável, escolhido
// pelo usuário em tempo de execução; um critério novo é só uma nova implementação.
interface OrdenacaoStrategy {
    fun ordenar(resultados: List<ResultadoBusca>): List<ResultadoBusca>
}

object OrdenacaoPorDistanciaStrategy : OrdenacaoStrategy {
    override fun ordenar(resultados: List<ResultadoBusca>): List<ResultadoBusca> =
        resultados.sortedBy { it.distanciaKm }
}

object OrdenacaoPorNotaStrategy : OrdenacaoStrategy {
    override fun ordenar(resultados: List<ResultadoBusca>): List<ResultadoBusca> =
        resultados.sortedWith(
            compareByDescending<ResultadoBusca> { it.prestador.notaMedia }.thenBy { it.distanciaKm }
        )
}
