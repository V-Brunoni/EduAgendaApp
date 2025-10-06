package br.edu.unoesc.eduagenda.model

data class ExtractResponse(
    val componente: String?,
    val avaliacoes: List<AvaliacaoDTO>
)
