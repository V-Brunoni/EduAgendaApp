package br.edu.unoesc.eduagenda.data

import br.edu.unoesc.eduagenda.model.AvaliacaoRaw
import br.edu.unoesc.eduagenda.network.ExtractService
import okhttp3.MultipartBody

class ExtractRepository(
    private val service: ExtractService
) {
    suspend fun extractFromPdf(part: MultipartBody.Part): Result<List<AvaliacaoRaw>> = runCatching {
        val resp = service.uploadPlano(part)
        if (!resp.isSuccessful) throw IllegalStateException("Erro ${resp.code()}")
        resp.body() ?: throw IllegalStateException("Resposta vazia")
    }
}