package br.edu.unoesc.eduagenda.model

import java.io.Serializable

data class AvaliacaoDTO(
    val componente: String? = null,
    val tipo: String,
    val nome: String,
    val peso: Int,
    val data: String,
    val descricao: String? = null
) : Serializable


