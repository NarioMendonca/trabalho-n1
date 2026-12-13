package dev.nario.manutencao.ui.prestadores

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import dev.nario.manutencao.R
import dev.nario.manutencao.logica.ResultadoBusca
import dev.nario.manutencao.logica.projetarEmKm
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

class MapaSimuladoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var latitudeCentro = 0.0
    private var longitudeCentro = 0.0
    private var raioKm: Double? = null
    private var resultados: List<ResultadoBusca> = emptyList()

    private val margem = resources.getDimension(R.dimen.mapa_margem)
    private val raioPonto = resources.getDimension(R.dimen.mapa_ponto)

    private val pincelFundo = Paint().apply { color = cor(R.color.mapa_fundo) }
    private val pincelGrade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor(R.color.mapa_grade)
        strokeWidth = resources.getDimension(R.dimen.mapa_linha) / 2
    }
    private val pincelAreaRaio = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor(R.color.mapa_area_raio)
        style = Paint.Style.FILL
    }
    private val pincelRaio = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor(R.color.mapa_raio)
        style = Paint.Style.STROKE
        strokeWidth = resources.getDimension(R.dimen.mapa_linha)
    }
    private val pincelCentro = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cor(R.color.mapa_centro) }
    private val pincelPrestador = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cor(R.color.mapa_prestador) }
    private val pincelTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor(R.color.mapa_texto)
        textSize = resources.getDimension(R.dimen.mapa_texto)
    }
    private val pincelLegenda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor(R.color.mapa_legenda)
        textSize = resources.getDimension(R.dimen.mapa_texto)
    }

    init {
        contentDescription = context.getString(R.string.mapa_descricao)
    }

    fun exibir(latitude: Double, longitude: Double, raioKm: Double?, resultados: List<ResultadoBusca>) {
        latitudeCentro = latitude
        longitudeCentro = longitude
        this.raioKm = raioKm
        this.resultados = resultados
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val largura = width.toFloat()
        val altura = height.toFloat()
        val centroX = largura / 2
        val centroY = altura / 2

        canvas.drawRect(0f, 0f, largura, altura, pincelFundo)
        canvas.drawLine(0f, centroY, largura, centroY, pincelGrade)
        canvas.drawLine(centroX, 0f, centroX, altura, pincelGrade)

        // Sem raio, a escala se ajusta ao prestador mais distante.
        val raioPx = (min(largura, altura) / 2 - margem).coerceAtLeast(raioPonto)
        val raio = raioKm
        val pixelsPorKm = raioPx / (raio ?: distanciaMaisDistanteKm())
        if (raio != null) {
            canvas.drawCircle(centroX, centroY, raioPx, pincelAreaRaio)
            canvas.drawCircle(centroX, centroY, raioPx, pincelRaio)
        }

        for (resultado in resultados) {
            val prestador = resultado.prestador
            val ponto = projetarEmKm(latitudeCentro, longitudeCentro, prestador.latitude, prestador.longitude)
            val x = centroX + (ponto.lesteKm * pixelsPorKm).toFloat()
            val y = centroY - (ponto.norteKm * pixelsPorKm).toFloat()
            canvas.drawCircle(x, y, raioPonto, pincelPrestador)
            canvas.drawText(prestador.nome, x + raioPonto * 1.5f, y + raioPonto, pincelTexto)
        }

        canvas.drawCircle(centroX, centroY, raioPonto * 1.4f, pincelCentro)
        canvas.drawText(
            context.getString(R.string.mapa_ponto_informado),
            centroX + raioPonto * 2,
            centroY - raioPonto * 2,
            pincelLegenda
        )
        val legenda = if (raio != null) {
            context.getString(R.string.mapa_raio_formato, formatarDistancia(raio))
        } else {
            context.getString(R.string.mapa_sem_raio)
        }
        canvas.drawText(legenda, margem / 2, altura - margem / 2, pincelLegenda)
    }

    private fun distanciaMaisDistanteKm(): Double {
        var maior = 1.0
        for (resultado in resultados) {
            val ponto = projetarEmKm(
                latitudeCentro, longitudeCentro,
                resultado.prestador.latitude, resultado.prestador.longitude
            )
            maior = max(maior, hypot(ponto.lesteKm, ponto.norteKm))
        }
        return maior
    }

    private fun cor(id: Int): Int = ContextCompat.getColor(context, id)
}
