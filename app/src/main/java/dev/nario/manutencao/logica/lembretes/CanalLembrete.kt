package dev.nario.manutencao.logica.lembretes

interface CanalLembrete {
    val nome: String
    fun enviar(lembretes: List<Lembrete>)
}
