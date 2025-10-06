package br.edu.unoesc.eduagenda.model

import com.squareup.moshi.Json

data class AvaliacaoRaw(
    @Json(name = "componente") val componente: String,
    @Json(name = "tipo") val tipo: String,
    @Json(name = "nome") val nome: String,
    @Json(name = "peso") val peso: Double,
    @Json(name = "descritivo") val descritivo: String?,
    @Json(name = "dataInicio") val dataInicio: String?,
    @Json(name = "dataFim") val dataFim: String?
)
