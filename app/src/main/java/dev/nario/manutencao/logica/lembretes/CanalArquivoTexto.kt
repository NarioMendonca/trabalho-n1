package dev.nario.manutencao.logica.lembretes

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CanalArquivoTexto(
    private val arquivo: File,
    private val agora: () -> LocalDateTime = { LocalDateTime.now() }
) : CanalLembrete {

    override val nome: String = "Arquivo de texto (${arquivo.name})"

    override fun enviar(lembretes: List<Lembrete>) {
        val texto = buildString {
            appendLine("=== Lembretes gerados em ${agora().format(FORMATO)} ===")
            for (lembrete in lembretes) {
                appendLine(lembrete.textoCompleto())
            }
            appendLine()
        }
        arquivo.appendText(texto)
    }

    companion object {
        private val FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    }
}
