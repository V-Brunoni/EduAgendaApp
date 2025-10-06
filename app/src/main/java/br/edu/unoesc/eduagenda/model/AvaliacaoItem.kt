package br.edu.unoesc.eduagenda.model

data class AvaliacaoItem(
    val dto: AvaliacaoDTO,
    var selecionado: Boolean = true
)