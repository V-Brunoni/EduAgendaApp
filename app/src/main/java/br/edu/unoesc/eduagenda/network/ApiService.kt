package br.edu.unoesc.eduagenda.network

import br.edu.unoesc.eduagenda.model.AvaliacaoRaw
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @Multipart
    @POST("api/upload")
    suspend fun uploadPlano(
        @Part arquivo: MultipartBody.Part
    ): Response<List<AvaliacaoRaw>>
}