package dev.nario.manutencao.logica

private const val CODIGO_BRASIL = "55"
private const val DIGITOS_COM_CODIGO_PAIS = 12

fun montarLinkWhatsApp(telefone: String): String {
    val digitos = telefone.filter { it.isDigit() }.trimStart('0')
    val jaTemCodigoPais = digitos.startsWith(CODIGO_BRASIL) && digitos.length >= DIGITOS_COM_CODIGO_PAIS
    val numero = if (jaTemCodigoPais) digitos else CODIGO_BRASIL + digitos
    return "https://wa.me/$numero"
}
