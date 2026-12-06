package dev.nario.manutencao.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

class ArmazenamentoJson(private val pasta: File) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun <T> ler(nomeArquivo: String, serializador: KSerializer<T>, padrao: T): T {
        val arquivo = File(pasta, nomeArquivo)
        if (!arquivo.exists()) return padrao
        return json.decodeFromString(serializador, arquivo.readText())
    }

    fun <T> salvar(nomeArquivo: String, serializador: KSerializer<T>, dados: T) {
        // Grava num .tmp e renomeia, para uma falha não deixar o JSON pela metade.
        val temporario = File(pasta, "$nomeArquivo.tmp")
        temporario.writeText(json.encodeToString(serializador, dados))
        if (!temporario.renameTo(File(pasta, nomeArquivo))) {
            throw IOException("Não foi possível gravar $nomeArquivo")
        }
    }
}
