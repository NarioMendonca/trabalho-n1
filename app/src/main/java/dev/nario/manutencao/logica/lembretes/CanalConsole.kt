package dev.nario.manutencao.logica.lembretes

import android.util.Log

class CanalConsole : CanalLembrete {

    override val nome: String = "Console (Logcat)"

    override fun enviar(lembretes: List<Lembrete>) {
        for (lembrete in lembretes) {
            Log.i(TAG, lembrete.textoCompleto())
        }
    }

    companion object {
        const val TAG = "Lembretes"
    }
}
