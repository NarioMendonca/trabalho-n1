package dev.nario.manutencao.logica.lembretes

import java.io.File

// Factory: concentra a criação dos canais de lembrete e de suas dependências (o arquivo),
// para que quem envia os lembretes conheça só a interface CanalLembrete.
class CanalLembreteFactory(private val pasta: File) {

    val arquivoLembretes: File
        get() = File(pasta, ARQUIVO_LEMBRETES)

    fun criarCanais(): List<CanalLembrete> = listOf(
        CanalConsole(),
        CanalArquivoTexto(arquivoLembretes)
    )

    companion object {
        const val ARQUIVO_LEMBRETES = "lembretes.txt"
    }
}
